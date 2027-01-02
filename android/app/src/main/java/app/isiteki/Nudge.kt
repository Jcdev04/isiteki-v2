package app.isiteki

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.concurrent.thread

/** The soft notices of the streak: two while the plan of tomorrow is missing, one if only the partner is. */
enum class Nudge(val label: String, val start: Int) {
    First("Primer aviso", 18 * 60), Second("Segundo aviso", 20 * 60), Partner("Si falta tu compañero", 21 * 60);
}

/** What the service says at that moment, and nothing else decides. */
data class Evening(val confirmed: Boolean, val hasPartner: Boolean, val partnerConfirmed: Boolean, val noted: Int, val least: Int, val streak: Int, val lastLife: Boolean = false)

/** What each notice says, and when it keeps quiet. Nothing here touches Android: it has its own tests (NudgeRulesTest). */
object NudgeRules {
    /** Seen over the lock too: never a task nor a name. Most phones show there whatever a notice says. */
    data class Words(val title: String, val text: String)

    fun words(which: Nudge, e: Evening): Words? = when {
        which == Nudge.Partner -> if (e.confirmed && e.hasPartner && !e.partnerConfirmed) Words("Ya cumpliste. Falta tu compañero.", "Tiene hasta las 11:59 pm.") else null
        e.confirmed -> null
        else -> {
            val missing = (e.least - e.noted).coerceAtLeast(0)
            val title = when {
                missing == 0 -> "Mañana ya tiene sus tareas"
                e.noted == 0 -> "¿Qué harás mañana?"
                missing == 1 -> "Te falta 1 tarea para mañana"
                else -> "Te faltan $missing tareas para mañana"
            }
            val what = if (missing == 0) "Solo falta dejarlo listo." else if (e.noted == 0) "Escoge ${e.least} y queda listo." else "Escógela${if (missing == 1) "" else "s"} del Inbox o escribe algo nuevo."
            // A streak of nothing is not something to take care of.
            Words(title, what + if (e.streak > 0) " Van ${if (e.streak == 1) "1 día" else "${e.streak} días"} de racha." + (if (e.lastLife) " Es la última vida." else "") else "")
        }
    }

    /** The phone may deliver it late, or on another day: then it says nothing. */
    fun stillGood(due: LocalDateTime, now: LocalDateTime) = !now.isBefore(due) && now.toLocalDate() == due.toLocalDate() && ChronoUnit.MINUTES.between(due, now) < 90

    /** One set for `due` that nobody heard: the phone was off, or it was set again before it came. Said now, if it still helps. */
    fun owed(due: String?, last: String?, now: LocalDateTime) =
        due != null && due != last && runCatching { stillGood(LocalDateTime.parse(due), now) }.getOrDefault(false)

    /** From the hour of the planning alarm on, the alarm asks: a notice at the same time would be one too many. */
    fun useful(which: Nudge, minute: Int, alarmMinute: Int) = which == Nudge.Partner || minute < alarmMinute
}

object Nudges {
    // One each: what one of them no longer has to say takes nothing from the other.
    private const val MINE = 14
    private const val THEIRS = 15
    private const val WHICH = "which"
    private const val DUE = "due"

    private fun prefs(c: Context) = c.getSharedPreferences("nudges", Context.MODE_PRIVATE)
    fun on(c: Context) = prefs(c).getBoolean("on", true)
    fun minute(c: Context, n: Nudge) = prefs(c).getInt(n.name, n.start)
    fun turn(c: Context, on: Boolean) { prefs(c).edit().putBoolean("on", on).apply(); if (on) schedule(c) else cancel(c) }
    fun setTime(c: Context, n: Nudge, minute: Int) { prefs(c).edit().putInt(n.name, minute).apply(); schedule(c) }

    private fun fire(c: Context, n: Nudge, due: String = "") = PendingIntent.getBroadcast(c, 40 + n.ordinal,
        Intent(c, NudgeReceiver::class.java).putExtra(WHICH, n.name).putExtra(DUE, due), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    /** The next one of each. Called whenever the planning alarm is set: same moments, same person. */
    fun schedule(c: Context) {
        if (!on(c)) return
        val am = c.getSystemService(AlarmManager::class.java)
        val now = LocalDateTime.now()
        Nudge.entries.forEach { n ->
            val due = prefs(c).getString("due_" + n.name, null)
            if (NudgeRules.owed(due, prefs(c).getString("last_" + n.name, null), now)) c.sendBroadcast(Intent(c, NudgeReceiver::class.java).putExtra(WHICH, n.name).putExtra(DUE, due))
            val at = AlarmTimes.next(now, minute(c, n) / 60, minute(c, n) % 60)
            prefs(c).edit().putString("due_" + n.name, at.toString()).apply()
            val millis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            // Not an alarm clock: it does not show in the bar of the phone. A few minutes late is fine if exact ones are refused.
            runCatching { am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, fire(c, n, at.toString())) }
                .onFailure { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, fire(c, n, at.toString())) }
        }
    }

    fun cancel(c: Context) {
        val am = c.getSystemService(AlarmManager::class.java)
        Nudge.entries.forEach { am.cancel(fire(c, it)); prefs(c).edit().remove("due_" + it.name).remove("last_" + it.name).apply() }
        settle(c, mine = true, theirs = true)
    }

    /** What is no longer missing is no longer asked for. */
    fun settle(c: Context, mine: Boolean, theirs: Boolean) = c.getSystemService(NotificationManager::class.java).let { if (mine) it.cancel(MINE); if (theirs) it.cancel(THEIRS) }
    fun settle(c: Context, e: Evening) = settle(c, mine = e.confirmed, theirs = !e.confirmed || !e.hasPartner || e.partnerConfirmed)

    /** Due now, or null: one already said, an old one, an hour the alarm already covers, or turned off. */
    @Synchronized fun due(c: Context, intent: Intent): Nudge? {
        val n = Nudge.entries.firstOrNull { it.name == intent.getStringExtra(WHICH) } ?: return null
        val said = intent.getStringExtra(DUE)
        val due = runCatching { LocalDateTime.parse(said) }.getOrNull() ?: return null
        if (prefs(c).getString("last_" + n.name, null) == said) return null
        prefs(c).edit().putString("last_" + n.name, said).apply()
        return n.takeIf { on(c) && NudgeRules.stillGood(due, LocalDateTime.now()) && NudgeRules.useful(n, minute(c, n), PlanAlarm.hour(c) * 60 + PlanAlarm.minute(c)) }
    }

    fun evening(summary: JSONObject): Evening {
        val plan = summary.getJSONObject("tomorrow_plan")
        val streak = summary.optJSONObject("streak")
        return Evening(plan.getJSONObject("confirmation").getBoolean("confirmed"),
            streak?.optBoolean("has_partner") == true, streak?.optJSONObject("partner")?.optBoolean("tomorrow_confirmed") == true,
            plan.optInt("noted_count") + (plan.optJSONArray("chosen")?.length() ?: 0), summary.optInt("plan_min", 2), streak?.optInt("streak") ?: 0,
            lastLife = streak?.optInt("lives", -1) == 1)
    }

    /** Not if that person left meanwhile. */
    fun show(c: Context, session: Int, which: Nudge, words: NudgeRules.Words, day: String) = synchronized(PlanAlarm) {
        if (Api.get(c).session != session) return@synchronized
        val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("racha", "Avisos de la racha", NotificationManager.IMPORTANCE_DEFAULT))
        val open = Intent(c, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .apply { if (which != Nudge.Partner) putExtra(PlanAlarm.EXTRA_DAY, day) }
        val now = LocalDateTime.now()
        val n = Notification.Builder(c, "racha").setSmallIcon(R.drawable.ic_notice).setColor(0xFF111827.toInt()).setContentTitle(words.title).setContentText(words.text)
            .setContentIntent(PendingIntent.getActivity(c, 44, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            .setCategory(Notification.CATEGORY_REMINDER).setAutoCancel(true)
            .setTimeoutAfter(ChronoUnit.MILLIS.between(now, LocalDate.now().atTime(LocalTime.MAX)))   // at midnight "mañana" is another day
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .apply { if (which == Nudge.Partner) addAction(Notification.Action.Builder(null as android.graphics.drawable.Icon?, "Avisarle",
                PendingIntent.getActivity(c, 45, invite(), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)).build()) }
            .build()
        runCatching { nm.notify(if (which == Nudge.Partner) THEIRS else MINE, n) }
    }

    /** The person sends it, by whatever they use. The service sends nothing. */
    fun invite(): Intent = Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, "Ya dejé listo mi día de mañana. Falta el tuyo para que suba nuestra racha."), "Avisarle").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}

/** Asks the service first. Without an answer it says nothing: a soft notice that is wrong is worse than none. */
class NudgeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val c = context.applicationContext
        val api = Api.get(c)
        if (!api.signedIn) { PlanAlarm.sessionEnded(c); return }
        val which = Nudges.due(c, intent)
        Nudges.schedule(c)
        if (which == null) return
        val session = api.session
        val result = goAsync()
        thread {
            try {
                val s = api.askQuickly { api.call("summary") } ?: return@thread
                val e = Nudges.evening(s)
                if (api.session == session) Nudges.settle(c, e)
                NudgeRules.words(which, e)?.let { words -> Nudges.show(c, session, which, words, s.getString("tomorrow")) }
            } catch (e: SignedOut) {
                PlanAlarm.sessionEnded(c)
            } catch (e: Exception) {
                android.util.Log.w("isiteki", "no evening notice: ${e.javaClass.simpleName}")
            } finally {
                result.finish()
            }
        }
    }
}
