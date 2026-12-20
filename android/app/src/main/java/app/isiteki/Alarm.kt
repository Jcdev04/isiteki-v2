package app.isiteki

import android.app.Activity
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
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.runBlocking
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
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

    /** It was not answered: again in 30 minutes, unless that passes the last call or the day. */
    fun repeat(now: LocalDateTime): LocalDateTime? {
        val again = now.plusMinutes(30)
        return if (again.toLocalDate() == now.toLocalDate() && !again.toLocalTime().isAfter(lastCall)) again else null
    }

    /** Whether "Recordarme en 30 minutos" is still offered. */
    fun canSnooze(now: LocalDateTime) = repeat(now) != null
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
        scheduleDaily(c)
    }

    private fun pending(c: Context, code: Int) = PendingIntent.getBroadcast(
        c, code, Intent(c, AlarmReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun setAt(c: Context, code: Int, at: LocalDateTime) {
        val millis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val am = c.getSystemService(AlarmManager::class.java)
        // An alarm clock: exact, and it rings in battery saving too.
        runCatching { am.setAlarmClock(AlarmManager.AlarmClockInfo(millis, pending(c, code)), pending(c, code)) }
            .onFailure { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pending(c, code)) }   // exact alarms refused: close enough
    }

    fun scheduleDaily(c: Context) = setAt(c, DAILY, AlarmTimes.next(LocalDateTime.now(), hour(c), minute(c)))
    fun scheduleRepeat(c: Context) {
        val again = AlarmTimes.repeat(LocalDateTime.now())
        if (again != null) setAt(c, REPEAT, again) else cancelRepeat(c)
    }
    fun cancelRepeat(c: Context) = c.getSystemService(AlarmManager::class.java).cancel(pending(c, REPEAT))

    fun cancelAll(c: Context) {
        val am = c.getSystemService(AlarmManager::class.java)
        am.cancel(pending(c, DAILY)); am.cancel(pending(c, REPEAT))
        c.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION)
    }

    fun ring(c: Context, day: String, partnerLine: String?) {
        val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Alarma de planificar", NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build())
            enableVibration(true)
        })
        val open = PendingIntent.getActivity(c, 0,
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
        PlanAlarm.scheduleDaily(c)
        val api = Api(c)
        if (!api.signedIn) return
        val result = goAsync()
        thread {
            try {
                var day = LocalDate.now().plusDays(1).toString()
                var confirmed = false
                var partnerLine: String? = null
                try {
                    val s = runBlocking { api.call("summary") }
                    day = s.getString("tomorrow")
                    confirmed = s.getJSONObject("tomorrow_plan").getJSONObject("confirmation").getBoolean("confirmed")
                    val streak = s.optJSONObject("streak")
                    if (streak?.optJSONObject("partner")?.optBoolean("tomorrow_confirmed") == true)
                        partnerLine = "${streak.optString("partner_name")} ya confirmó su día. Faltas tú."
                } catch (e: Exception) {
                    // No connection: it rings anyway. Better one alarm too many than a lost streak.
                }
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

/** The phone restarted: alarms are lost, set it again. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Api(context.applicationContext).signedIn) PlanAlarm.scheduleDaily(context.applicationContext)
    }
}

/** Full screen, yellow: the hour, what it is for, and two buttons. */
class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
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
                    Chip("Recordarme en 30 minutos", modifier = Modifier.fillMaxSize(1f).padding(0.dp)) {
                        silence()   // the next ring is already set
                        finish()
                    }
                }
            }
        }
    }
}

@Suppress("unused") private val keep: Class<out Activity> = AlarmActivity::class.java
