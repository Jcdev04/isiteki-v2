package app.isiteki

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

/**
 * The session of this phone: kept here first, shown on the fixed notice, and
 * sent to the service behind. The countdown is drawn by Android itself, so
 * nothing of the app has to stay running.
 */
object Focusing {
    private const val FIXED = 20
    private const val ALERT = 21
    const val EXTRA_OPEN = "focus"
    const val EXTRA_STOP = "focus_stop"
    const val TICK = "app.isiteki.focus.TICK"
    const val PAUSE = "app.isiteki.focus.PAUSE"
    const val RESUME = "app.isiteki.focus.RESUME"
    const val NEXT = "app.isiteki.focus.NEXT"
    const val DONE = "app.isiteki.focus.DONE"
    const val SHOW = "app.isiteki.focus.SHOW"
    const val START = "app.isiteki.focus.START"
    const val FINISH = "app.isiteki.focus.FINISH"
    const val EXTRA_OWNER = "owner"

    private fun prefs(c: Context) = c.getSharedPreferences("focus", Context.MODE_PRIVATE)
    private fun settings(c: Context) = c.getSharedPreferences("focus_settings", Context.MODE_PRIVATE)
    private val sender = java.util.concurrent.Executors.newSingleThreadExecutor()
    private var read = false
    private var changedAt = 0L

    /** The one that is open, or null. Every screen looks at it. */
    var now by mutableStateOf<Focus?>(null); private set
    /** Grows when the focus screen has to open. `stopping`: and ask whether to leave it. */
    var asked by mutableStateOf(0); private set
    var stopping by mutableStateOf(false)
    fun open(stop: Boolean = false) { stopping = stop; asked++ }

    fun lengths(c: Context) = settings(c).getInt("work", 25) to settings(c).getInt("rest", 5)
    fun setLengths(c: Context, work: Int, rest: Int) = settings(c).edit().putInt("work", work).putInt("rest", rest).apply()

    /** Standing on the desk, seen over the lock: this device only. */
    fun desk(c: Context) = settings(c).getBoolean("desk", false)
    fun setDesk(c: Context, on: Boolean) { settings(c).edit().putBoolean("desk", on).commit(); if (now != null) showAgain(c) }   // its notice opens the other screen

    /** The countdown for that activity: the time it already has, the last one it was given, or the last one of all. */
    fun timerFor(c: Context, title: String, duration: Int?): Int = duration?.coerceAtMost(FocusRules.LONGEST)
        ?: timers(c).optInt(title.trim().lowercase()).takeIf { it > 0 } ?: settings(c).getInt("timer", 30)
    /** By its words, not its id: "Entrenar" of tomorrow is another task and the same activity. Goes away when signing out. */
    private fun timers(c: Context) = runCatching { JSONObject(prefs(c).getString("timers", "{}")!!) }.getOrDefault(JSONObject())
    private fun keepTimer(c: Context, title: String, min: Int) {
        val all = timers(c)
        val key = title.trim().lowercase()
        all.remove(key)
        while (all.length() >= 100) all.remove(all.keys().next())
        prefs(c).edit().putString("timers", all.put(key, min).toString()).commit()
        settings(c).edit().putInt("timer", min).apply()
    }

    /** What the phone kept. Of another person, or nobody's: nothing. */
    @Synchronized fun load(c: Context): Focus? {
        if (!read) {
            read = true
            if (prefs(c).getString("owner", null) == Api.get(c).userId) now = runCatching { prefs(c).getString("now", null)?.let { JSONObject(it).toFocus() } }.getOrNull()
        }
        return now
    }

    @Synchronized fun start(c: Context, taskId: String?, title: String, small: Boolean = false, timer: Int? = null) {
        load(c)
        val t = System.currentTimeMillis()
        now?.let { keep(c, FocusRules.finish(FocusRules.at(it, t), t)) }   // one at a time: its time is kept
        val (work, rest) = lengths(c)
        val id = UUID.randomUUID().toString()
        if (timer != null) keepTimer(c, title, timer)
        set(c, if (timer != null) FocusRules.timer(id, taskId, title, t, timer) else FocusRules.start(id, taskId, title, t, work, rest, if (small) FocusRules.SMALL else work))
        manager(c).cancel(ALERT); taskId?.let { TaskAlarm.offerGone(c, it) }
    }

    fun pause(c: Context) = change(c, FocusRules::pause)
    fun resume(c: Context) = change(c, FocusRules::resume)
    fun next(c: Context) = change(c, FocusRules::next)
    fun finish(c: Context) = change(c, FocusRules::finish)

    /** Which wait was already called for: of this session, and this moment of it. */
    private fun key(f: Focus) = "${f.id}/${f.revision}"

    /** The end of a countdown calls until somebody is there; then it does not call again. The question stays, in silence. */
    @Synchronized fun hush(c: Context) {
        val f = now?.takeIf { it.timer && it.phase == Phase.Ready } ?: return
        if (prefs(c).getString("called", null) != key(f)) prefs(c).edit().putString("called", key(f)).commit()
        // Asked to Android: the app may have been closed since it began to sound.
        if (manager(c).activeNotifications.any { it.id == ALERT && it.notification.flags and android.app.Notification.FLAG_INSISTENT != 0 }) over(c, f, sound = false)
    }

    @Synchronized private fun change(c: Context, how: (Focus, Long) -> Focus) {
        val t = System.currentTimeMillis()
        val f = load(c) ?: return
        manager(c).cancel(ALERT)
        set(c, how(FocusRules.at(f, t), t))
    }

    /** A part may have ended: the alarm says so, and so does the open screen. Whoever comes first moves it, and it sounds once. */
    @Synchronized fun tick(c: Context) {
        val t = System.currentTimeMillis()
        val f = load(c) ?: return
        val new = FocusRules.at(f, t)
        val nudge = new == f && f.phase == Phase.Ready && t >= f.endsAt!! + FocusRules.NUDGE && t < f.endsAt + FocusRules.NUDGE + FocusRules.MIN && prefs(c).getString("called", null) != key(f)
        if (new == f && !nudge) { wake(c, f); return }
        if (nudge) prefs(c).edit().putString("called", key(f)).commit()
        if (new != f) set(c, new) else wake(c, f)
        // Found out long after: it is shown, and does not sound for something that passed.
        if (!new.ended && new.phase != Phase.Work) alert(c, new, sound = nudge || t - (if (new.phase == Phase.Rest) new.endsAt!! - new.phaseMin * FocusRules.MIN else new.endsAt!!) < FocusRules.MIN)
    }

    /** What the service has, at each load. This phone's own changes go first; `askedAt`: an answer from before the last one is not used. */
    @Synchronized fun adopt(c: Context, current: JSONObject?, askedAt: Long) {
        load(c)
        if (unsent(c).length() > 0) { send(c); return }
        if (askedAt < changedAt) return
        val theirs = current?.toFocus()
        val mine = now
        if (theirs == null) { if (mine != null) leave(c, null) }
        else if (mine == null || mine.id != theirs.id || theirs.revision > mine.revision) leave(c, theirs).also { tick(c) }
    }

    @Synchronized fun restore(c: Context) { load(c)?.let { show(c, it); tick(c) } }
    @Synchronized fun clear(c: Context) { leave(c, null); prefs(c).edit().clear().commit(); settings(c).edit().remove("desk").remove("timer").commit(); countUnsent(c) }   // the next person turns the desk on, or not

    private fun set(c: Context, f: Focus) {
        changedAt = SystemClock.elapsedRealtime()
        if (f == now) { show(c, f); return }
        keep(c, f); leave(c, f.takeIf { !it.ended }); send(c)
    }

    private fun leave(c: Context, f: Focus?) {
        now = f
        if (f?.phase == Phase.Work) manager(c).cancel(ALERT)   // it goes on, or another device paused it before: nothing ended
        prefs(c).edit().putString("owner", Api.get(c).userId).apply { if (f == null) remove("now") else putString("now", f.toJson().toString()) }.commit()
        if (f == null) { manager(c).cancel(FIXED); manager(c).cancel(ALERT); c.getSystemService(AlarmManager::class.java).cancel(broadcast(c, TICK)) } else show(c, f)
    }

    // ------------------------------------------------------------- service

    /** The last state of each session the service still does not have. */
    private fun unsent(c: Context) = runCatching { JSONObject(prefs(c).getString("unsent", "{}")!!) }.getOrDefault(JSONObject())
    @Synchronized private fun keep(c: Context, f: Focus) {
        prefs(c).edit().putString("owner", Api.get(c).userId).putString("unsent", unsent(c).put(f.id, f.toJson()).toString()).commit()
        countUnsent(c)
    }
    /** Seconds on each task, of sessions that ended and the service has not counted yet. */
    var unsentByTask by mutableStateOf(mapOf<String, Int>()); private set
    @Synchronized fun countUnsent(c: Context) {
        val all = unsent(c)
        unsentByTask = all.keys().asSequence().map { all.getJSONObject(it).toFocus() }.filter { it.ended && it.taskId != null }.groupBy { it.taskId!! }.mapValues { (_, l) -> l.sumOf { it.workedSec } }
    }
    @Synchronized private fun sent(c: Context, f: JSONObject) {
        val all = unsent(c)
        if (all.optJSONObject(f.getString("id"))?.optInt("revision") == f.getInt("revision")) { changedAt = SystemClock.elapsedRealtime(); all.remove(f.getString("id")); prefs(c).edit().putString("unsent", all.toString()).commit(); if (f.optBoolean("ended")) Store.focusSaved() }
    }

    /**
     * What the service was left with. Two devices may change the same moment:
     * the first one stays, and the other takes it instead of going on with its own.
     */
    @Synchronized private fun settle(c: Context, f: Focus, current: JSONObject?) {
        val mine = now
        if (unsent(c).length() > 0 || !(if (mine == null) f.ended else mine.id == f.id && mine.revision == f.revision)) return   // it changed here since
        val theirs = current?.toFocus()
        if (theirs == null) { if (mine != null) leave(c, null) }
        else if (mine == null && theirs.id == f.id) {
            // Ended here, and another device had changed it first. Whoever ends it means it: once more, over what it is now.
            val t = System.currentTimeMillis()
            keep(c, FocusRules.finish(FocusRules.at(theirs, t), t)); send(c)
        } else if (mine == null || !FocusRules.same(mine, theirs)) { leave(c, theirs); tick(c) }
    }

    /** Behind, and in order. Without connection it stays, and goes with the next load. */
    fun send(c: Context, then: () -> Unit = {}) = sender.execute {
        try {
            val api = Api.get(c); val session = api.session
            val all = unsent(c)
            all.keys().asSequence().map { all.getJSONObject(it) }.sortedBy { it.getLong("started_at") }.toList().forEach { f ->
                if (api.session != session || !api.signedIn) return@forEach
                val r = kotlinx.coroutines.runBlocking { api.call("focus", JSONObject(f.toString()), write = true) }
                if (r.has("ok")) sent(c, f)   // refused too: asking again would be refused again
                if (r.has("current") && api.session == session) settle(c, f.toFocus(), r.optJSONObject("current"))
            }
        } catch (e: Exception) { android.util.Log.w("isiteki", "focus not sent: ${e.javaClass.simpleName}") } finally { then() }
    }

    // -------------------------------------------------------------- notices

    private fun manager(c: Context) = c.getSystemService(NotificationManager::class.java)
    private fun broadcast(c: Context, what: String) = PendingIntent.getBroadcast(c, 6, Intent(c, FocusReceiver::class.java).setAction(what), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    private fun screen(c: Context, stop: Boolean) = PendingIntent.getActivity(c, if (stop) 8 else 7, if (desk(c) && !stop) DeskActivity.intent(c) else
        Intent(c, MainActivity::class.java).putExtra(EXTRA_OPEN, true).putExtra(EXTRA_STOP, stop).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun wake(c: Context, f: Focus) {
        val am = c.getSystemService(AlarmManager::class.java)
        val at = FocusRules.wake(f, System.currentTimeMillis())
        if (at == null) { am.cancel(broadcast(c, TICK)); return }
        // As an alarm clock: a rest of 5 minutes ends on time also with the phone asleep.
        runCatching { am.setAlarmClock(AlarmManager.AlarmClockInfo(at, screen(c, false)), broadcast(c, TICK)) }
            .onFailure { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, broadcast(c, TICK)) }
    }

    /** Locked, it asks to unlock first: anyone may be holding the phone. */
    private fun done(c: Context) = NotificationCompat.Action.Builder(0, "Hecha", broadcast(c, DONE)).setAuthenticationRequired(true).build()

    private fun builder(c: Context, channel: String, title: String, text: String) = NotificationCompat.Builder(c, channel)
        .setSmallIcon(R.drawable.ic_notice).setColor(0xFF111827.toInt()).setContentTitle(title).setContentText(text)
        .setContentIntent(screen(c, false)).setCategory(NotificationCompat.CATEGORY_STOPWATCH).setOngoing(true)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)   // none of them says which task: the time may be seen over the lock

    /** Between parts there is nothing left to lose: it ends right there. With time left it is asked inside. */
    private fun end(c: Context, f: Focus) = if (f.phase == Phase.Work) screen(c, true) else broadcast(c, FINISH)

    /** The fixed one. Android counts down; the bar says how many parts of the four are done. */
    fun show(c: Context, f: Focus) {
        wake(c, f)
        if (f.phase == Phase.Ready) { manager(c).cancel(FIXED); return }   // the alert takes its place
        val rest = f.phase == Phase.Rest
        val left = (f.leftSec ?: 0) / 60 + 1
        val end = f.endsAt?.let { Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()) }
        val text = if (f.paused) "En pausa · quedan $left min" else (if (rest) "Descanso" else if (f.timer) "Cuenta regresiva" else "Bloque ${f.round}") + " · hasta las ${clockAt(end!!.hour * 60 + end.minute)}"
        fun dress(b: NotificationCompat.Builder) = b.setOnlyAlertOnce(true).setSilent(true).apply {
            if (f.endsAt != null) setWhen(f.endsAt).setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(true) else setShowWhen(false)
        }
        val channel = Tones.seenChannel(c, "focus_seen", "Enfoque en curso").also { manager(c).deleteNotificationChannel("focus") }   // the one before was hidden over the lock
        val b = dress(builder(c, channel, if (rest) "Descansa" else "Enfoque", text))
            .setDeleteIntent(broadcast(c, SHOW))   // swept away, it comes back while the session is open
        if (rest) b.addAction(0, "Volver ya", broadcast(c, NEXT))
        else {
            b.addAction(0, if (f.paused) "Seguir" else "Pausar", broadcast(c, if (f.paused) RESUME else PAUSE))
            if (f.taskId != null) b.addAction(done(c))
        }
        b.addAction(0, "Terminar", end(c, f))
        if (f.timer) b.setRequestPromotedOngoing(true)
        else if (Build.VERSION.SDK_INT >= 36) {
            val done = if (rest) (f.round - 1) % 4 + 1 else (f.round - 1) % 4
            b.setStyle(NotificationCompat.ProgressStyle().setProgressSegments(List(4) { NotificationCompat.ProgressStyle.Segment(1).setColor(if (rest) 0xFF15803D.toInt() else 0xFF111827.toInt()) }).setProgress(done))
                .setRequestPromotedOngoing(true)
        }
        if (f.paused) b.setShortCriticalText("$left min")
        post(c, FIXED, b)
    }

    /** A part ended: rest, or come back. */
    private fun alert(c: Context, f: Focus, sound: Boolean) {
        if (f.timer) { over(c, f, sound); return }
        val back = f.phase == Phase.Ready
        val small = f.justBegun
        val channel = if (back) Tones.channel(c, "enfoque_vuelve", "Fin del descanso", R.raw.enfoque_vuelve) else Tones.channel(c, "enfoque_descansa", "Hora de descansar", R.raw.enfoque_descansa)
        val b = if (back) builder(c, channel, if (small) "Ya empezaste. ¿Sigues?" else "Terminó el descanso", Phrases.of(c, Moment.Back, f.startedAt / 1000 + f.round) ?: if (small) "Un bloque de ${f.workMin} y lo dejas avanzado." else "Vuelve cuando quieras seguir.")
                .addAction(0, FocusRules.nextWord(f), broadcast(c, NEXT))
                .apply { if (f.taskId != null) addAction(done(c)) }.addAction(0, "Terminar", end(c, f))
            else builder(c, channel, "Bloque ${f.round} hecho. Descansa ${f.phaseMin} min.", "Levántate y suelta el teléfono.").setOngoing(false).setTimeoutAfter(30_000L)
        manager(c).cancel(ALERT)   // so that it sounds again
        if (back) b.setStyle(NotificationCompat.BigTextStyle())   // the whole phrase, not cut
        post(c, ALERT, b.setCategory(NotificationCompat.CATEGORY_ALARM).setPriority(NotificationCompat.PRIORITY_HIGH).setSilent(!sound))
    }

    /** The countdown is over. Like an alarm, up to 45 seconds; then it is said again without sound, by [SHOW]. */
    private fun over(c: Context, f: Focus, sound: Boolean) {
        manager(c).cancel(ALERT)
        val b = builder(c, Tones.channel(c, "enfoque_tiempo", "Fin de la cuenta regresiva", R.raw.tono_faro), "Terminó el tiempo", "¿Quedó hecha?")
            .apply { if (f.taskId != null) addAction(done(c)) }.addAction(0, FocusRules.nextWord(f), broadcast(c, NEXT)).addAction(0, "Terminar", end(c, f))
            .setCategory(NotificationCompat.CATEGORY_ALARM).setPriority(NotificationCompat.PRIORITY_HIGH).setSilent(!sound).setDeleteIntent(broadcast(c, SHOW))
        if (sound) b.setTimeoutAfter(45_000L)
        post(c, ALERT, b, insist = sound)
    }
    /** The notice of the end went away, by itself or by hand: it stays in silence while the session is open. */
    @Synchronized fun showAgain(c: Context) { val f = load(c) ?: return; if (f.phase == Phase.Ready) alert(c, f, sound = false) else show(c, f) }

    private fun post(c: Context, id: Int, b: NotificationCompat.Builder, insist: Boolean = false) {
        runCatching { manager(c).notify(id, b.build().apply { if (insist) flags = flags or android.app.Notification.FLAG_INSISTENT }) }
    }
}

/** The buttons of the notices and the end of each part, with the app closed. */
class FocusReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val c = context.applicationContext
        if (!Api.get(c).signedIn) { PlanAlarm.sessionEnded(c); return }
        val task = Focusing.load(c)
        when (intent.action) {
            Focusing.TICK -> Focusing.tick(c)
            Focusing.PAUSE -> Focusing.pause(c)
            Focusing.RESUME -> Focusing.resume(c)
            Focusing.NEXT -> Focusing.next(c)
            Focusing.SHOW -> { Focusing.showAgain(c); return }
            Focusing.START -> if (intent.getStringExtra(Focusing.EXTRA_OWNER) == Api.get(c).userId) Focusing.start(c, intent.getStringExtra(TaskAlarm.EXTRA_ID), intent.getStringExtra("title") ?: "Enfoque")
            Focusing.FINISH -> Focusing.finish(c)
            Focusing.DONE -> if (!TaskAlarm.mayMark(c)) { TaskAlarm.tell(c, "Desbloquea para marcarla", "Con el teléfono bloqueado no se marca nada como hecho."); return } else Focusing.finish(c)
        }
        val result = goAsync()
        kotlin.concurrent.thread {
            val until = SystemClock.elapsedRealtime() + 7_000
            val sent = java.util.concurrent.CountDownLatch(1)
            Focusing.send(c) { sent.countDown() }
            if (intent.action == Focusing.DONE && task?.taskId != null && !TaskAlarm.done(c, task.taskId, task.title)) TaskAlarm.tell(c, "No se pudo marcar como hecha", "Ábrela en Isiteki y márcala ahí.")
            sent.await(until - SystemClock.elapsedRealtime(), java.util.concurrent.TimeUnit.MILLISECONDS)
            result.finish()
        }
    }
}
