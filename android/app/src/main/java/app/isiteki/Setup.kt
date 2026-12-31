package app.isiteki

import android.app.AlarmManager
import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * What the phone must allow so an alarm really rings, asked in one place.
 * Android only shows its own question for the notices: the rest is a switch
 * in the settings, and the most an app can do is open the right screen.
 */
object Setup {
    /** `how` says what to touch there. `ways` are tried in order: not every phone has the first. */
    class Need(val id: String, val title: String, val how: String, val ways: List<Intent>, val ok: Boolean)

    private fun prefs(c: Context) = c.getSharedPreferences("setup", Context.MODE_PRIVATE)

    // Switches of Xiaomi, Redmi and POCO, which Android does not know: the numbers are theirs.
    private const val XIAOMI_AUTOSTART = 10008
    private const val XIAOMI_ON_LOCK = 10020
    private const val XIAOMI_FROM_BACKGROUND = 10021
    private val xiaomi get() = Build.MANUFACTURER.equals("Xiaomi", ignoreCase = true)

    /** Null if this phone does not say. */
    private fun allowed(c: Context, op: Int): Boolean? = runCatching {
        val check = AppOpsManager::class.java.getMethod("checkOpNoThrow", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, String::class.java)
        check.invoke(c.getSystemService(AppOpsManager::class.java), op, Process.myUid(), c.packageName) as Int == AppOpsManager.MODE_ALLOWED
    }.getOrNull()

    fun needs(c: Context): List<Need> {
        val pkg = Uri.parse("package:" + c.packageName)
        val nm = c.getSystemService(NotificationManager::class.java)
        val details = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkg)
        // One that cannot be read counts as done once its screen was opened: it must not ask forever.
        fun read(id: String, vararg ops: Int) = ops.map { allowed(c, it) }.let { r -> if (null in r) prefs(c).getBoolean("opened_$id", false) else r.all { it == true } }
        return buildList {
            add(Need("notices", "Avisos", "Prende las notificaciones de Isiteki.",
                listOf(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, c.packageName)), nm.areNotificationsEnabled()))
            if (Build.VERSION.SDK_INT in 31..32) add(Need("exact", "Alarmas a su hora", "Prende «Permitir alarmas».",
                listOf(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, pkg)), c.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()))
            if (Build.VERSION.SDK_INT >= 34) add(Need("full", "Alarma en toda la pantalla", "Prende el permiso de Isiteki.",
                listOf(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, pkg)), nm.canUseFullScreenIntent()))
            if (xiaomi) {
                add(Need("autostart", "Inicio automático", "Prende «Inicio automático». Sin eso, al reiniciar el teléfono no hay alarmas.",
                    listOf(Intent().setClassName("com.miui.securitycenter", "com.miui.appmanager.ApplicationsDetailsActivity").putExtra("package_name", c.packageName),
                        Intent("miui.intent.action.OP_AUTO_START"), details), read("autostart", XIAOMI_AUTOSTART)))
                add(Need("lock", "Sonar con el teléfono bloqueado", "Permite «Mostrar en pantalla de bloqueo» y «Abrir ventanas en segundo plano».",
                    listOf(Intent("miui.intent.action.APP_PERM_EDITOR").setPackage("com.miui.securitycenter").putExtra("extra_pkgname", c.packageName), details),
                    read("lock", XIAOMI_ON_LOCK, XIAOMI_FROM_BACKGROUND)))
            }
        }
    }

    fun open(c: Context, need: Need) {
        prefs(c).edit().putBoolean("opened_" + need.id, true).apply()
        need.ways.any { way -> runCatching { c.startActivity(way) }.isSuccess }
    }

    /** The app was just called for something else: the next time in front, it does not ask. */
    var quiet = false

    /** By itself only while something is missing that was not left for later. */
    fun asks(needs: List<Need>, later: Set<String>) = needs.any { !it.ok && it.id !in later }
    fun later(c: Context): Set<String> = prefs(c).getStringSet("later", emptySet()).orEmpty()
    fun leave(c: Context, needs: List<Need>) = prefs(c).edit().putStringSet("later", later(c) + needs.filter { !it.ok }.map { it.id }).apply()
}

/** One button that always goes to the next one missing. Back from the settings, the list is already up to date. */
@Composable
fun SetupSheet(needs: List<Setup.Need>, onOpen: (Setup.Need) -> Unit, onClose: () -> Unit) {
    val next = needs.firstOrNull { !it.ok }
    Sheet(if (next == null) "Todo listo" else "Para que tus alarmas suenen",
        if (next == null) "Tus alarmas ya tienen los permisos que necesitan." else "El teléfono pide que lo prendas tú. Te llevo a cada uno.", onClose, footer = {
            if (next != null) {
                MainButton("Activar: ${next.title}", icon = I.next) { onOpen(next) }
                Quiet("Ahora no", C.soft, Modifier.fillMaxWidth(), onClick = onClose)
            } else MainButton("Listo", icon = I.check, onClick = onClose)
        }) {
        needs.forEachIndexed { i, n ->
            if (i > 0) Divider()
            Row(Modifier.fillMaxWidth().clickable { onOpen(n) }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(n.title, style = T.row)
                    if (!n.ok) Text(n.how, style = T.second)
                }
                GapW(12.dp)
                StateMark(n.ok)
            }
        }
    }
}
