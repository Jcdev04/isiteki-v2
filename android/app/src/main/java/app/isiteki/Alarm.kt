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
import android.os.Build
import android.os.Bundle
import android.provider.Settings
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.runBlocking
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

    /** It was not answered: again in 30 minutes, unless that passes the last call or the day. Seconds do not count. */
    fun repeat(now: LocalDateTime): LocalDateTime? {
        val again = now.truncatedTo(ChronoUnit.MINUTES).plusMinutes(30)
        return if (again.toLocalDate() == now.toLocalDate() && !again.toLocalTime().isAfter(lastCall)) again else null
    }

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
    private const val CHANNEL = "plan"
    private const val DAILY = 1
    private const val REPEAT = 2
    const val NOTIFICATION = 10
    const val EXTRA_DAY = "day"
    const val EXTRA_PARTNER = "partner"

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

    private fun fire(c: Context, code: Int) = PendingIntent.getBroadcast(
        c, code, Intent(c, AlarmReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    /** Tapping the alarm in the phone's own clock area only opens the app. It never fires the alarm. */
    private fun show(c: Context) = PendingIntent.getActivity(
        c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun setAt(c: Context, code: Int, millis: Long) {
        val am = c.getSystemService(AlarmManager::class.java)
        // An alarm clock: exact, and it rings in battery saving too.
        runCatching { am.setAlarmClock(AlarmManager.AlarmClockInfo(millis, show(c)), fire(c, code)) }
            .onFailure { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, fire(c, code)) }   // exact alarms refused: it may come late
    }

    private fun millis(at: LocalDateTime) = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun scheduleDaily(c: Context) = setAt(c, DAILY, millis(AlarmTimes.next(LocalDateTime.now(), hour(c), minute(c))))

    fun scheduleRepeat(c: Context) {
        val again = AlarmTimes.repeat(LocalDateTime.now())
        if (again == null) { cancelRepeat(c); return }
        prefs(c).edit().putLong("repeat_at", millis(again)).apply()   // kept: a restart must not lose it
        setAt(c, REPEAT, millis(again))
    }

    fun cancelRepeat(c: Context) {
        prefs(c).edit().remove("repeat_at").apply()
        c.getSystemService(AlarmManager::class.java).cancel(fire(c, REPEAT))
    }

    /** After a restart the phone forgets its alarms: the daily one and a repeat that was still due. */
    fun restore(c: Context) {
        scheduleDaily(c)
        val at = prefs(c).getLong("repeat_at", 0)
        if (at > System.currentTimeMillis()) setAt(c, REPEAT, at)
        else if (at > 0 && Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()).toLocalDate() == LocalDate.now())
            c.sendBroadcast(Intent(c, AlarmReceiver::class.java))   // it was due while the phone was off: check now
    }

    /** Signing out: no alarm for someone who is not here, and nothing of theirs remembered. */
    fun cancelAll(c: Context) {
        val am = c.getSystemService(AlarmManager::class.java)
        am.cancel(fire(c, DAILY)); am.cancel(fire(c, REPEAT))
        prefs(c).edit().remove("repeat_at").remove("day").remove("timezone").remove("confirmed").apply()
        c.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION)
    }

    private fun channel(c: Context): NotificationManager {
        val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Alarma de planificar", NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build())
            enableVibration(true)
        })
        return nm
    }

    /** Something the phone needs so the alarm can ring, said in one line, and where to fix it. */
    class Problem(val text: String, val fix: Intent)

    fun problem(c: Context): Problem? {
        val nm = channel(c)
        val pkg = Uri.parse("package:" + c.packageName)
        if (!nm.areNotificationsEnabled() || nm.getNotificationChannel(CHANNEL)?.importance == NotificationManager.IMPORTANCE_NONE)
            return Problem("La alarma de planificar no puede sonar: los avisos están apagados.",
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, c.packageName))
        if (Build.VERSION.SDK_INT >= 31 && !c.getSystemService(AlarmManager::class.java).canScheduleExactAlarms())
            return Problem("La alarma de planificar puede llegar tarde: falta el permiso de alarmas.",
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, pkg))
        if (Build.VERSION.SDK_INT >= 34 && !nm.canUseFullScreenIntent())
            return Problem("La alarma de planificar no puede abrir la pantalla: falta ese permiso.",
                Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, pkg))
        return null
    }

    fun ring(c: Context, day: String, partnerLine: String?) {
        val nm = channel(c)
        val open = PendingIntent.getActivity(c, 1,
            Intent(c, AlarmActivity::class.java).putExtra(EXTRA_DAY, day).putExtra(EXTRA_PARTNER, partnerLine)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(c, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Hora de planificar mañana")
            .setContentText(partnerLine ?: "Tienes hasta las 11:59 pm")
            .setCategory(Notification.CATEGORY_ALARM)
            .setFullScreenIntent(open, true)
            .setContentIntent(open)
            .setAutoCancel(true)
            .setTimeoutAfter(3 * 60 * 1000L)            // rings up to 3 minutes
            .build()
        n.flags = n.flags or Notification.FLAG_INSISTENT   // keeps sounding until answered
        runCatching { nm.notify(NOTIFICATION, n) }
    }
}

/** The alarm fires: ask the service first; ring only if tomorrow is still not confirmed. */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val c = context.applicationContext
        val api = Api.get(c)   // the same one the screens use: one single idea of who is signed in
        if (!api.signedIn) { PlanAlarm.cancelAll(c); return }
        PlanAlarm.scheduleDaily(c)
        val session = api.session
        val result = goAsync()
        thread {
            try {
                var day: String
                var confirmed: Boolean
                var partnerLine: String? = null
                try {
                    val s = runBlocking { api.call("summary") }
                    day = s.getString("tomorrow")
                    confirmed = s.getJSONObject("tomorrow_plan").getJSONObject("confirmation").getBoolean("confirmed")
                    if (api.session != session) return@thread
                    PlanAlarm.remember(c, day, s.optString("timezone"), confirmed)
                    val streak = s.optJSONObject("streak")
                    if (streak?.optJSONObject("partner")?.optBoolean("tomorrow_confirmed") == true)
                        partnerLine = "${streak.optString("partner_name")} ya confirmó su día. Faltas tú."
                } catch (e: SignedOut) {
                    PlanAlarm.cancelAll(c)   // the session ended: nobody to ring for
                    return@thread
                } catch (e: java.util.concurrent.CancellationException) {
                    return@thread            // someone else signed in meanwhile: this answer is nobody's
                } catch (e: Exception) {
                    // The service cannot be asked. Go by the last thing it said:
                    // silent if that day was confirmed, ringing if not known.
                    val known = PlanAlarm.withoutConnection(c)
                    day = known.first; confirmed = known.second
                }
                if (api.session != session) return@thread   // never ring with the previous person's data
                if (confirmed) {
                    PlanAlarm.cancelRepeat(c)
                } else {
                    PlanAlarm.ring(c, day, partnerLine)
                    PlanAlarm.scheduleRepeat(c)   // not answered: again in 30 minutes
                }
            } finally {
                result.finish()
            }
        }
    }
}

/** The phone restarted: alarms are lost, set them again. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val c = context.applicationContext
        if (intent.action == Intent.ACTION_BOOT_COMPLETED && Api.get(c).signedIn) PlanAlarm.restore(c)
    }
}

/** Full screen, yellow: the hour, what it is for, and two buttons. */
class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
        val day = intent.getStringExtra(PlanAlarm.EXTRA_DAY)
        val partner = intent.getStringExtra(PlanAlarm.EXTRA_PARTNER)
        val now = LocalDateTime.now()
        fun silence() = getSystemService(NotificationManager::class.java).cancel(PlanAlarm.NOTIFICATION)
        setContent {
            Column(Modifier.fillMaxSize().background(C.streakBg).systemBarsPadding().padding(24.dp), verticalArrangement = Arrangement.Center) {
                Text(clock("%02d:%02d".format(now.hour, now.minute)), fontFamily = Jakarta, fontSize = 68.sp, fontWeight = FontWeight.ExtraBold, color = C.streakInk)
                Gap(8.dp)
                Text("Hora de planificar mañana", style = T.first, color = C.streakInk)
                Gap(8.dp)
                Text(partner ?: "Tienes hasta las 11:59 pm", style = T.row, color = C.streakInk)
                if (partner != null) Text("Tienes hasta las 11:59 pm", style = T.second, color = C.streakInk)
                Gap(32.dp)
                MainButton("Planificar ahora") {
                    silence()
                    PlanAlarm.cancelRepeat(this@AlarmActivity)
                    startActivity(Intent(this@AlarmActivity, MainActivity::class.java).putExtra(PlanAlarm.EXTRA_DAY, day)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    finish()
                }
                if (AlarmTimes.canSnooze(now)) {
                    Gap(12.dp)
                    Quiet("Recordarme en 30 minutos", C.streakInk, Modifier.fillMaxWidth()) {
                        silence()   // the next ring is already set
                        finish()
                    }
                }
            }
        }
    }
}
