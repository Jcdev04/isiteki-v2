package app.isiteki

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.concurrent.thread

/** One task that rings. `at`: its next ring, 0 if it has none left. `unanswered`: rings in a row without an answer. */
data class TaskRing(val id: String, val title: String, val day: String, val start: String, val at: Long, val unanswered: Int = 0)

/** When a task rings. Pure rules, with their own tests (TaskAlarmTest): nothing here touches Android. */
object TaskAlarmRules {
    const val AGAIN = 10 * 60_000L
    const val LATE = 30 * 60_000L
    /** Without an answer it comes back every 10 minutes, for about an hour. Then it stops: the task is still in Hoy. */
    const val MAX_UNANSWERED = 6

    fun millis(day: String, start: String, zone: ZoneId): Long =
        LocalDate.parse(day).atTime(LocalTime.parse(start)).atZone(zone).toInstant().toEpochMilli()

    /**
     * What stays set after the service said which tasks ring. A task with the
     * same day and hour keeps its next ring (it may be waiting its 10
     * minutes); a new one, or one that moved, rings at its hour, if that is
     * still to come. Whatever the service did not name goes.
     * `late`: how long ago its hour may have passed and still ring now. For
     * what Claude noted while the phone was not looking.
     */
    fun merge(kept: List<TaskRing>, tasks: List<Task>, zone: ZoneId, now: Long, late: Long = 0): List<TaskRing> = tasks.mapNotNull { t ->
        val day = t.day ?: return@mapNotNull null
        val start = t.startTime ?: return@mapNotNull null
        val old = kept.firstOrNull { it.id == t.id && it.day == day && it.start == start }
        if (old != null) old.copy(title = t.title)
        else TaskRing(t.id, t.title, day, start, millis(day, start, zone).let { if (it > now) it else if (now - it < late) now else 0 })
    }

    /** It rings now: if nobody answers, again in 10 minutes, on the same day only. */
    fun rang(r: TaskRing, now: Long, zone: ZoneId): TaskRing {
        val n = r.unanswered + 1
        return r.copy(at = if (n < MAX_UNANSWERED) again(r, now, zone) else 0, unanswered = n)
    }

    /** "En 10 minutos": the person answered, so the count starts again. */
    fun snoozed(r: TaskRing, now: Long, zone: ZoneId): TaskRing = r.copy(at = again(r, now, zone), unanswered = 0)

    private fun again(r: TaskRing, now: Long, zone: ZoneId): Long {
        val next = now + AGAIN
        return if (java.time.Instant.ofEpochMilli(next).atZone(zone).toLocalDate().toString() == r.day) next else 0
    }
}

/** Keeps in the phone the alarms of the tasks, the same ones the service has. */
object TaskAlarm {
    private const val CHANNEL = "task"
    private const val RING = 3
    private const val OPEN = 4
    private const val REFRESH = 5
    private const val EVERY = 15 * 60_000L
    /** No answer: once more soon. Coming out of a long rest, the phone's network may need a moment. */
    const val RETRY = 2 * 60_000L
    const val NOTIFICATION = 11
    const val EXTRA_ID = "task"
    const val EXTRA_RETRY = "retry"

    private val lock = Any()
    private fun prefs(c: Context) = c.getSharedPreferences("task_alarms", Context.MODE_PRIVATE)

    private fun all(c: Context): List<TaskRing> = runCatching {
        JSONArray(prefs(c).getString("all", "[]")).objects().map {
            TaskRing(it.getString("id"), it.getString("title"), it.getString("day"), it.getString("start"), it.getLong("at"), it.optInt("unanswered"))
        }
    }.getOrDefault(emptyList())

    private fun keep(c: Context, list: List<TaskRing>) = prefs(c).edit().putString("all", JSONArray(list.map {
        JSONObject().put("id", it.id).put("title", it.title).put("day", it.day).put("start", it.start).put("at", it.at).put("unanswered", it.unanswered)
    }).toString()).commit()

    fun zone(c: Context): ZoneId = runCatching { ZoneId.of(prefs(c).getString("zone", null)) }.getOrDefault(ZoneId.systemDefault())
    fun find(c: Context, id: String): TaskRing? = all(c).firstOrNull { it.id == id }

    private fun fire(c: Context, id: String) = PendingIntent.getBroadcast(c, RING,
        Intent(c, TaskAlarmReceiver::class.java).setData(Uri.parse("isiteki:task/$id")).putExtra(EXTRA_ID, id),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun set(c: Context, r: TaskRing) {
        val am = c.getSystemService(AlarmManager::class.java)
        if (r.at <= 0) { am.cancel(fire(c, r.id)); return }
        val show = PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        runCatching { am.setAlarmClock(AlarmManager.AlarmClockInfo(r.at, show), fire(c, r.id)) }
            .onFailure { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, r.at, fire(c, r.id)) }   // exact alarms refused: it may come late
    }

    private fun refresh(c: Context, retry: Boolean = false) = PendingIntent.getBroadcast(c, REFRESH,
        Intent(c, TaskRefreshReceiver::class.java).putExtra(EXTRA_RETRY, retry),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    /**
     * Look again in 15 minutes for what Claude changed, with the app closed.
     * Exact: measured on 22 Dec, the inexact one took 26 minutes instead of 15.
     */
    fun lookAgain(c: Context, wait: Long = EVERY) {
        val am = c.getSystemService(AlarmManager::class.java)
        val at = SystemClock.elapsedRealtime() + wait
        val again = refresh(c, retry = wait == RETRY)
        runCatching { am.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, at, again) }
            .onFailure { am.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, at, again) }   // exact alarms refused: it may come late
    }

    private var lastAsked = 0L

    /**
     * The service said which tasks ring: the phone is left with exactly those.
     * `asked`: when it was asked. An answer older than one already used is dropped.
     */
    fun sync(c: Context, tasks: List<Task>, timezone: String, asked: Long, late: Long = 0) = synchronized(lock) {
        if (asked < lastAsked) return@synchronized
        lastAsked = asked
        lookAgain(c)
        prefs(c).edit().putString("zone", timezone).commit()
        val old = all(c)
        val new = TaskAlarmRules.merge(old, tasks, zone(c), System.currentTimeMillis(), late)
        old.filter { o -> new.none { it.id == o.id } }.forEach { remove(c, it.id) }
        keep(c, new)
        new.forEach { set(c, it) }
    }

    private fun remove(c: Context, id: String) {
        c.getSystemService(AlarmManager::class.java).cancel(fire(c, id))
        silence(c, id)
    }

    fun update(c: Context, r: TaskRing) = synchronized(lock) {
        val list = all(c)
        if (list.any { it.id == r.id }) { keep(c, list.map { if (it.id == r.id) r else it }); set(c, r) }
    }

    fun forget(c: Context, id: String) = synchronized(lock) { remove(c, id); keep(c, all(c).filter { it.id != id }) }

    fun silence(c: Context, id: String) = c.getSystemService(NotificationManager::class.java).cancel(id, NOTIFICATION)

    /** After a restart: every alarm again. One that was due today while the phone was off rings now. */
    fun restore(c: Context) = synchronized(lock) {
        lookAgain(c)
        val now = System.currentTimeMillis()
        val today = LocalDate.now(zone(c)).toString()
        all(c).forEach { r ->
            if (r.at > now) set(c, r)
            else if (r.at > 0 && r.day == today) c.sendBroadcast(Intent(c, TaskAlarmReceiver::class.java).putExtra(EXTRA_ID, r.id))
        }
    }

    /** Signing out: nothing of that person rings or stays. */
    fun cancelAll(c: Context) = synchronized(lock) { c.getSystemService(AlarmManager::class.java).cancel(refresh(c)); all(c).forEach { remove(c, it.id) }; prefs(c).edit().clear().commit() }

    fun channel(c: Context): NotificationManager {
        val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Alarmas de tareas", NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build())
            enableVibration(true)
        })
        return nm
    }

    fun ring(c: Context, r: TaskRing) {
        val open = PendingIntent.getActivity(c, OPEN,
            Intent(c, TaskAlarmActivity::class.java).setData(Uri.parse("isiteki:task/${r.id}")).putExtra(EXTRA_ID, r.id).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(c, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(r.title)
            .setContentText("Es la hora: ${clock(r.start)}")
            .setCategory(Notification.CATEGORY_ALARM)
            .setFullScreenIntent(open, true)
            .setContentIntent(open)
            .setTimeoutAfter(3 * 60 * 1000L)            // rings up to 3 minutes
            .build()
        n.flags = n.flags or Notification.FLAG_INSISTENT   // keeps sounding until answered
        runCatching { channel(c).notify(r.id, NOTIFICATION, n) }
    }
}

/** The hour of a task came. Ask the service first: done, deleted or moved from Claude, it does not ring. */
class TaskAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val c = context.applicationContext
        val id = intent.getStringExtra(TaskAlarm.EXTRA_ID) ?: return
        val api = Api.get(c)
        if (!api.signedIn) { TaskAlarm.cancelAll(c); return }
        val before = TaskAlarm.find(c, id) ?: return
        val session = api.session
        val result = goAsync()
        thread {
            try {
                val asked = SystemClock.elapsedRealtime()
                val a = try { api.askQuickly { api.call("alarms") } } catch (e: SignedOut) {
                    PlanAlarm.cancelAll(c); return@thread
                } catch (e: java.util.concurrent.CancellationException) { return@thread }
                if (api.session != session) return@thread
                // Not reached: ring by what is known. An alarm that stays silent is worse than one too many.
                if (a?.optBoolean("ok") == true) TaskAlarm.sync(c, a.optJSONArray("items").tasks(), a.optString("timezone"), asked, TaskAlarmRules.LATE)
                val r = TaskAlarm.find(c, id) ?: return@thread
                if (r.day != before.day || r.start != before.start) return@thread   // moved: it was set again for its new hour
                TaskAlarm.ring(c, r)
                TaskAlarm.update(c, TaskAlarmRules.rang(r, System.currentTimeMillis(), TaskAlarm.zone(c)))
            } finally {
                result.finish()
            }
        }
    }
}

/** Every 15 minutes or so, with the app closed: what did Claude change? Without an answer nothing changes; it looks again later. */
class TaskRefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val c = context.applicationContext
        val api = Api.get(c)
        if (!api.signedIn) { TaskAlarm.cancelAll(c); return }
        TaskAlarm.lookAgain(c)
        val session = api.session
        val asked = SystemClock.elapsedRealtime()
        val result = goAsync()
        thread {
            try {
                val a = api.askQuickly { api.call("alarms") }
                if (a?.optBoolean("ok") == true && api.session == session)
                    TaskAlarm.sync(c, a.optJSONArray("items").tasks(), a.optString("timezone"), asked, TaskAlarmRules.LATE)
                else if (a == null && !intent.getBooleanExtra(TaskAlarm.EXTRA_RETRY, false)) TaskAlarm.lookAgain(c, TaskAlarm.RETRY)
            } catch (e: SignedOut) {
                PlanAlarm.cancelAll(c)
            } catch (e: java.util.concurrent.CancellationException) {
                // someone else signed in meanwhile: this answer is nobody's
            } finally {
                result.finish()
            }
        }
    }
}

/** Full screen: the hour, the task, and two answers. */
class TaskAlarmActivity : ComponentActivity() {
    private var id by mutableStateOf("")
    private var saving by mutableStateOf(false)
    private var problem by mutableStateOf<String?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        id = intent.getStringExtra(TaskAlarm.EXTRA_ID) ?: ""; problem = null
    }

    private fun done(r: TaskRing) {
        TaskAlarm.silence(this, r.id)
        saving = true; problem = null
        lifecycleScope.launch {
            val ok = try { Api.get(this@TaskAlarmActivity).call("complete", JSONObject().put("id", r.id).put("done", true), write = true).optBoolean("ok") }
                     catch (e: java.util.concurrent.CancellationException) { throw e } catch (e: Exception) { false }
            saving = false
            if (ok) { TaskAlarm.forget(this@TaskAlarmActivity, r.id); finish() }
            else problem = "No se pudo guardar. Revisa la conexión y prueba otra vez."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (android.os.Build.VERSION.SDK_INT >= 27) { setShowWhenLocked(true); setTurnScreenOn(true) }
        else @Suppress("DEPRECATION") window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        id = intent.getStringExtra(TaskAlarm.EXTRA_ID) ?: ""
        setContent {
            val r = androidx.compose.runtime.remember(id) { TaskAlarm.find(this, id) }
            if (r == null) { androidx.compose.runtime.LaunchedEffect(id) { finish() }; return@setContent }
            Column(Modifier.fillMaxSize().background(C.streakBg).systemBarsPadding().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(I.alarm, C.streakInk, 44.dp)
                    Gap(24.dp)
                    Text(clock(r.start), style = T.big)
                    Gap(8.dp)
                    Text(r.title, style = T.first.copy(fontSize = 28.sp, lineHeight = 32.sp), color = C.streakInk, textAlign = TextAlign.Center,
                        maxLines = 5, overflow = TextOverflow.Ellipsis)
                    problem?.let { Gap(16.dp); Text(it, style = T.row.copy(fontWeight = FontWeight.SemiBold), color = C.dangerInk, textAlign = TextAlign.Center) }
                }
                MainButton(if (saving) "Guardando…" else "Hecha", enabled = !saving, icon = I.check) { done(r) }
                val zone = TaskAlarm.zone(this@TaskAlarmActivity)
                if (TaskAlarmRules.snoozed(r, System.currentTimeMillis(), zone).at > 0) {
                    Gap(8.dp)
                    Quiet("En 10 minutos", C.streakInk, Modifier.fillMaxWidth()) {
                        TaskAlarm.silence(this@TaskAlarmActivity, r.id)
                        TaskAlarm.update(this@TaskAlarmActivity, TaskAlarmRules.snoozed(r, System.currentTimeMillis(), zone))
                        finish()
                    }
                }
            }
        }
    }
}