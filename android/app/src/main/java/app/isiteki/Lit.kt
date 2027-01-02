package app.isiteki

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.PowerManager
import android.os.SystemClock

/**
 * Whether an alarm could open its screen. Some phones let it sound and
 * nothing else, without saying so: then the screen is lit from here, so the
 * notice and its buttons are seen, and the app remembers it to say what to fix.
 */
object Lit {
    /** What the phone takes to open the screen of an alarm by itself. Later than this, somebody touched the notice. */
    private const val WAIT = 2_500L
    private fun prefs(c: Context) = c.getSharedPreferences("lit", Context.MODE_PRIVATE)
    @Volatile private var opened = 0L

    /** From the screens of the alarms, as soon as they open. */
    fun opened() { opened = SystemClock.elapsedRealtime() }

    /** Around the ring of an alarm, never on the main thread: it waits to see what the phone does. */
    fun watch(c: Context, ring: () -> Unit) {
        val power = c.getSystemService(PowerManager::class.java)
        val dark = !power.isInteractive
        val began = SystemClock.elapsedRealtime()
        ring()
        if (!dark) return   // in use: the phone shows a notice above, and that is right
        while (opened < began && SystemClock.elapsedRealtime() < began + WAIT) Thread.sleep(100)
        // Still sounding: if it was answered meanwhile, or it never rang, there is nothing to say.
        val sounds = c.getSystemService(NotificationManager::class.java).activeNotifications.any { it.notification.flags and Notification.FLAG_INSISTENT != 0 }
        val failed = opened < began && sounds
        prefs(c).edit().putBoolean("failed", failed).apply()
        @Suppress("DEPRECATION")   // the other way to light it is the very screen that did not open
        if (failed) runCatching { power.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP, "isiteki:alarm").acquire(15_000) }
    }

    /** The last alarm with the screen off sounded, and its screen did not open. */
    fun failed(c: Context) = worked(c) == false
    /** Whether the last one with the screen off opened. Null: there was none, or the settings were touched since. */
    fun worked(c: Context): Boolean? = prefs(c).run { if (contains("failed")) !getBoolean("failed", false) else null }
    /** What it said is old: the person went to the settings to fix it. The next alarm says it again, if it has to. */
    fun forget(c: Context) = prefs(c).edit().clear().apply()
}
