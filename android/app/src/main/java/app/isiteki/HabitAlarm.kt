package app.isiteki

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.concurrent.thread

/** The notice of each habit: none, a soft one, or an alarm. Kept in the phone from what the service last said. */
object HabitAlarm {
    private const val FIRE = 60
    private const val OPEN = 61
    private const val ANSWER = 62
    private const val NOTIFICATION = 17
    const val ID = "habit"
    private const val DUE = "due"
    const val DONE = "app.isiteki.HABIT_DONE"
    /** To the app: the habit to open, and its day, "id 2027-01-02". */
    const val EXTRA_OPEN = "open_habits"

    private fun prefs(c: Context) = c.getSharedPreferences("habit_alarms", Context.MODE_PRIVATE)
    private fun nm(c: Context) = c.getSystemService(NotificationManager::class.java)
    /** The one of the service, as the tasks: a mark and its notice speak of the same day. */
    private fun now(c: Context): LocalDateTime = LocalDateTime.now(TaskAlarm.zone(c))
    private fun today(c: Context): LocalDate = now(c).toLocalDate()
    private fun uri(id: String) = Uri.parse("isiteki:habit/$id")

    private fun all(c: Context): List<HabitSetup> = runCatching {
        JSONObject().put("all", JSONArray(prefs(c).getString("all", "[]"))).toHabits("").all
    }.getOrDefault(emptyList())
    fun find(c: Context, id: String) = all(c).firstOrNull { it.habit.id == id }

    /** What the service just said. Nothing new: nothing is set again. */
    fun sync(c: Context, habits: JSONObject, today: String) = synchronized(this) {
        val list = habits.optJSONArray("all").objects().filter { it.optString("remind") != "none" && it.optBoolean("active") }
        val whole = today + habits.optJSONArray("today").habits().filter { it.did == Did.Full }.joinToString("") { " " + it.id }
        val text = JSONArray(list).toString()
        val zone = TaskAlarm.zone(c).id
        if (prefs(c).getString("all", "[]") == text && prefs(c).getString("whole", null) == whole && prefs(c).getString("zone", null) == zone) return@synchronized
        val gone = all(c).map { it.habit.id } - list.map { it.getString("id") }.toSet()
        prefs(c).edit().putString("all", text).putString("whole", whole).putString("zone", zone).apply()
        gone.forEach { forget(c, it) }
        all(c).forEach { if (done(c, it.habit.id)) silence(c, it.habit.id) }   // done from somewhere else: it stops asking
        schedule(c)
    }

    /** Whole today: by what was marked here, or by what the service said. */
    private fun done(c: Context, id: String): Boolean {
        val today = today(c).toString()
        val here = Pending(c).habits.lastOrNull { it.getString("id") == id && it.getString("day") == today }
        return if (here != null) here.getString("mark") == Did.Full.code else prefs(c).getString("whole", "")!!.split(' ').let { it.first() == today && id in it }
    }

    private fun fire(c: Context, id: String, due: String = "") = PendingIntent.getBroadcast(c, FIRE,
        Intent(c, HabitAlarmReceiver::class.java).setData(uri(id)).putExtra(ID, id).putExtra(DUE, due), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    /** The next one of each. Called whenever the planning alarm is set too: same moments, same person. */
    fun schedule(c: Context) = synchronized(this) {
        val am = c.getSystemService(AlarmManager::class.java)
        val now = now(c)
        all(c).forEach { s ->
            val id = s.habit.id
            // The phone was off at its hour, or it was set again in that very moment.
            val before = prefs(c).getString("due_$id", null)
            if (NudgeRules.owed(before, prefs(c).getString("last_$id", null), now)) c.sendBroadcast(Intent(c, HabitAlarmReceiver::class.java).putExtra(ID, id).putExtra(DUE, before))
            val at = s.nextNotice(now, done(c, id))
            if (at == null) { am.cancel(fire(c, id)); prefs(c).edit().remove("due_$id").apply(); return@forEach }
            prefs(c).edit().putString("due_$id", at.toString()).apply()
            val millis = at.atZone(TaskAlarm.zone(c)).toInstant().toEpochMilli()
            val go = fire(c, id, at.toString())
            runCatching {
                if (s.remind == "alarm") am.setAlarmClock(AlarmManager.AlarmClockInfo(millis, PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)), go)
                else am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, go)
            }.onFailure { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, go) }   // exact alarms refused: it may come late
        }
    }

    private fun forget(c: Context, id: String) {
        c.getSystemService(AlarmManager::class.java).cancel(fire(c, id))
        prefs(c).edit().remove("due_$id").remove("last_$id").apply()
        silence(c, id)
    }

    fun silence(c: Context, id: String) = nm(c).cancel(id, NOTIFICATION)
    /** Something was said of it here: what was asking for it is quiet, and the next one is set again. */
    fun marked(c: Context, id: String) { silence(c, id); schedule(c) }
    fun cancelAll(c: Context) = synchronized(this) { all(c).forEach { forget(c, it.habit.id) }; prefs(c).edit().clear().apply() }

    /** True only once for each ring, and not if it comes too late to be of use. */
    fun take(c: Context, intent: Intent): Boolean = synchronized(this) {
        val id = intent.getStringExtra(ID) ?: return false
        val said = intent.getStringExtra(DUE)
        val due = runCatching { LocalDateTime.parse(said) }.getOrNull() ?: return false
        val now = now(c)
        if (find(c, id) == null || prefs(c).getString("last_$id", null) == said || due.isAfter(now)) return false
        prefs(c).edit().putString("last_$id", said).apply()
        return NudgeRules.stillGood(due, now)
    }

    /** What to show now, by what is known after asking. Null: it is whole, archived, not of today, or its hour was changed meanwhile. */
    fun due(c: Context, intent: Intent): HabitSetup? {
        val id = intent.getStringExtra(ID) ?: return null
        val at = LocalDateTime.parse(intent.getStringExtra(DUE) ?: return null)
        return find(c, id)?.takeIf { it.remind != "none" && it.remindAt == at.toLocalTime().toString() && it.on(at.toLocalDate()) && !done(c, id) }
    }
    /** An alarm of a habit is still to sound today. */
    fun ringsToday(c: Context) = now(c).let { now -> all(c).any { it.remind == "alarm" && it.nextNotice(now, done(c, it.habit.id))?.toLocalDate() == now.toLocalDate() } }

    /** Not if that person left meanwhile. Locked, it never says which one. */
    fun show(c: Context, session: Int, s: HabitSetup) = synchronized(PlanAlarm) {
        if (Api.get(c).session != session) return@synchronized
        val alarm = s.remind == "alarm"
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val open = if (alarm) PendingIntent.getActivity(c, OPEN, Intent(c, HabitAlarmActivity::class.java).setData(uri(s.habit.id)).putExtra(ID, s.habit.id).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), flags)
                   else PendingIntent.getActivity(c, OPEN, open(c, s.habit.id), flags)
        if (!alarm) nm(c).createNotificationChannel(NotificationChannel("habitos", "Avisos de hábitos", NotificationManager.IMPORTANCE_DEFAULT))
        fun notice(secret: Boolean) = Notification.Builder(c, if (alarm) Tones.taskChannel(c) else "habitos").setSmallIcon(R.drawable.ic_notice).setColor(0xFF111827.toInt())
            .setContentTitle(if (secret) "Es hora de un hábito" else s.habit.name).setContentText(if (secret) "Ábrelo para ver cuál es." else s.habit.goal)
            .setCategory(if (alarm) Notification.CATEGORY_ALARM else Notification.CATEGORY_REMINDER).setContentIntent(open).setAutoCancel(true)
            .apply {
                if (!secret) addAction(Notification.Action.Builder(null as android.graphics.drawable.Icon?, "Ya lo hice", PendingIntent.getBroadcast(c, ANSWER,
                    Intent(c, HabitAlarmReceiver::class.java).setAction(DONE).setData(uri(s.habit.id)).putExtra(ID, s.habit.id).putExtra(DUE, today(c).toString()), flags))
                    .apply { if (android.os.Build.VERSION.SDK_INT >= 31) setAuthenticationRequired(true) }.build())
            }
        val n = notice(TaskAlarm.locked(c)).setVisibility(Notification.VISIBILITY_PRIVATE).setPublicVersion(notice(true).build())
            .setTimeoutAfter(if (alarm) 45_000L else 3 * 3600_000L).apply { if (alarm) setFullScreenIntent(open, true) }.build()
        if (alarm) n.flags = n.flags or Notification.FLAG_INSISTENT   // keeps sounding until answered
        runCatching { nm(c).notify(s.habit.id, NOTIFICATION, n) }
    }

    private fun open(c: Context, id: String): Intent = Intent(c, MainActivity::class.java).setData(uri(id)).putExtra(EXTRA_OPEN, "$id ${today(c)}")
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)

    /** The day the notice was of: answered after midnight, it is still of that day. */
    fun dayOf(c: Context, intent: Intent): String = intent.getStringExtra(DUE) ?: today(c).toString()
}

/** The hour of a habit came, or its notice was answered. The service is asked first, but never waited for long. */
class HabitAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val c = context.applicationContext
        val api = Api.get(c)
        val id = intent.getStringExtra(HabitAlarm.ID) ?: return
        if (!api.signedIn) { PlanAlarm.sessionEnded(c); return }
        val session = api.session
        val main = kotlinx.coroutines.Dispatchers.Main
        if (intent.action == HabitAlarm.DONE) {
            HabitAlarm.silence(c, id)
            if (!TaskAlarm.mayMark(c)) { TaskAlarm.tell(c, "Desbloquea para marcarlo", "Con el teléfono bloqueado no se marca nada como hecho."); return }
            if (!Store.get(c).mark(id, HabitAlarm.dayOf(c, intent), Did.Full)) { TaskAlarm.tell(c, "No se pudo marcar", "Ábrelo en Isiteki y márcalo ahí."); return }
            val result = goAsync()
            thread {   // kept already: this only gives it a moment to be sent
                try { api.askQuickly { kotlinx.coroutines.withContext(main) { Store.get(c).catchUp() }; JSONObject() } }
                catch (e: SignedOut) { PlanAlarm.sessionEnded(c) } catch (e: java.util.concurrent.CancellationException) { } finally { result.finish() }
            }
            return
        }
        val mine = HabitAlarm.take(c, intent)
        HabitAlarm.schedule(c)
        if (!mine) return
        val result = goAsync()
        thread {
            try {
                api.askQuickly(seconds = 3) { api.call("habits") }?.takeIf { it.optBoolean("ok") && api.session == session }?.let { HabitAlarm.sync(c, it.getJSONObject("habits"), it.getString("today")) }
                val s = HabitAlarm.due(c, intent) ?: return@thread
                if (s.remind == "alarm") Lit.watch(c) { HabitAlarm.show(c, session, s) } else HabitAlarm.show(c, session, s)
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

/** Full screen: the hour, the habit, and two answers. With the phone locked it does not say which one. */
class HabitAlarmActivity : OverLockActivity() {
    private class Ring(val id: String, val now: LocalDateTime)
    private var ring by mutableStateOf<Ring?>(null)
    private fun look() { ring = intent.getStringExtra(HabitAlarm.ID)?.let { Ring(it, LocalDateTime.now(TaskAlarm.zone(this))) } }

    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent); look() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overLock(turnOn = true)
        look()
        setContent {
            WatchLock()
            val r = ring
            val s = r?.let { HabitAlarm.find(this, it.id) }
            fun quiet() { r?.let { HabitAlarm.silence(this, it.id) }; finish() }
            BackHandler { quiet() }
            if (r == null || s == null) { androidx.compose.runtime.LaunchedEffect(Unit) { finish() }; return@setContent }
            AlarmFace(I.repeat, r.now, if (locked) "Es hora de un hábito" else s.habit.name, middle = {
                if (!locked) Text(s.habit.goal, style = T.row.copy(fontWeight = FontWeight.SemiBold), color = C.streakInk, textAlign = TextAlign.Center)
            }) {
                MainButton("Voy", icon = I.play) { quiet() }
                Gap(8.dp)
                if (locked) EdgeButton("Ver cuál es", edge = false) { getSystemService(android.app.KeyguardManager::class.java).requestDismissKeyguard(this, null) }
                else EdgeButton("Ya lo hice", edge = false) { if (!TaskAlarm.locked(this) && Store.get(this).mark(r.id, r.now.toLocalDate().toString(), Did.Full)) quiet() }
            }
        }
    }
}
