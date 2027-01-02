package app.isiteki

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.concurrent.thread

/**
 * When the planning alarm rings. Pure rules, with their own tests
 * (AlarmTimesTest): nothing here touches Android.
 */
object AlarmTimes {
    /** No more rings from here: there is no time left to snooze. */
    val lastCall: LocalTime = LocalTime.of(23, 30)

    /** The next daily ring strictly after `now`. */
    fun next(now: LocalDateTime, hour: Int, minute: Int): LocalDateTime {
        val today = now.toLocalDate().atTime(hour, minute)
        return if (today.isAfter(now)) today else today.plusDays(1)
    }

    /** "Recordarme en 30 minutos": when that is, unless that passes the last call or the day. Seconds do not count. */
    fun repeat(now: LocalDateTime): LocalDateTime? {
        val again = now.truncatedTo(ChronoUnit.MINUTES).plusMinutes(30)
        return if (again.toLocalDate() == now.toLocalDate() && !again.toLocalTime().isAfter(lastCall)) again else null
    }

    /** The phone was off when the ring set for `due` had to sound, that day or days ago, and today's hour has passed too. */
    fun missed(due: LocalDateTime, now: LocalDateTime, hour: Int, minute: Int) =
        !due.isAfter(now) && !now.toLocalTime().isBefore(LocalTime.of(hour, minute))

    /** Asked for at `now`, maybe hours after it rang: only while `day` is still to come. */
    fun later(now: LocalDateTime, day: String): LocalDateTime? = repeat(now)?.takeIf { day > now.toLocalDate().toString() }

    /** Whether "Recordarme en 30 minutos" is still offered. */
    fun canSnooze(now: LocalDateTime) = repeat(now) != null

    /**
     * Without connection. The day to plan is tomorrow by the service's
     * zone, not the phone's. It is known to be confirmed only if the last
     * thing the service said was about that same day.
     */
    fun withoutConnection(todayInServiceZone: LocalDate, knownDay: String?, knownConfirmed: Boolean): Pair<String, Boolean> {
        val target = todayInServiceZone.plusDays(1).toString()
        return target to (knownDay == target && knownConfirmed)
    }
}

object PlanAlarm {
    private const val DAILY = 1
    private const val REPEAT = 2
    const val NOTIFICATION = 10
    const val EXTRA_DAY = "day"
    const val EXTRA_PARTNER = "partner"
    const val EXTRA_STREAK = "streak"
    /** The date a repeat is for: it asks about that date, not about whatever "tomorrow" is when it rings. */
    private const val EXTRA_TARGET = "target"

    private fun prefs(c: Context) = c.getSharedPreferences("alarm", Context.MODE_PRIVATE)
    fun hour(c: Context) = prefs(c).getInt("hour", 21)
    fun minute(c: Context) = prefs(c).getInt("minute", 30)

    fun setTime(c: Context, hour: Int, minute: Int) {
        prefs(c).edit().putInt("hour", hour).putInt("minute", minute).apply()
        cancelRepeat(c)   // a repeat of the old hour means nothing now
        scheduleDaily(c)
    }

    /** What the service last said: the day to plan, its zone, and whether it is confirmed. */
    fun remember(c: Context, tomorrow: String, timezone: String, confirmed: Boolean) =
        prefs(c).edit().putString("day", tomorrow).putString("timezone", timezone).putBoolean("confirmed", confirmed).apply()

    /** For when the service cannot be asked: the day to plan and whether it is known to be confirmed. */
    fun withoutConnection(c: Context): Pair<String, Boolean> {
        val p = prefs(c)
        val zone = runCatching { ZoneId.of(p.getString("timezone", null)) }.getOrDefault(ZoneId.systemDefault())
        return AlarmTimes.withoutConnection(LocalDate.now(zone), p.getString("day", null), p.getBoolean("confirmed", false))
    }

    private fun fire(c: Context, code: Int, target: String? = null) = PendingIntent.getBroadcast(
        c, code, Intent(c, AlarmReceiver::class.java).apply { if (target != null) putExtra(EXTRA_TARGET, target) },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    fun target(intent: Intent): String? = intent.getStringExtra(EXTRA_TARGET)

    /** Tapping the alarm in the phone's own clock area only opens the app. It never fires the alarm. */
    private fun show(c: Context) = PendingIntent.getActivity(
        c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun setAt(c: Context, code: Int, millis: Long, target: String? = null) {
        val am = c.getSystemService(AlarmManager::class.java)
        // An alarm clock: exact, and it rings in battery saving too.
        runCatching { am.setAlarmClock(AlarmManager.AlarmClockInfo(millis, show(c)), fire(c, code, target)) }
            .onFailure { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, fire(c, code, target)) }   // exact alarms refused: it may come late
    }

    private fun millis(at: LocalDateTime) = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun scheduleDaily(c: Context) {
        val at = millis(AlarmTimes.next(LocalDateTime.now(), hour(c), minute(c)))
        prefs(c).edit().putLong("daily_at", at).apply()   // kept: after a restart it says whether today's was missed
        setAt(c, DAILY, at)
        Nudges.schedule(c)
        Morning.schedule(c)
        HabitAlarm.schedule(c)
    }

    fun scheduleRepeat(c: Context, day: String) {
        val again = AlarmTimes.later(LocalDateTime.now(), day)
        if (again == null) {
            cancelRepeat(c)
            android.widget.Toast.makeText(c, "Ya es tarde para recordártelo otra vez hoy.", android.widget.Toast.LENGTH_LONG).show()
            return
        }
        // Kept, with the date it is for: a restart must not lose it.
        prefs(c).edit().putLong("repeat_at", millis(again)).putString("repeat_day", day).apply()
        setAt(c, REPEAT, millis(again), day)
    }

    fun cancelRepeat(c: Context) {
        prefs(c).edit().remove("repeat_at").remove("repeat_day").apply()
        c.getSystemService(AlarmManager::class.java).cancel(fire(c, REPEAT))
    }

    /** After a restart the phone forgets its alarms: the daily one and a repeat that was still due. */
    fun restore(c: Context) {
        val due = prefs(c).getLong("daily_at", 0)   // read before the next one takes its place
        scheduleDaily(c)
        if (due > 0 && AlarmTimes.missed(Instant.ofEpochMilli(due).atZone(ZoneId.systemDefault()).toLocalDateTime(), LocalDateTime.now(), hour(c), minute(c))) {
            // The phone was off at the hour itself: ask now, and ring if tomorrow is not confirmed.
            c.sendBroadcast(Intent(c, AlarmReceiver::class.java))
            return
        }
        val at = prefs(c).getLong("repeat_at", 0)
        if (at > System.currentTimeMillis()) setAt(c, REPEAT, at, prefs(c).getString("repeat_day", null))
        else if (at > 0 && Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()).toLocalDate() == LocalDate.now())
            // It was due while the phone was off: check now, for the date it was set for.
            c.sendBroadcast(Intent(c, AlarmReceiver::class.java).apply { prefs(c).getString("repeat_day", null)?.let { putExtra(EXTRA_TARGET, it) } })
    }

    /** Signing out: no alarm for someone who is not here, and nothing of theirs remembered. */
    fun cancelAll(c: Context) = synchronized(this) {
        val am = c.getSystemService(AlarmManager::class.java)
        am.cancel(fire(c, DAILY)); am.cancel(fire(c, REPEAT))
        prefs(c).edit().remove("daily_at").remove("repeat_at").remove("repeat_day").remove("day").remove("timezone").remove("confirmed").apply()
        c.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION)
        Nudges.cancel(c)
        Morning.cancel(c)
        HabitAlarm.cancelAll(c)
        TaskAlarm.cancelAll(c)
        Focusing.clear(c)
    }

    /** The session ran out with the app closed: the same closing as signing out by hand. Nothing of that person rings, nor stays to be shown. */
    fun sessionEnded(c: Context) {
        Api.get(c).ifSignedOut { erase(c) }   // someone signed in meanwhile: what is kept now is theirs
        android.os.Handler(android.os.Looper.getMainLooper()).post { Store.sessionOver() }   // and what an open screen still shows
    }

    private fun erase(c: Context) {
        cancelAll(c)
        val copy = c.getSharedPreferences("last_copy", Context.MODE_PRIVATE)
        // Once, and only if nobody chose it: signing out by hand already took the copy away.
        if (copy.all.isNotEmpty()) TaskAlarm.tell(c, "Isiteki cerró tu sesión", "Tus alarmas no van a sonar hasta que entres otra vez.")
        copy.edit().clear().apply()
    }

    /** Something the phone needs so the alarm can ring, said in one line, and where to fix it. `permission`: the sheet of the permissions asks for it too. */
    class Problem(val text: String, val fix: Intent, val permission: Boolean = false)

    fun problem(c: Context): Problem? {
        val nm = c.getSystemService(NotificationManager::class.java)
        val channels = listOfNotNull(Tones.planChannel(c), Tones.taskChannel(c), if (Morning.minute(c) != null) Tones.morningChannel(c) else null)
        val pkg = Uri.parse("package:" + c.packageName)
        // Below "default" a channel makes no sound: it was silenced in the phone's settings.
        fun silent(id: String) = nm.getNotificationChannel(id).let { it != null && (it.importance < NotificationManager.IMPORTANCE_DEFAULT || it.sound == null) }
        if (!nm.areNotificationsEnabled() || channels.any(::silent))
            return Problem("Las alarmas no pueden sonar: los avisos están apagados o en silencio.",
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, c.packageName), permission = !nm.areNotificationsEnabled())
        // Before the two permissions below: without them it still sounds. Forgotten in silence after a meeting: the likeliest way for the rest of the day to go by without a sound. Vibrating is a choice, and it is felt.
        if (TaskAlarm.ringsToday(c) || HabitAlarm.ringsToday(c)) {
            val audio = c.getSystemService(android.media.AudioManager::class.java)
            if (nm.currentInterruptionFilter > NotificationManager.INTERRUPTION_FILTER_ALL)
                return Problem("No molestar está activado: puede que tus alarmas de hoy no se oigan.", Intent(Settings.ACTION_SOUND_SETTINGS))
            if (audio.ringerMode == android.media.AudioManager.RINGER_MODE_SILENT || (audio.ringerMode == android.media.AudioManager.RINGER_MODE_NORMAL && audio.getStreamVolume(android.media.AudioManager.STREAM_RING) == 0))
                return Problem("El teléfono está en silencio: tus alarmas de hoy no se van a oír.", Intent(Settings.ACTION_SOUND_SETTINGS))
        }
        if (Build.VERSION.SDK_INT >= 31 && !c.getSystemService(AlarmManager::class.java).canScheduleExactAlarms())
            return Problem("Las alarmas pueden llegar tarde: falta el permiso de alarmas.",
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, pkg), permission = true)
        if (Build.VERSION.SDK_INT >= 34 && !nm.canUseFullScreenIntent())
            return Problem("Las alarmas no pueden abrir la pantalla: falta ese permiso.",
                Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, pkg), permission = true)
        if (Lit.failed(c))
            return Problem("La última alarma sonó, pero el teléfono no la dejó abrir la pantalla.",
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, c.packageName), permission = true)
        return null
    }

    /**
     * Rings once. It comes back in 30 minutes only if the person asks for it:
     * by itself it went on until 11:30 pm, and it felt out of nowhere (Jesús,
     * December 30, 2026). Not if that person left meanwhile.
     */
    fun ring(c: Context, session: Int, day: String, partnerLine: String?, streakLine: String?) = synchronized(this) {
        if (Api.get(c).session != session) return@synchronized
        val open = PendingIntent.getActivity(c, 1,
            Intent(c, AlarmActivity::class.java).putExtra(EXTRA_DAY, day).putExtra(EXTRA_PARTNER, partnerLine).putExtra(EXTRA_STREAK, streakLine)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(c, Tones.planChannel(c))
            .setSmallIcon(R.drawable.ic_notice).setColor(0xFF111827.toInt())
            .setContentTitle("Hora de planificar mañana")
            .setContentText("Tienes hasta las 11:59 pm")   // the partner's name only on the screen, unlocked
            .setCategory(Notification.CATEGORY_ALARM)
            .setFullScreenIntent(open, true)
            .setContentIntent(open)
            .setAutoCancel(true)
            .addAction(Notification.Action.Builder(null as android.graphics.drawable.Icon?, "Planificar ahora", PendingIntent.getActivity(c, 2, Intent(c, MainActivity::class.java)
                .putExtra(EXTRA_DAY, day).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)).build())
            .apply {
                if (AlarmTimes.canSnooze(LocalDateTime.now())) addAction(Notification.Action.Builder(null as android.graphics.drawable.Icon?, "En 30 min", PendingIntent.getBroadcast(c, 3,
                    Intent(c, PlanLaterReceiver::class.java).putExtra(EXTRA_DAY, day), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)).build())
            }
            .setTimeoutAfter(45_000L)                   // like a call: it rings 45 seconds
            .build()
        n.flags = n.flags or Notification.FLAG_INSISTENT   // keeps sounding until answered
        runCatching { c.getSystemService(NotificationManager::class.java).notify(NOTIFICATION, n) }
        cancelRepeat(c)   // the one that just rang, if it was one
    }

    /** Asked for: quiet now, and again in 30 minutes for this same date. */
    fun later(c: Context, day: String?) = synchronized(this) {
        c.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION)
        if (day != null && Api.get(c).signedIn) scheduleRepeat(c, day)
    }
}

/** "En 30 min" on the notice. */
class PlanLaterReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = PlanAlarm.later(context.applicationContext, intent.getStringExtra(PlanAlarm.EXTRA_DAY))
}

/** The alarm fires: ask the service first; ring only if tomorrow is still not confirmed. */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val c = context.applicationContext
        val api = Api.get(c)   // the same one the screens use: one single idea of who is signed in
        if (!api.signedIn) { PlanAlarm.sessionEnded(c); return }
        PlanAlarm.scheduleDaily(c)
        val session = api.session
        val target = PlanAlarm.target(intent)   // a repeat: the date it was set for
        val result = goAsync()
        thread {
            try {
                var day: String
                var confirmed: Boolean
                var partnerLine: String? = null
                var streakLine: String? = null
                try {
                    val s = api.askQuickly { api.call("summary") } ?: throw java.io.IOException("no answer in time")
                    day = s.getString("tomorrow")
                    confirmed = s.getJSONObject("tomorrow_plan").getJSONObject("confirmation").getBoolean("confirmed")
                    if (api.session != session) return@thread
                    PlanAlarm.remember(c, day, s.optString("timezone"), confirmed)
                    // A repeat asks about the date it was set for, even if "tomorrow" moved meanwhile.
                    if (target != null && target != day) {
                        day = target
                        confirmed = (api.askQuickly { api.call("day", org.json.JSONObject().put("day", target)) } ?: throw java.io.IOException("no answer in time"))
                            .getJSONObject("confirmation").getBoolean("confirmed")
                    }
                    val streak = s.optJSONObject("streak")
                    // The partner's line is about the service's tomorrow: only said when ringing for that same day.
                    if (day == s.getString("tomorrow") && streak?.optJSONObject("partner")?.optBoolean("tomorrow_confirmed") == true)
                        partnerLine = "${streak.optString("partner_name")} ya confirmó su día. Faltas tú."
                    val n = streak?.optInt("streak") ?: 0
                    if (n > 0) streakLine = if (streak?.optBoolean("has_partner") == true) "Llevan ${if (n == 1) "1 día" else "$n días"} juntos"
                                            else "Llevas ${if (n == 1) "1 día" else "$n días"} planificando"
                } catch (e: SignedOut) {
                    PlanAlarm.sessionEnded(c)
                    return@thread
                } catch (e: java.util.concurrent.CancellationException) {
                    return@thread            // someone else signed in meanwhile: this answer is nobody's
                } catch (e: Exception) {
                    // The service cannot be asked. Go by the last thing it said:
                    // silent if that day was confirmed, ringing if not known.
                    val known = PlanAlarm.withoutConnection(c)
                    day = target ?: known.first; confirmed = known.first == day && known.second
                }
                if (api.session != session) return@thread   // never ring with the previous person's data
                if (confirmed) {
                    PlanAlarm.cancelRepeat(c)
                } else {
                    Lit.watch(c) { PlanAlarm.ring(c, session, day, partnerLine, streakLine) }
                }
            } finally {
                result.finish()
            }
        }
    }
}

/**
 * The phone restarted: alarms are lost, set them again.
 * The time zone changed: the daily one was set for the hour of the old zone.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val c = context.applicationContext
        if (!Api.get(c).signedIn) return
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED -> { PlanAlarm.restore(c); TaskAlarm.restore(c); Focusing.restore(c) }
            Intent.ACTION_TIMEZONE_CHANGED -> PlanAlarm.scheduleDaily(c)   // a repeat is 30 minutes from its ring, in any zone
        }
    }
}

/** Full screen, yellow: the hour, what it is for, and two buttons. */
class AlarmActivity : OverLockActivity() {
    /** What is on screen: the ring that opened it, and the hour it rang. */
    private class Ring(val intent: Intent, val now: LocalDateTime = LocalDateTime.now())
    private var ring by mutableStateOf<Ring?>(null)

    /** It rang again with this screen still open: the new ring replaces the old one. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        ring = Ring(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
        ring = Ring(intent)
        fun silence() = getSystemService(NotificationManager::class.java).cancel(PlanAlarm.NOTIFICATION)
        setContent {
            WatchLock()
            val shown = ring ?: return@setContent
            val day = shown.intent.getStringExtra(PlanAlarm.EXTRA_DAY)
            val partner = shown.intent.getStringExtra(PlanAlarm.EXTRA_PARTNER)
            val streak = shown.intent.getStringExtra(PlanAlarm.EXTRA_STREAK)
            val now = shown.now
            AlarmFace(I.alarm, now, "Hora de planificar mañana", middle = {
                if (partner != null && !locked) /* anyone may be holding the phone */ Text(partner, style = T.row.copy(fontWeight = FontWeight.SemiBold, fontSize = 17.sp), color = C.streakInk, textAlign = TextAlign.Center)
                Text("Tienes hasta las 11:59 pm.", style = T.row.copy(fontWeight = FontWeight.SemiBold, fontSize = 17.sp), color = C.streakInk, textAlign = TextAlign.Center)
                if (streak != null && !locked) {
                    Gap(32.dp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(I.flame, C.streakInk, 22.dp); GapW(10.dp)
                        Text(streak, style = T.row, color = C.streakInk)
                    }
                }
            }) {
                MainButton("Planificar ahora", icon = I.sunrise) {
                    silence()
                    startActivity(Intent(this@AlarmActivity, MainActivity::class.java).putExtra(PlanAlarm.EXTRA_DAY, day)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    finish()
                }
                if (AlarmTimes.canSnooze(now)) {
                    Gap(8.dp)
                    Quiet("Recordarme en 30 minutos", C.streakInk, Modifier.fillMaxWidth()) {
                        PlanAlarm.later(this@AlarmActivity, day)
                        finish()
                    }
                }
            }
        }
    }
}

/** What the alarms of planning and of the morning look like: yellow, the hour very big, what it is for, and the buttons below. */
@androidx.compose.runtime.Composable
fun AlarmFace(icon: String, now: LocalDateTime, title: String, middle: @androidx.compose.runtime.Composable () -> Unit, buttons: @androidx.compose.runtime.Composable () -> Unit) {
    Column(Modifier.fillMaxSize().background(C.streakBg).systemBarsPadding().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, C.streakInk, 44.dp)
            Gap(24.dp)
            Text(clock("%02d:%02d".format(now.hour, now.minute)), style = T.big)
            Gap(8.dp)
            Text(title, style = T.first.copy(fontSize = 28.sp, lineHeight = 32.sp), color = C.streakInk, textAlign = TextAlign.Center)
            Gap(16.dp)
            middle()
        }
        buttons()
    }
}
