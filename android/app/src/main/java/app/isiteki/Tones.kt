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
        if (!prefs(c).getBoolean("old_gone", false)) {   // the ones of older versions
            (listOf("task", "plan", "plan_noche", "focus_back", "focus_rest") + Ringtone.entries.map { "task_" + it.name }).forEach(nm::deleteNotificationChannel)
            prefs(c).edit().putBoolean("old_gone", true).apply()
        }
        Ringtone.entries.filter { it != tone }.forEach { nm.deleteNotificationChannel("tarea_" + it.name) }
        return channel(c, "tarea_" + tone.name, "Avisos de tareas", tone.res)
    }

    fun planChannel(c: Context): String = channel(c, "planificar", "Aviso para planificar", R.raw.tono_noche)

    private val asAlarm: AudioAttributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    /** This one with the volume of the clock: at night the phone is left in silence, and it must be heard all the same. */
    fun morningChannel(c: Context): String = channel(c, "empezar", "Alarma para empezar el día", R.raw.tono_faro, asAlarm)

    fun channel(c: Context, id: String, name: String, sound: Int, how: AudioAttributes = asCall): String {
        c.getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(id, name, NotificationManager.IMPORTANCE_HIGH).apply {
            // By its name. The number changes from one version to the next, and the channel keeps the first one for ever.
            setSound(Uri.parse("android.resource://${c.packageName}/raw/${c.resources.getResourceEntryName(sound)}"), how)
            enableVibration(true); vibrationPattern = buzz
        })
        return id
    }

    /** One that is only seen: no sound. */
    fun quietChannel(c: Context, id: String, name: String): String {
        c.getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(id, name, NotificationManager.IMPORTANCE_LOW))
        return id
    }

    /** Without sound too, but seen over the lock: the phone hides there the ones of low importance. */
    fun seenChannel(c: Context, id: String, name: String): String {
        c.getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(id, name, NotificationManager.IMPORTANCE_DEFAULT).apply {
            setSound(null, null); enableVibration(false); lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        })
        return id
    }

    private var playing: MediaPlayer? = null
    fun play(c: Context, tone: Ringtone) {
        stop()
        playing = MediaPlayer.create(c, tone.res, asCall, c.getSystemService(android.media.AudioManager::class.java).generateAudioSessionId())?.apply { start() }
    }
    fun stop() { playing?.release(); playing = null }
}
