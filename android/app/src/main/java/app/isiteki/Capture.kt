package app.isiteki

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.service.quicksettings.TileService
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Only the field, over whatever was open: from both volume buttons held, the
 * shortcut of the icon, the quick settings, or "Compartir". Above the lock it lets write,
 * and shows nothing of what was already there.
 */
class CaptureActivity : ComponentActivity() {
    /** Half written and closed by accident, or called again: it is still there. */
    private companion object { var draft = "" }
    private var text by mutableStateOf("")
    private var locked = false
    private var shared = false

    private fun take(intent: Intent) {
        // Only if it was opened over the lock: what was half written before locking stays under it.
        locked = TaskAlarm.locked(this)
        if (Build.VERSION.SDK_INT >= 27) setShowWhenLocked(locked)
        val came = if (intent.action == Intent.ACTION_SEND) listOfNotNull(intent.getStringExtra(Intent.EXTRA_SUBJECT), intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString())
            .distinct().joinToString(" ").replace(Regex("\\s+"), " ").trim().take(200) else ""   // one task, not one for each line of a page
        shared = came.isNotEmpty()
        write(listOf(if (locked) "" else draft, came).filter { it.isNotBlank() }.joinToString("\n"))
    }
    private fun write(new: String) { text = new; if (!locked) draft = new }

    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); take(intent) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = Store.get(this)
        if (!store.signedIn) { startActivity(Intent(this, MainActivity::class.java)); finish(); return }
        take(if (savedInstanceState == null) intent else Intent())
        setContent {
            var count by rememberSaveable { mutableStateOf(0) }
            BackHandler { finish() }
            Box(Modifier.fillMaxSize().background(Color(0x99111827)).clickable(remember { MutableInteractionSource() }, null) { if (text.isBlank()) finish() }, contentAlignment = Alignment.BottomCenter) {
                Column(Modifier.widthIn(max = 600.dp).systemBarsPadding().imePadding().padding(bottom = 4.dp)) {
                    // Its own words, not the usual notice: that one may name other tasks, and the phone may be locked.
                    if (count > 0) Text(if (count == 1) "Anotada." else "$count anotadas.", Modifier.padding(start = 16.dp).clip(RoundedCornerShape(14.dp)).background(C.doneBg).padding(horizontal = 14.dp, vertical = 8.dp), style = T.second, color = C.doneInk)
                    QuickAdd(store, "¿Qué tienes en la cabeza?", null, text, ::write, atOnce = true) { new ->
                        store.capture(new).also { ok -> if (ok) { count += new.size; if (shared) { android.widget.Toast.makeText(this@CaptureActivity, "Anotado en Isiteki", android.widget.Toast.LENGTH_SHORT).show(); finish() } } }
                    }
                }
            }
        }
    }
}

/** "Anotar" among the quick settings: one pull and one touch from anywhere, also locked. */
class CaptureTile : TileService() {
    override fun onStartListening() { qsTile?.apply { state = android.service.quicksettings.Tile.STATE_INACTIVE; updateTile() } }
    override fun onClick() {
        val open = Intent(this, CaptureActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION)   // a video stays where it is, not in a small window
        if (Build.VERSION.SDK_INT >= 34) startActivityAndCollapse(PendingIntent.getActivity(this, 9, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
        else @Suppress("DEPRECATION", "StartActivityAndCollapseDeprecated") startActivityAndCollapse(open)
    }
}
