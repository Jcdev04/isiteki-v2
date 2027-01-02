package app.isiteki

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay

/**
 * The focus to be seen from afar, on a phone or a tablet left standing. It
 * shows over the lock, with the name of the task: the person turned it on for
 * this device knowing that. A screen of its own on purpose: from here nobody
 * reaches the rest of the app without unlocking.
 */
class DeskActivity : OverLockActivity() {
    private var touched by mutableLongStateOf(0L)
    private var problem by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overLock(turnOn = false)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).run {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.statusBars())   // not the lower one: Android would cover the time with its own notice
        }
        touched = SystemClock.elapsedRealtime()
        Focusing.load(this)
        if (savedInstanceState == null) Focusing.hush(this)   // opened by hand
        setContent {
            WatchLock()
            val f = Focusing.now
            LaunchedEffect(f == null) { if (f == null) finish() }
            // On while the time runs; paused, the device may sleep as always.
            LaunchedEffect(f?.paused) { window.decorView.keepScreenOn = f != null && !f.paused }
            // Nobody touches it for a while: less light, and it is still read.
            LaunchedEffect(touched) { light(-1f); delay(DIM_AFTER); light(DIM) }
            Box(Modifier.fillMaxSize().background(C.ink)) { if (f != null) Desk(f) }
        }
    }

    /** Turned off on this device: an old notice does not bring it back. */
    override fun onResume() { super.onResume(); if (!Focusing.desk(this)) { finish(); return }; touched = SystemClock.elapsedRealtime(); Focusing.tick(this) }
    /** From its notice, with this already open. */
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); Focusing.hush(this) }

    /** Any touch: light again, and what was sounding is quiet. Not onUserInteraction: another screen on top counts there too. */
    override fun dispatchTouchEvent(e: android.view.MotionEvent): Boolean { there(); return super.dispatchTouchEvent(e) }
    override fun onKeyDown(code: Int, e: android.view.KeyEvent?): Boolean { there(); return super.onKeyDown(code, e) }
    private fun there() { touched = SystemClock.elapsedRealtime(); Focusing.hush(this) }

    private fun light(value: Float) { window.attributes = window.attributes.apply { screenBrightness = value } }

    /** Marking a task is only for who can unlock. */
    private fun whenOpen(then: () -> Unit) {
        if (!TaskAlarm.locked(this)) then()
        else getSystemService(android.app.KeyguardManager::class.java).requestDismissKeyguard(this,
            object : android.app.KeyguardManager.KeyguardDismissCallback() { override fun onDismissSucceeded() = then() })
    }

    private fun done(f: Focus) = whenOpen {
        val now = Focusing.now
        if (now?.id != f.id) return@whenOpen   // it ended elsewhere while unlocking
        if (Store.get(this).complete(f.taskId!!, f.title)) { Focusing.finish(this); finish() }
        else problem = "No se pudo guardar en este aparato. Prueba otra vez."
    }

    /** Off for this device. Unlocked, the usual focus screen takes its place. */
    private fun leave() {
        Focusing.setDesk(this, false)
        if (!TaskAlarm.locked(this)) startActivity(Intent(this, MainActivity::class.java).putExtra(Focusing.EXTRA_OPEN, true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP))
        finish()
    }

    @Composable
    private fun Desk(f: Focus) = BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp), contentAlignment = Alignment.Center) {
        val left = leftOf(f)
        val ready = f.phase == Phase.Ready
        val wide = maxWidth > maxHeight
        val face = if (ready) "0:00" else FocusRules.face(left)
        // As big as it fits: about 0.6 of its height for each figure.
        val half = if (wide) maxWidth * 0.56f else maxWidth
        val size = min(half / (face.length * 0.6f), maxHeight * (if (wide) 0.55f else 0.28f))
        if (wide) Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(0.56f), horizontalAlignment = Alignment.CenterHorizontally) { Clock(f, face, size) }
            Column(Modifier.weight(0.44f).padding(start = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) { Name(f); Gap(28.dp); Buttons(f) }
        } else Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { Name(f); Gap(28.dp); Clock(f, face, size) }
            Buttons(f)
        }
        Quiet("Salir del modo mesa", dim, Modifier.align(Alignment.TopEnd)) { leave() }
    }

    @Composable
    private fun Name(f: Focus) {
        Text(FocusRules.word(f), style = T.row.copy(fontSize = 20.sp, lineHeight = 26.sp), color = dim, textAlign = TextAlign.Center)
        Gap(8.dp)
        Text(f.title, style = T.first.copy(fontSize = 34.sp, lineHeight = 40.sp), color = Color.White, textAlign = TextAlign.Center, maxLines = 3, overflow = TextOverflow.Ellipsis)
        problem?.let { Gap(8.dp); Text(it, style = T.second, color = C.streakBg, textAlign = TextAlign.Center) }
    }

    @Composable
    private fun Clock(f: Focus, face: String, size: Dp) {
        val sp = with(LocalDensity.current) { size.toSp() }
        Text(face, style = T.big.copy(fontSize = sp, lineHeight = sp * 1.1f, fontFeatureSettings = "tnum"), maxLines = 1, softWrap = false,
            color = if (f.phase == Phase.Rest) restInk else Color.White.copy(alpha = if (f.paused) 0.5f else 1f))
        if (!f.timer) { Gap(8.dp); Parts(f) }
        workedText(Store.get(this), f)?.let { Gap(16.dp); Text(it, style = T.row.copy(fontSize = 20.sp, lineHeight = 26.sp), color = dim) }
    }

    @Composable
    private fun Buttons(f: Focus) = Column(Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
        FocusButton(f)
        Gap(8.dp)
        Row(Modifier.fillMaxWidth()) {
            if (f.taskId != null) Quiet("Hecha", Color.White, Modifier.weight(1f)) { done(f) }
            // With time left it is left from the app, which asks first.
            if (f.phase != Phase.Work) Quiet("Terminar", dim, Modifier.weight(1f)) { Focusing.finish(this@DeskActivity) }
        }
    }

    companion object {
        private const val DIM = 0.15f
        private const val DIM_AFTER = 60_000L
        fun intent(c: Context): Intent = Intent(c, DeskActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
