package app.isiteki

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import kotlinx.coroutines.delay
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
    const val LEASE = 60_000L
    /** Without an answer it comes back every 10 minutes, three times in all. Then it stops: the task is still in Hoy. */
    const val MAX_UNANSWERED = 3
    /** The id of a task written here and not sent yet begins like this. */
    const val WAITING = "waiting:"
    fun waiting(id: String) = id.startsWith(WAITING)

    /** The same words at the same hour of the same day: saved by the service, with the answer lost on the way. Two of them would ring together anyway. */
    fun same(a: Task, b: Task) = a.title == b.title && a.day == b.day && a.startTime == b.startTime
    fun same(a: TaskRing, b: Task) = a.title == b.title && a.day == b.day && a.start == b.startTime

    /** What should ring: what the service says, without what was already done here, and with what it does not know yet. */
    fun expected(service: List<Task>, waiting: List<Task>, doneHere: Set<String>) =
        service.filter { it.id !in doneHere } + waiting.filter { w -> w.rings && service.none { same(it, w) } }

    /** The service already has some that still wait here: they go on under their real id, as they were. */
    fun known(kept: List<TaskRing>, waiting: List<Task>, service: List<Task>) = waiting.fold(kept) { list, w ->
        val real = service.firstOrNull { same(it, w) }
        if (real == null || list.any { it.id == real.id }) list else renamed(list, w.id, real.id)
    }

    /** What waits here and has no alarm yet under its real id. */
    fun unknown(kept: List<TaskRing>, waiting: List<Task>) = waiting.filter { w -> w.rings && kept.none { !waiting(it.id) && same(it, w) } }

    /** It was sent and has its real id now. It goes on where it was: one that already rang does not ring again. */
    fun renamed(kept: List<TaskRing>, from: String, to: String) =
        if (kept.none { it.id == from }) kept else kept.filter { it.id != to }.map { if (it.id == from) it.copy(id = to) else it }

    /** How late something noted from outside may still ring. At night the phone looks every hour, so more than that. */
    fun late(now: LocalTime) = if (now.hour in 7..22) LATE else 65 * 60_000L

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

    /**
     * The service answered a change: only the tasks it names move, the rest
     * stay as they were. `ringing`: the ones among them that still ring.
     */
    fun changed(kept: List<TaskRing>, named: Set<String>, ringing: List<Task>, zone: ZoneId, now: Long): List<TaskRing> =
        kept.filter { it.id !in named } + merge(kept, ringing, zone, now)

    /** Its moment came and nobody took it yet. If not, this ring is a repeated one, or of an hour that moved. */
    fun due(r: TaskRing, now: Long) = r.at in 1..now

    /** How long until looking again: 15 minutes by day; from 11 pm to 6 am, an hour, and never past 6. Once more just before midnight: after it, that day is no longer asked about. */
    fun wait(now: LocalTime): Long {
        if (now.hour in 6..22) return 15 * 60_000L
        val toLast = 23 * 60 + 55 - (now.hour * 60 + now.minute)
        if (toLast in 1..55) return toLast * 60_000L
        val toSix = (6 * 60 - (now.hour * 60 + now.minute) + 24 * 60) % (24 * 60)
        return toSix.coerceIn(15, 60) * 60_000L
    }

    /**
     * Taken, not shown yet: the service is being asked. If the phone closes
     * the app right now, it rings by itself in a minute instead of being lost.
     */
    fun taken(r: TaskRing, now: Long) = r.copy(at = now + LEASE)

    /** It rings now: if nobody answers, again in 10 minutes, on the same day only. */
    fun rang(r: TaskRing, now: Long, zone: ZoneId): TaskRing {
        val n = r.unanswered + 1
        return r.copy(at = if (n < MAX_UNANSWERED) again(r, now, zone) else 0, unanswered = n)
    }

    /** "En 10 minutos": the person answered, so the count starts again. */
    fun snoozed(r: TaskRing, now: Long, zone: ZoneId): TaskRing = r.copy(at = again(r, now, zone), unanswered = 0)

    /** "Ver y empezar": it was time to start, and the person knows. It does not come back; the task is still pending. */
    fun answered(r: TaskRing): TaskRing = r.copy(at = 0, unanswered = 0)

    private fun again(r: TaskRing, now: Long, zone: ZoneId): Long {
        val next = now + AGAIN
        return if (java.time.Instant.ofEpochMilli(next).atZone(zone).toLocalDate().toString() == r.day) next else 0
    }
}

/** Keeps in the phone the alarms of the tasks, the same ones the service has. */
object TaskAlarm {
    private const val RING = 3
    private const val OPEN = 4
    private const val REFRESH = 5
    private const val UNDERSTAND = 15
    /** No answer: once more soon. Coming out of a long rest, the phone's network may need a moment. */
    const val RETRY = 2 * 60_000L
    const val NOTIFICATION = 11
    private const val OFFER = 13
    private const val MISSED = 14
    const val EXTRA_ID = "task"
    const val EXTRA_RETRY = "retry"
    const val EXTRA_START = "start"
    const val EXTRA_DAY = "day"
    const val OK = "app.isiteki.OK"
    const val LATER = "app.isiteki.LATER"
    const val DONE = "app.isiteki.DONE"

    private val lock = Any()
    private fun prefs(c: Context) = c.getSharedPreferences("task_alarms", Context.MODE_PRIVATE)

    /** Grows with every change of what is kept: an alarm on screen looks again if it is still the one. */
    var changes by mutableStateOf(0); private set

    /** The alarms of whoever is signed in. What another person left, or nobody knows whose it is, is never read, only removed. */
    private fun all(c: Context): List<TaskRing> =
        if (prefs(c).getString("owner", null) == Api.get(c).userId) kept(c) else emptyList()

    private fun kept(c: Context): List<TaskRing> = runCatching {
        JSONArray(prefs(c).getString("all", "[]")).objects().map {
            TaskRing(it.getString("id"), it.getString("title"), it.getString("day"), it.getString("start"), it.getLong("at"), it.optInt("unanswered"))
        }
    }.getOrDefault(emptyList())

    private fun keep(c: Context, list: List<TaskRing>) = prefs(c).edit().putString("owner", Api.get(c).userId).putString("all", JSONArray(list.map {
        JSONObject().put("id", it.id).put("title", it.title).put("day", it.day).put("start", it.start).put("at", it.at).put("unanswered", it.unanswered)
    }).toString()).commit().also { changes++ }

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
     * Look again in a while for what Claude changed, with the app closed.
     * Exact: measured on 22 Dec, the inexact one took 26 minutes instead of 15.
     */
    fun lookAgain(c: Context, wait: Long = TaskAlarmRules.wait(LocalTime.now(zone(c)))) {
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
     * `session`: who asked. Signing out closes the session first and then
     * erases, so an answer that comes after can never be kept.
     */
    fun sync(c: Context, tasks: List<Task>, timezone: String, asked: Long, session: Int) = synchronized(lock) {
        if (asked < lastAsked || Api.get(c).session != session) return@synchronized
        lastAsked = asked
        prefs(c).edit().putString("zone", timezone).commit()
        lookAgain(c)
        val here = Pending(c)
        leave(c, TaskAlarmRules.merge(TaskAlarmRules.known(all(c), here.tasks, tasks), TaskAlarmRules.expected(tasks, here.tasks, here.done), zone(c), System.currentTimeMillis(), TaskAlarmRules.late(LocalTime.now(zone(c)))))
    }

    /** What waits to be sent changed: its alarms are set now, with or without connection. */
    fun queued(c: Context) = synchronized(lock) {
        val kept = all(c)
        val waiting = TaskAlarmRules.unknown(kept, Pending(c).tasks)
        if (waiting.isEmpty() && kept.none { TaskAlarmRules.waiting(it.id) }) return@synchronized
        leave(c, kept.filter { !TaskAlarmRules.waiting(it.id) } + TaskAlarmRules.merge(kept, waiting, zone(c), System.currentTimeMillis()))
    }

    /** One that waited was saved: its alarm goes on under its real id. */
    fun sent(c: Context, waiting: String, answer: JSONObject, timezone: String, session: Int) = synchronized(lock) {
        if (Api.get(c).session != session) return@synchronized
        answer.optJSONArray("changed").objects().firstOrNull()?.let { leave(c, TaskAlarmRules.renamed(all(c), waiting, it.getString("id"))) }
        changed(c, answer, timezone, session)
    }

    /** Does anything still ring today? */
    fun ringsToday(c: Context): Boolean = LocalDate.now(zone(c)).toString().let { today -> all(c).any { it.day == today && it.at > System.currentTimeMillis() } }

    /** A change made here was saved: its alarm is set from that very answer, without waiting for the next reading. */
    fun changed(c: Context, answer: JSONObject, timezone: String, session: Int) = synchronized(lock) {
        if (Api.get(c).session != session) return@synchronized
        val named = answer.optJSONArray("changed").objects()
        val doneHere = Pending(c).done   // marked here and not sent yet: this answer does not know it
        lastAsked = SystemClock.elapsedRealtime()   // whatever was asked before this does not know the change
        prefs(c).edit().putString("zone", timezone).commit()
        val ringing = named.filter { !it.optBoolean("deleted") }.map { it.toTask() }.filter { it.rings && !it.done && it.id !in doneHere }
        leave(c, TaskAlarmRules.changed(all(c), named.map { it.getString("id") }.toSet(), ringing, zone(c), System.currentTimeMillis()))
    }

    private fun leave(c: Context, new: List<TaskRing>) {
        // Gone, or moved: if it was sounding for its old hour, it stops.
        val old = kept(c)
        val seen = c.getSystemService(NotificationManager::class.java).activeNotifications.map { it.tag to it.id }.toSet()
        val gone = old.filter { o -> new.none { it.id == o.id && it.day == o.day && it.start == o.start } }.onEach { remove(c, it.id) }
        keep(c, new)
        new.forEach { set(c, it) }
        // It was only sent, and has another id now: what it was saying goes on.
        gone.filter { TaskAlarmRules.waiting(it.id) }.forEach { o ->
            val real = new.firstOrNull { n -> n.title == o.title && n.day == o.day && n.start == o.start && old.none { it.id == n.id } } ?: return@forEach
            if (o.id to NOTIFICATION in seen) ring(c, real)
            if (o.id to MISSED in seen) missed(c, real)
        }
    }

    /** One ring, one time. Gives it back as it was left; null: already taken, or not its hour. */
    fun take(c: Context, id: String): TaskRing? = synchronized(lock) {
        val now = System.currentTimeMillis()
        val today = LocalDate.now(zone(c)).toString()   // never on the next day
        find(c, id)?.takeIf { TaskAlarmRules.due(it, now) && it.day == today }?.let { r ->
            // The phone's alarm first: cut in between, it still comes and finds the task due.
            TaskAlarmRules.taken(r, now).also { set(c, it); update(c, it) }
        }
    }

    /**
     * Shows the ring that was taken, and only then leaves the next one set.
     * Not if meanwhile it was done, moved or put off, or that person left:
     * checking and showing are one single step.
     */
    fun ringTaken(c: Context, taken: TaskRing, session: Int) = synchronized(lock) {
        // Meanwhile the service may have said its real id.
        val r = find(c, taken.id) ?: all(c).firstOrNull { it.title == taken.title && it.day == taken.day && it.start == taken.start && it.at == taken.at }
        if (Api.get(c).session != session || r == null || r.day != taken.day || r.start != taken.start || r.at != taken.at) return@synchronized
        ring(c, r)
        val next = TaskAlarmRules.rang(r, System.currentTimeMillis(), zone(c))
        update(c, next)
        if (next.at == 0L) missed(c, r)
    }

    /** The last ring: if nobody answers it, this stays, without sound. Any answer takes it away. */
    private fun missed(c: Context, r: TaskRing) {
        val open = PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(c, Tones.quietChannel(c, "info", "Mensajes")).setSmallIcon(R.drawable.ic_notice).setColor(0xFF111827.toInt())
            .setContentTitle("Sigue pendiente: ${r.title}").setContentText("Era a las ${clock(r.start)}. Ya no volverá a sonar.")
            .setContentIntent(open).setAutoCancel(true).setVisibility(Notification.VISIBILITY_SECRET).build()
        runCatching { c.getSystemService(NotificationManager::class.java).notify(r.id, MISSED, n) }
    }

    /** "En 10 minutos", for the hour that was on screen. If it moved meanwhile, its new hour is already set. */
    fun snooze(c: Context, seen: TaskRing) = answer(c, seen) { TaskAlarmRules.snoozed(it, System.currentTimeMillis(), zone(c)) }
    fun understood(c: Context, seen: TaskRing) { answer(c, seen, TaskAlarmRules::answered); offer(c, seen) }

    /** After "Ver y empezar", silent: the first step, one touch away. It goes by itself. */
    private fun offer(c: Context, r: TaskRing) {
        if (Focusing.load(c) != null || TaskAlarmRules.waiting(r.id)) return
        val go = PendingIntent.getBroadcast(c, RING, Intent(c, FocusReceiver::class.java).setAction(Focusing.START).setData(Uri.parse("isiteki:task/${r.id}"))
            .putExtra(EXTRA_ID, r.id).putExtra("title", r.title).putExtra(Focusing.EXTRA_OWNER, Api.get(c).userId), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(c, Tones.quietChannel(c, "info", "Mensajes")).setSmallIcon(R.drawable.ic_notice).setColor(0xFF111827.toInt())
            .setContentTitle(r.title).setContentText("¿Empiezas ahora?").setAutoCancel(true).setTimeoutAfter(20 * 60_000L).setVisibility(Notification.VISIBILITY_SECRET)
            .setContentIntent(PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            .addAction(Notification.Action.Builder(null as android.graphics.drawable.Icon?, "Empezar ${Focusing.lengths(c).first} min", go).build()).build()
        runCatching { c.getSystemService(NotificationManager::class.java).notify(r.id, OFFER, n) }
    }
    fun offerGone(c: Context, id: String) { c.getSystemService(NotificationManager::class.java).cancel(id, OFFER) }

    private fun answer(c: Context, seen: TaskRing, how: (TaskRing) -> TaskRing) = synchronized(lock) {
        val r = find(c, seen.id)
        if (r != null && r.day == seen.day && r.start == seen.start) update(c, how(r))
        silence(c, seen.id)   // last: once it is quiet, the next one is already kept
    }

    /**
     * Marks it done from a notice, the same way as inside the app: kept in
     * the phone first, so without connection it is not lost. Waits a moment
     * for it to be sent. False: the phone could not keep it. Not for the main thread.
     */
    fun done(c: Context, id: String, title: String): Boolean {
        val main = kotlinx.coroutines.Dispatchers.Main
        if (!kotlinx.coroutines.runBlocking(main) { Store.get(c).complete(id, title) }) return false
        try { Api.get(c).askQuickly { kotlinx.coroutines.withContext(main) { Store.get(c).catchUp() }; JSONObject() } }
        catch (e: SignedOut) { PlanAlarm.sessionEnded(c) } catch (e: java.util.concurrent.CancellationException) { }   // someone else is here now
        return true
    }

    private fun remove(c: Context, id: String) {
        c.getSystemService(AlarmManager::class.java).cancel(fire(c, id))
        silence(c, id); offerGone(c, id)
    }

    private fun update(c: Context, r: TaskRing) = synchronized(lock) {
        val list = all(c)
        if (list.any { it.id == r.id }) { keep(c, list.map { if (it.id == r.id) r else it }); set(c, r) }
    }

    /** Every alarm that is kept, set again: one that was kept but never set (the app was closed in between) is not lost. */
    fun setAgain(c: Context) = synchronized(lock) {
        val today = LocalDate.now(zone(c)).toString()
        all(c).filter { it.at > System.currentTimeMillis() || (it.at > 0 && it.day == today) }.forEach { set(c, it) }
    }

    /** Done from the alarm itself. What was asked before this does not know it, and cannot put it back. */
    fun forget(c: Context, id: String, session: Int) = synchronized(lock) {
        if (Api.get(c).session != session) return@synchronized
        lastAsked = SystemClock.elapsedRealtime()
        remove(c, id); keep(c, all(c).filter { it.id != id })
    }

    fun quiet(c: Context, id: String) = c.getSystemService(NotificationManager::class.java).cancel(id, NOTIFICATION)
    fun silence(c: Context, id: String) = c.getSystemService(NotificationManager::class.java).run { cancel(id, NOTIFICATION); cancel(id, MISSED) }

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
    fun cancelAll(c: Context) = synchronized(lock) { c.getSystemService(AlarmManager::class.java).cancel(refresh(c)); kept(c).forEach { remove(c, it.id) }; prefs(c).edit().clear().commit(); changes++
        // The ones with a tag are of a task, also of one that is no longer kept here.
        c.getSystemService(NotificationManager::class.java).run { activeNotifications.filter { it.tag != null }.forEach { cancel(it.tag, it.id) } }
    }

    /** Locked with a PIN, a pattern or a fingerprint: anyone may be holding the phone. */
    fun locked(c: Context) = c.getSystemService(android.app.KeyguardManager::class.java).run { isDeviceLocked || (isDeviceSecure && isKeyguardLocked) }

    /** "Hecha" from a notice. From Android 12 the phone itself asks to unlock first; before, it is checked here. */
    fun mayMark(c: Context) = android.os.Build.VERSION.SDK_INT >= 31 || !locked(c)

    private fun ring(c: Context, r: TaskRing) {
        val open = PendingIntent.getActivity(c, OPEN,
            Intent(c, TaskAlarmActivity::class.java).setData(Uri.parse("isiteki:task/${r.id}")).putExtra(EXTRA_ID, r.id).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        // Locked, anyone may be holding the phone: never which task, nor marking it.
        fun notice(secret: Boolean) = Notification.Builder(c, Tones.taskChannel(c))
            .setSmallIcon(R.drawable.ic_notice).setColor(0xFF111827.toInt())
            .setContentTitle(if (secret) "Tienes una tarea" else r.title)
            .setContentText("Es la hora: ${clock(r.start)}")
            .setCategory(Notification.CATEGORY_ALARM)
            .setContentIntent(open)
            .addAction(Notification.Action.Builder(null as android.graphics.drawable.Icon?, "Ver y empezar", understand(c, r)).build()).addAction(button(c, r, LATER, "En 10 min"))
            .apply { if (!secret && !TaskAlarmRules.waiting(r.id)) addAction(button(c, r, DONE, "Hecha")) }
        val n = notice(locked(c))
            .setVisibility(Notification.VISIBILITY_PRIVATE).setPublicVersion(notice(true).build())
            .setFullScreenIntent(open, true)
            .setTimeoutAfter(45_000L)                   // like a call: it rings 45 seconds
            .build()
        n.flags = n.flags or Notification.FLAG_INSISTENT   // keeps sounding until answered
        runCatching { c.getSystemService(NotificationManager::class.java).notify(r.id, NOTIFICATION, n) }
    }

    /** "Ver y empezar" opens the app on that task. Through the screen of the alarm, which nobody else can call. */
    private fun understand(c: Context, r: TaskRing) = PendingIntent.getActivity(c, UNDERSTAND, Intent(c, TaskAlarmActivity::class.java).setAction(OK).setData(Uri.parse("isiteki:task/${r.id}"))
        .putExtra(EXTRA_ID, r.id).putExtra(EXTRA_DAY, r.day).putExtra(EXTRA_START, r.start).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun button(c: Context, r: TaskRing, what: String, text: String): Notification.Action {
        val go = PendingIntent.getBroadcast(c, RING, Intent(c, TaskAnswerReceiver::class.java).setAction(what).setData(Uri.parse("isiteki:task/${r.id}"))
            .putExtra(EXTRA_ID, r.id).putExtra(EXTRA_DAY, r.day).putExtra(EXTRA_START, r.start), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return Notification.Action.Builder(null as android.graphics.drawable.Icon?, text, go)
            .apply { if (what == DONE && android.os.Build.VERSION.SDK_INT >= 31) setAuthenticationRequired(true) }.build()
    }

    /** Something went wrong with the app closed: said without sound. */
    fun tell(c: Context, title: String, text: String) {
        val open = PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(c, Tones.quietChannel(c, "info", "Mensajes")).setSmallIcon(R.drawable.ic_notice).setContentTitle(title).setContentText(text)
            .setContentIntent(open).setAutoCancel(true).setVisibility(Notification.VISIBILITY_SECRET).build()
        runCatching { c.getSystemService(NotificationManager::class.java).notify(12, n) }
    }
}

/** The hour of a task came. Ask the service first: done, deleted or moved from Claude, it does not ring. */
class TaskAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val c = context.applicationContext
        val id = intent.getStringExtra(TaskAlarm.EXTRA_ID) ?: return
        val api = Api.get(c)
        val session = api.session
        if (!api.signedIn) { PlanAlarm.sessionEnded(c); return }
        val taken = TaskAlarm.take(c, id) ?: return
        if (Focusing.load(c)?.let { FocusRules.workingOn(it, id, System.currentTimeMillis()) } == true) { TaskAlarm.understood(c, taken); return }   // already working on it
        val result = goAsync()
        thread {
            try {
                val asked = SystemClock.elapsedRealtime()
                val a = try { api.askQuickly { api.call("alarms") } } catch (e: SignedOut) {
                    PlanAlarm.sessionEnded(c); return@thread
                } catch (e: java.util.concurrent.CancellationException) { return@thread }
                // Not reached: ring by what is known. An alarm that stays silent is worse than one too many.
                // And ask again soon: if it was done or moved, it stops.
                try {
                    if (a?.optBoolean("ok") == true) TaskAlarm.sync(c, a.optJSONArray("items").tasks(), a.optString("timezone"), asked, session)
                    else if (a == null && api.session == session) TaskAlarm.lookAgain(c, TaskAlarm.RETRY)
                } catch (e: Exception) { android.util.Log.w("isiteki", "strange answer: ${e.javaClass.simpleName}") }   // it rings all the same
                Lit.watch(c) { TaskAlarm.ringTaken(c, taken, session) }
            } finally {
                result.finish()
            }
        }
    }
}

/** "En 10 min" and "Hecha", touched on the notice itself. */
class TaskAnswerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val c = context.applicationContext
        val id = intent.getStringExtra(TaskAlarm.EXTRA_ID) ?: return
        val seen = TaskAlarm.find(c, id)?.copy(day = intent.getStringExtra(TaskAlarm.EXTRA_DAY) ?: return, start = intent.getStringExtra(TaskAlarm.EXTRA_START) ?: return)
        if (seen == null) { TaskAlarm.silence(c, id); return }
        when (intent.action) {
            TaskAlarm.LATER -> TaskAlarm.snooze(c, seen)
            TaskAlarm.DONE -> {
                TaskAlarm.silence(c, id)
                if (!TaskAlarm.mayMark(c)) { TaskAlarm.tell(c, "Desbloquea para marcarla", "Con el teléfono bloqueado no se marca nada como hecho."); return }
                val result = goAsync()
                thread {
                    try { if (!TaskAlarm.done(c, id, seen.title)) TaskAlarm.tell(c, "No se pudo marcar como hecha", "Ábrela en Isiteki y márcala ahí.") }
                    finally { result.finish() }
                }
            }
        }
    }
}

/** Every 15 minutes or so (an hour at night), with the app closed: what did Claude change? Without an answer nothing changes; it looks again later. */
class TaskRefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val c = context.applicationContext
        val api = Api.get(c)
        val session = api.session
        if (!api.signedIn) { PlanAlarm.sessionEnded(c); return }
        TaskAlarm.lookAgain(c)
        TaskAlarm.setAgain(c)
        Focusing.send(c)
        val asked = Store.Companion.Asked(c)
        val result = goAsync()
        thread {
            try {
                val main = kotlinx.coroutines.Dispatchers.Main
                // Something still waits to be sent: it goes first, the way the app does it.
                val a = if (Pending(c).any) api.askQuickly { kotlinx.coroutines.withContext(main) { Store.get(c).catchUp() }; JSONObject() }
                        else api.askQuickly { api.call("home") }   // the alarms, and with them the copy the app opens with
                if (a?.optBoolean("ok") == true) kotlinx.coroutines.runBlocking(main) { Store.arrived(c, a, asked) }
                else if (a == null && api.session == session && !intent.getBooleanExtra(TaskAlarm.EXTRA_RETRY, false)) TaskAlarm.lookAgain(c, TaskAlarm.RETRY)
            } catch (e: SignedOut) {
                PlanAlarm.sessionEnded(c)
            } catch (e: java.util.concurrent.CancellationException) {
                // someone else signed in meanwhile: this answer is nobody's
            } catch (e: Exception) {
                android.util.Log.w("isiteki", "the look failed: ${e.javaClass.simpleName}")   // the alarms already set stay set
            } finally {
                result.finish()
            }
        }
    }
}

/**
 * A screen that shows above the lock. `locked`: only what anyone may see.
 * It covers at once when it stops being seen, and uncovers only after the
 * phone says twice that it is open: while it locks, it may still say so.
 */
abstract class OverLockActivity : ComponentActivity() {
    protected var locked by mutableStateOf(true)
    private var session = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = Api.get(this).session
        Lit.opened()
    }
    override fun onNewIntent(intent: android.content.Intent) { super.onNewIntent(intent); Lit.opened() }
    override fun onStop() { super.onStop(); locked = true }

    protected fun overLock(turnOn: Boolean) {
        if (android.os.Build.VERSION.SDK_INT >= 27) { setShowWhenLocked(true); setTurnScreenOn(turnOn) }
        else @Suppress("DEPRECATION") window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or if (turnOn) android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON else 0)
    }

    /** While it is open: is the phone locked now? And if that person signed out, it closes. */
    @androidx.compose.runtime.Composable
    protected fun WatchLock() = androidx.compose.runtime.LaunchedEffect(Unit) {
        var open = 0
        while (true) {
            delay(250)
            if (Api.get(this@OverLockActivity).session != session) { locked = true; finish(); break }
            open = if (!TaskAlarm.locked(this@OverLockActivity) && lifecycle.currentState == androidx.lifecycle.Lifecycle.State.RESUMED) open + 1 else 0
            if (open == 0) locked = true else if (open >= 2) locked = false
        }
    }
}

/**
 * Full screen: the hour, the task, and three answers. With the phone locked it
 * does not say which task, nor lets anyone mark it: that asks to unlock.
 */
class TaskAlarmActivity : OverLockActivity() {
    private var shown by mutableStateOf<TaskRing?>(null)
    private var problem by mutableStateOf<String?>(null)

    /** What to show now. Nothing left (done elsewhere, moved to another hour, or that person signed out): it closes. */
    private fun look() {
        if (TaskAlarm.locked(this)) locked = true
        val r = TaskAlarm.find(this, intent.getStringExtra(TaskAlarm.EXTRA_ID) ?: "")
        val before = shown
        shown = r?.takeIf { before == null || (it.day == before.day && it.start == before.start) }
        if (shown == null) finish()
        else if (intent.action == TaskAlarm.OK) { intent.action = null; if (r!!.day == intent.getStringExtra(TaskAlarm.EXTRA_DAY) && r.start == intent.getStringExtra(TaskAlarm.EXTRA_START)) understood(r) }
    }

    /** Quiet at once; then, unlocked, the app on that task. Whoever does not unlock just leaves it answered. */
    private fun understood(r: TaskRing) {
        TaskAlarm.understood(this, r)
        fun open() { startActivity(Intent(this, MainActivity::class.java).putExtra(TaskAlarm.EXTRA_ID, r.id).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)); finish() }
        if (!TaskAlarm.locked(this)) { open(); return }
        getSystemService(android.app.KeyguardManager::class.java).requestDismissKeyguard(this, object : android.app.KeyguardManager.KeyguardDismissCallback() {
            override fun onDismissSucceeded() = open()
            override fun onDismissCancelled() = finish()
            override fun onDismissError() = finish()
        })
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        problem = null; shown = null
        look()
    }

    override fun onResume() { super.onResume(); look() }

    private fun unlock(r: TaskRing) {
        if (!TaskAlarm.locked(this)) return   // already open: it is about to be shown, still sounding
        TaskAlarm.silence(this, r.id)
        getSystemService(android.app.KeyguardManager::class.java).requestDismissKeyguard(this,
            object : android.app.KeyguardManager.KeyguardDismissCallback() { override fun onDismissSucceeded() = look() })
    }

    private fun done(r: TaskRing) {
        if (TaskAlarm.locked(this)) { locked = true; return }   // locked since it was last looked at
        TaskAlarm.silence(this, r.id)
        if (Store.get(this).complete(r.id, r.title)) finish()
        else problem = "No se pudo guardar en este teléfono. Prueba otra vez."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overLock(turnOn = true)
        look()
        setContent {
            androidx.compose.runtime.LaunchedEffect(TaskAlarm.changes) { look() }
            WatchLock()
            val r = shown ?: return@setContent
            // Back: quiet, and nothing is answered. It asks again later, as when nobody was there.
            androidx.activity.compose.BackHandler { TaskAlarm.quiet(this@TaskAlarmActivity, r.id); finish() }
            Column(Modifier.fillMaxSize().background(C.streakBg).systemBarsPadding().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(I.alarm, C.streakInk, 44.dp)
                    Gap(24.dp)
                    Text(clock(r.start), style = T.big)
                    Gap(8.dp)
                    Text(if (locked) "Tienes una tarea" else r.title, style = T.first.copy(fontSize = 28.sp, lineHeight = 32.sp), color = C.streakInk, textAlign = TextAlign.Center,
                        maxLines = 5, overflow = TextOverflow.Ellipsis)
                    if (!locked) Phrases.of(this@TaskAlarmActivity, Moment.Hour, r.at / 1000)?.let { Gap(20.dp); Text(it, style = T.row.copy(fontWeight = FontWeight.SemiBold, fontSize = 17.sp), color = C.streakInk, textAlign = TextAlign.Center) }
                    problem?.let { Gap(16.dp); Text(it, style = T.row.copy(fontWeight = FontWeight.SemiBold), color = C.dangerInk, textAlign = TextAlign.Center) }
                }
                val again = TaskAlarmRules.snoozed(r, System.currentTimeMillis(), TaskAlarm.zone(this@TaskAlarmActivity)).at > 0
                MainButton("Ver y empezar", icon = I.play) { understood(r) }
                Gap(8.dp)
                Row(horizontalArrangement = rowArrangement) {
                    if (again) EdgeButton("En 10 min", modifier = Modifier.weight(1f), edge = false) { TaskAlarm.snooze(this@TaskAlarmActivity, r); finish() }
                    if (locked) EdgeButton("Ver cuál es", modifier = Modifier.weight(1f), edge = false) { unlock(r) }
                    else if (!TaskAlarmRules.waiting(r.id)) EdgeButton("Hecha", modifier = Modifier.weight(1f), edge = false) { done(r) }
                }
            }
        }
    }
}
