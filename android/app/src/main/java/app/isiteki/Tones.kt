package app.isiteki

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri

/** The sounds of Isiteki, made for it (tools/make-tones.py). They use the volume of a call, not the one of the clock. */
enum class Ringtone(val label: String, val res: Int) {
    Impulso("Impulso", R.raw.tono_impulso), Faro("Faro", R.raw.tono_faro), Firme("Firme", R.raw.tono_firme);
}

object Tones {
    private val asCall: AudioAttributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    private val buzz = longArrayOf(0, 350, 180, 350, 180, 600, 700)
    private fun prefs(c: Context) = c.getSharedPreferences("tones", Context.MODE_PRIVATE)

    fun chosen(c: Context): Ringtone = Ringtone.entries.firstOrNull { it.name == prefs(c).getString("task", null) } ?: Ringtone.Impulso
    fun choose(c: Context, tone: Ringtone) { prefs(c).edit().putString("task", tone.name).apply(); taskChannel(c) }

    /** Android never lets the sound of a channel change: each tone has its own, and only the chosen one is left. */
    fun taskChannel(c: Context): String {
        val nm = c.getSystemService(NotificationManager::class.java)
        val tone = chosen(c)
        nm.deleteNotificationChannel("task")   // the one that sounded like the phone's alarm clock
        Ringtone.entries.filter { it != tone }.forEach { nm.deleteNotificationChannel("task_" + it.name) }
        return channel(c, "task_" + tone.name, "Avisos de tareas", tone.res)
    }

    fun planChannel(c: Context): String {
        c.getSystemService(NotificationManager::class.java).deleteNotificationChannel("plan")
        return channel(c, "plan_noche", "Aviso para planificar", R.raw.tono_noche)
    }

    fun channel(c: Context, id: String, name: String, sound: Int): String {
        c.getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(id, name, NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(Uri.parse("android.resource://${c.packageName}/$sound"), asCall)
            enableVibration(true); vibrationPattern = buzz
        })
        return id
    }

    /** One that is only seen: no sound. */
    fun quietChannel(c: Context, id: String, name: String): String {
        c.getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(id, name, NotificationManager.IMPORTANCE_LOW))
        return id
    }

    private var playing: MediaPlayer? = null
    fun play(c: Context, tone: Ringtone) {
        stop()
        playing = MediaPlayer.create(c, tone.res, asCall, c.getSystemService(android.media.AudioManager::class.java).generateAudioSessionId())?.apply { start() }
    }
    fun stop() { playing?.release(); playing = null }
}
