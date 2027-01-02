package app.isiteki

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.concurrent.thread

/**
 * How the day begins, by what the service says. `together`: the days of the
 * pair, if last night the two had their plan. `alone`: the same for who has nobody.
 */
data class Dawn(val rest: Boolean, val began: Boolean, val planned: Boolean, val callThemselves: Boolean, val together: Int? = null, val alone: Int? = null)

/** When the alarm of the morning keeps quiet, and what it says. Nothing here touches Android: it has its own tests (MorningRulesTest). */
object MorningRules {
    fun dawn(home: JSONObject): Dawn {
        val today = home.getString("today")
        val summary = home.getJSONObject("summary")
        val plan = summary.getJSONObject("today_plan")
        val confirmation = plan.getJSONObject("confirmation")
        val chosen = plan.optJSONArray("chosen").tasks()
        val streak = summary.optJSONObject("streak")
        val kept = streak?.optJSONArray("days").objects().any { it.getString("day") == today && it.getString("status") == "cumplida" }
        val days = streak?.optInt("streak")?.takeIf { kept && it > 0 }
        val pair = streak?.optBoolean("has_partner") == true
        return Dawn(
            rest = confirmation.optBoolean("rest"),
            began = plan.optBoolean("began"),
            planned = confirmation.optBoolean("confirmed") && chosen.isNotEmpty(),
            callThemselves = chosen.isNotEmpty() && chosen.all { it.rings },
            together = days.takeIf { pair }, alone = days.takeIf { !pair },
        )
    }

    /** Not known: it rings. One too many is better than a day that nobody begins. */
    fun rings(d: Dawn?) = d == null || !(d.rest || d.began || d.callThemselves)

    /** The prize of last night. Only when the service said it, and never a name: it is read over the lock. */
    fun prize(d: Dawn?): String? = when {
        d?.together != null -> "Anoche los dos cumplieron. " + if (d.together == 1) "¡Primer día juntos!" else "¡${d.together} días juntos!"
        d?.alone != null -> "Anoche dejaste listo tu día. " + if (d.alone == 1) "¡Primer día!" else "¡${d.alone} días seguidos!"
        else -> null
    }

    fun words(d: Dawn?) = if (d?.planned == true) "Tu plan de hoy está listo. ¿Empezamos?" else "Una tarea basta para arrancar. ¿Empezamos?"
}

/** One alarm to begin the day, at the hour the person said. It rings once. Until they say an hour there is none. */
object Morning {
    private const val FIRE = 50
    private const val OPEN = 51
    private const val BEGIN = 52
    private const val QUIET = 53
    private const val TEST = 54
    private const val NOTIFICATION = 16
    private const val MINUTE = "minute"
    private const val DUE = "due"
    private const val LAST = "last"
    const val NOT_NOW = "app.isiteki.NOT_NOW"
    const val TRY = "app.isiteki.TRY"
    /** To the app: begin the day, straight to the first one. */
    const val EXTRA_BEGIN = "begin_day"
    const val EXTRA_PRIZE = "prize"
    const val EXTRA_WORDS = "words"

    private fun prefs(c: Context) = c.getSharedPreferences("morning", Context.MODE_PRIVATE)
    /** The question was answered: with an hour, or with none. */
    fun asked(c: Context) = prefs(c).contains(MINUTE)
    /** Minutes of the day. Null: off. */
    fun minute(c: Context): Int? = prefs(c).getInt(MINUTE, -1).takeIf { it >= 0 }

    /** Null: no alarm. Gives back when it rings next. */
    fun setTime(c: Context, minute: Int?): LocalDateTime? {
        cancel(c)   // whatever the old hour still owed is not of this one
        prefs(c).edit().putInt(MINUTE, minute ?: -1).apply()
        return schedule(c)
    }

    private fun fire(c: Context, due: String = "") = PendingIntent.getBroadcast(c, FIRE, Intent(c, MorningReceiver::class.java).putExtra(DUE, due),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    /** The next one. Called whenever the planning alarm is set: same moments, same person. */
    fun schedule(c: Context): LocalDateTime? {
        val minute = minute(c) ?: return null
        val now = LocalDateTime.now()
        // The phone was off at its hour, or it was set again in that very moment.
        val before = prefs(c).getString(DUE, null)
        if (NudgeRules.owed(before, prefs(c).getString(LAST, null), now)) c.sendBroadcast(Intent(c, MorningReceiver::class.java).putExtra(DUE, before))
        val at = AlarmTimes.next(now, minute / 60, minute % 60)
        prefs(c).edit().putString(DUE, at.toString()).apply()
        val am = c.getSystemService(AlarmManager::class.java)
        val millis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val show = PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        runCatching { am.setAlarmClock(AlarmManager.AlarmClockInfo(millis, show), fire(c, at.toString())) }
            .onFailure { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, fire(c, at.toString())) }   // exact alarms refused: it may come late
        return at
    }

    /** Nothing waits to ring, and nothing rings. The hour stays: it is of this phone. */
    fun cancel(c: Context) {
        c.getSystemService(AlarmManager::class.java).cancel(fire(c))
        prefs(c).edit().remove(DUE).remove(LAST).apply()
        silence(c)
    }

    fun silence(c: Context) = c.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION)

    /** True only once for each ring, and not if it comes too late to be of use. */
    @Synchronized fun take(c: Context, intent: Intent): Boolean {
        val said = intent.getStringExtra(DUE)
        val due = runCatching { LocalDateTime.parse(said) }.getOrNull() ?: return false
        if (minute(c) == null || prefs(c).getString(LAST, null) == said) return false
        val now = LocalDateTime.now()
        if (due.isAfter(now)) return false   // not yet: its own ring is still to come
        prefs(c).edit().putString(LAST, said).apply()
        return NudgeRules.stillGood(due, now)
    }

    /** In ten seconds, to see with the phone locked that it sounds and lights. It goes the same way as the real ones. */
    fun test(c: Context) {
        Lit.forget(c)
        val at = System.currentTimeMillis() + 10_000
        val go = PendingIntent.getBroadcast(c, TEST, Intent(c, MorningReceiver::class.java).setAction(TRY), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val am = c.getSystemService(AlarmManager::class.java)
        runCatching { am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, go) }.onFailure { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, go) }
    }

    /** Not if that person left meanwhile. */
    fun ring(c: Context, session: Int, d: Dawn?, test: Boolean = false) = synchronized(PlanAlarm) {
        if (Api.get(c).session != session) return@synchronized
        val prize = if (test) "Prueba de alarma" else MorningRules.prize(d)
        val words = if (test) "Así se verán tus alarmas. Todo está bien." else MorningRules.words(d)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val open = PendingIntent.getActivity(c, OPEN, Intent(c, MorningActivity::class.java).putExtra(EXTRA_PRIZE, prize).putExtra(EXTRA_WORDS, words).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), flags)
        fun button(text: String, go: PendingIntent) = Notification.Action.Builder(null as android.graphics.drawable.Icon?, text, go).build()
        val n = Notification.Builder(c, Tones.morningChannel(c))
            .setSmallIcon(R.drawable.ic_notice).setColor(0xFF111827.toInt())
            .setContentTitle(prize ?: "Es hora de empezar").setContentText(if (test) "Suena, pero no se abrió en toda la pantalla." else words)
            .setCategory(Notification.CATEGORY_ALARM).setVisibility(Notification.VISIBILITY_PUBLIC)
            .setFullScreenIntent(open, true).setContentIntent(open).setAutoCancel(true)
            .addAction(button("Empezar", PendingIntent.getActivity(c, BEGIN, begin(c), flags)))
            .addAction(button("Ahora no", PendingIntent.getBroadcast(c, QUIET, Intent(c, MorningReceiver::class.java).setAction(NOT_NOW), flags)))
            .setTimeoutAfter(45_000L)                   // like a call: it rings 45 seconds
            .build()
        n.flags = n.flags or Notification.FLAG_INSISTENT   // keeps sounding until answered
        runCatching { c.getSystemService(NotificationManager::class.java).notify(NOTIFICATION, n) }
    }

    fun begin(c: Context): Intent = Intent(c, MainActivity::class.java).putExtra(EXTRA_BEGIN, true)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
}

/** Its hour came. The service is asked, but never waited for long: without an answer it goes by what the phone saw today, or rings all the same. */
class MorningReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val c = context.applicationContext
        if (intent.action == Morning.NOT_NOW) { Morning.silence(c); return }
        val api = Api.get(c)
        if (!api.signedIn) { PlanAlarm.sessionEnded(c); return }
        if (intent.action == Morning.TRY) {
            val session = api.session
            val result = goAsync()
            thread { try { Lit.watch(c) { Morning.ring(c, session, null, test = true) } } finally { result.finish() } }
            return
        }
        val mine = Morning.take(c, intent)
        Morning.schedule(c)
        if (!mine || Focusing.load(c)?.paused == false) return   // already working. One left paused last night is not
        val session = api.session
        val result = goAsync()
        thread {
            try {
                val home = api.askQuickly(seconds = 3) { api.call("home") }?.takeIf { it.optBoolean("ok") } ?: Store.copyOfToday(c)
                val dawn = home?.let { runCatching { MorningRules.dawn(it) }.getOrNull() }
                if (MorningRules.rings(dawn)) Lit.watch(c) { Morning.ring(c, session, dawn) }
            } catch (e: SignedOut) {
                PlanAlarm.sessionEnded(c)
            } catch (e: java.util.concurrent.CancellationException) {
                // someone else signed in meanwhile: this answer is nobody's
            } finally {
                result.finish()
            }
        }
    }
}

/** Full screen: the hour, the prize of last night if there was one, and two buttons. */
class MorningActivity : OverLockActivity() {
    private class Ring(val intent: Intent, val now: LocalDateTime = LocalDateTime.now())
    private var ring by mutableStateOf<Ring?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        ring = Ring(intent)
    }

    private fun quiet() { Morning.silence(this); finish() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overLock(turnOn = true)
        ring = Ring(intent)
        setContent {
            WatchLock()
            BackHandler { quiet() }
            val shown = ring ?: return@setContent
            AlarmFace(I.sunrise, shown.now, shown.intent.getStringExtra(Morning.EXTRA_PRIZE)?.replace(". ¡", ".\n¡") ?: "Es hora de empezar", middle = {
                Text(shown.intent.getStringExtra(Morning.EXTRA_WORDS) ?: "¿Empezamos?", style = T.row.copy(fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 24.sp),
                    color = C.streakInk, textAlign = TextAlign.Center)
            }) {
                MainButton("Empezar", icon = I.play) { startActivity(Morning.begin(this)); quiet() }
                Gap(8.dp)
                Quiet("Ahora no", C.streakInk, Modifier.fillMaxWidth()) { quiet() }
            }
        }
    }
}

/** At what hour the day begins. Asked once by itself, and always there in Perfil. Closing it without choosing is an answer too: none. */
@Composable
fun MorningSheet(store: Store, onClose: () -> Unit) {
    val context = LocalContext.current
    var at by remember { mutableStateOf(Morning.minute(context) ?: (7 * 60)) }
    fun off() { Morning.setTime(context, null); store.notice = "Sin alarma en la mañana. Puedes ponerla en Perfil."; onClose() }
    Sheet("¿A qué hora quieres empezar tu día?", "Una alarma te avisa y te lleva a tu primera tarea.", onClose = { if (Morning.asked(context)) onClose() else off() }, footer = {
        MainButton("Poner a las ${clockAt(at)}", icon = I.check) {
            val next = Morning.setTime(context, at)
            store.notice = "Sonará ${if (next?.toLocalDate() == LocalDate.now()) "hoy" else "mañana"} a las ${clockAt(at)}."
            onClose()
        }
        Quiet("Sin alarma", C.soft, Modifier.fillMaxWidth(), onClick = ::off)
    }) {
        listOf(listOf(5, 6, 7), listOf(8, 9, 10)).forEach { hours ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = rowArrangement) {
                hours.forEach { h -> Chip(clockAt(h * 60), at == h * 60, Modifier.weight(1f), pad = 6.dp) { at = h * 60 } }
            }
            Gap(8.dp)
        }
        Chip("Otra hora", at % 60 != 0 || at / 60 !in 5..10, Modifier.fillMaxWidth()) {
            android.app.TimePickerDialog(context, { _, h, m -> at = h * 60 + m }, at / 60, at % 60, false).show()
        }
        Gap()
        Text("Suena una sola vez, aunque el teléfono esté en silencio. No suena si descansas, si ya empezaste o si tus tareas elegidas ya tienen su propia alarma.", style = T.second)
    }
}
