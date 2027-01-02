package app.isiteki

import android.app.AlarmManager
import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.util.Locale

/**
 * What the phone must allow so an alarm really rings, asked in one place.
 * Android only shows its own question for the notices: the rest is a switch
 * in the settings, and the most an app can do is open the right screen.
 */
object Setup {
    /** A screen of the settings, and what to touch there. */
    class Way(val intent: Intent, val steps: List<String>) { constructor(intent: Intent, step: String) : this(intent, listOf(step)) }
    /** `ways` are tried in order: not every phone has the first. */
    class Need(val id: String, val title: String, val ways: List<Way>, val ok: Boolean)

    private fun prefs(c: Context) = c.getSharedPreferences("setup", Context.MODE_PRIVATE)

    // Switches of Xiaomi, Redmi and POCO, which Android does not know: the numbers are theirs.
    private const val XIAOMI_AUTOSTART = 10008
    private const val XIAOMI_ON_LOCK = 10020
    private const val XIAOMI_FROM_BACKGROUND = 10021
    /** The name of an option as this phone writes it: with the phone in English, the Spanish name is nowhere to be found. */
    private fun named(es: String, en: String) = if (Locale.getDefault().language == "en") "«$en»" else "«$es»"
    private const val BACK = "Vuelve aquí con la flecha de atrás."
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
            add(Need("notices", "Avisos",
                listOf(Way(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, c.packageName), "Prende las notificaciones de Isiteki.")), nm.areNotificationsEnabled()))
            if (Build.VERSION.SDK_INT in 31..32) add(Need("exact", "Alarmas a su hora",
                listOf(Way(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, pkg), "Prende ${named("Permitir alarmas", "Allow setting alarms and reminders")}.")), c.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()))
            if (Build.VERSION.SDK_INT >= 34) add(Need("full", "Alarma en toda la pantalla",
                listOf(Way(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, pkg), "Prende el permiso de Isiteki.")), nm.canUseFullScreenIntent()))
            // The saver of some brands closes the app, and its alarms with it. The phone itself asks, in one touch.
            add(Need("battery", "Sin ahorro de batería",
                listOf(Way(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, pkg), "Toca ${named("Permitir", "Allow")}."),
                    Way(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS), "Busca Isiteki y quítale el ahorro de batería.")),
                c.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(c.packageName)))
            if (xiaomi) {
                // The list first: the Redmi of Jesús has it (HyperOS 2), and there is nothing else in it to get lost with.
                add(Need("autostart", "Inicio automático",
                    listOf(Way(Intent("miui.intent.action.OP_AUTO_START").setPackage("com.miui.securitycenter"), listOf("Busca Isiteki en la lista y prende su interruptor.", BACK)),
                        Way(details, listOf("Baja hasta ${named("Inicio automático", "Autostart")} y préndelo.", BACK))), read("autostart", XIAOMI_AUTOSTART)))
                // Two switches of one screen: only the one that is missing is said. What the last alarm did counts more than what the phone says.
                val always = named("Permitir siempre", "Always allow")
                val other = named("Otros permisos", "Other permissions")
                val lines = listOf(XIAOMI_ON_LOCK to "Toca ${named("Mostrar en la pantalla de bloqueo", "Show on Lock screen")} y elige $always.", XIAOMI_FROM_BACKGROUND to "Toca ${named("Abrir nuevas ventanas mientras se ejecuta en segundo plano", "Open new windows while running in the background")} y elige $always.")
                    .let { all -> all.filter { (op, _) -> allowed(c, op) != true }.ifEmpty { all } }.map { it.second }
                add(Need("lock", "Abrirse con el teléfono bloqueado",
                    listOf(Way(Intent("miui.intent.action.APP_PERM_EDITOR").setPackage("com.miui.securitycenter").putExtra("extra_pkgname", c.packageName), listOf("Si ves $other, entra ahí.") + lines + BACK),
                        Way(details, listOf("Entra a $other. Si no lo ves, está dentro de ${named("Permisos", "Permissions")}.") + lines + BACK)),
                    read("lock", XIAOMI_ON_LOCK, XIAOMI_FROM_BACKGROUND) && !Lit.failed(c)))
            }
        }
    }

    fun open(c: Context, need: Need) {
        prefs(c).edit().putBoolean("opened_" + need.id, true).apply()
        // Said again over the settings, where it is needed: there nobody remembers what the sheet said.
        // The ones of the screen that did open: the first may not exist on this phone.
        need.ways.firstOrNull { way -> runCatching { c.startActivity(way.intent) }.isSuccess }?.steps?.filter { BACK in need.ways[0].steps && it != BACK }
            ?.forEach { Toast.makeText(c, it, Toast.LENGTH_LONG).show() }
        if (need.id == "full" || need.id == "lock") Lit.forget(c)
    }

    /** The app was just called for something else: the next time in front, it does not ask. */
    var quiet = false

    /** By itself only while something is missing that was not left for later. */
    fun asks(needs: List<Need>, later: Set<String>) = needs.any { !it.ok && it.id !in later }
    fun later(c: Context): Set<String> = prefs(c).getStringSet("later", emptySet()).orEmpty()
    fun leave(c: Context, needs: List<Need>) = prefs(c).edit().putStringSet("later", later(c) + needs.filter { !it.ok }.map { it.id }).apply()
}

/** One button that always goes to the next one missing, with its steps said before leaving. Back from the settings, the list is already up to date. */
@Composable
fun SetupSheet(needs: List<Setup.Need>, onOpen: (Setup.Need) -> Unit, onClose: () -> Unit) {
    val next = needs.firstOrNull { !it.ok }
    val context = LocalContext.current
    var testing by remember { mutableStateOf(false) }
    fun go(need: Setup.Need) { testing = false; onOpen(need) }   // back from the settings, nothing is about to ring
    // What really happened, not what the switches say. `needs` is new each time the app comes back to the front, and this with it.
    var worked by remember(needs) { mutableStateOf(Lit.worked(context)) }
    Sheet(if (next == null) "Todo listo" else "Para que tus alarmas suenen",
        if (next == null) "Tus alarmas ya tienen los permisos que necesitan." else "El teléfono pide que lo prendas tú. Te llevo a cada uno.", onClose, footer = {
            if (next != null) {
                MainButton("Activar: ${next.title}", icon = I.next) { go(next) }
                Quiet("Ahora no", C.soft, Modifier.fillMaxWidth(), onClick = onClose)
            } else {
                MainButton("Listo", icon = I.check, onClick = onClose)
                Quiet("Probar la alarma", C.soft, Modifier.fillMaxWidth()) { Morning.test(context); testing = true; worked = null }
            }
        }) {
        needs.forEachIndexed { i, n ->
            if (i > 0) Divider()
            Row(Modifier.fillMaxWidth().clickable { go(n) }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(n.title, style = T.row)
                    // Only of the one that comes next: all of them together is a manual.
                    if (n === next) n.ways[0].steps.let { steps -> steps.forEachIndexed { k, step -> Text(if (steps.size == 1) step else "${k + 1}. $step", Modifier.padding(top = 4.dp), style = T.second) } }
                }
                GapW(12.dp)
                StateMark(n.ok)
            }
        }
        Gap(4.dp)
        if (worked == null && testing && next == null) Text("Bloquea el teléfono ahora. Suena en 10 segundos.", Modifier.padding(bottom = 8.dp), style = T.row)
        else if (worked == true) Text("La última alarma prendió la pantalla.", Modifier.padding(bottom = 8.dp), style = T.second)
        else if (worked == false) Text("La última alarma sonó, pero el teléfono no la dejó abrir la pantalla.", Modifier.padding(bottom = 8.dp), style = T.second, color = C.dangerInk)
        Text("Tu teléfono (${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }}) pide ${needs.size}. En otra marca pueden ser más o menos.", style = T.small)
    }
}
