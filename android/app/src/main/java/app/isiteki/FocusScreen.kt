package app.isiteki

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

internal val dim = Color(0xFFB6BDCB)
internal val restInk = Color(0xFF86EFAC)

/** What is left, in whole seconds: looked at four times a second, drawn once. When the part ends, whoever sees it first moves it on. */
@Composable
internal fun leftOf(f: Focus): Long {
    val context = LocalContext.current
    fun whole(now: Long) = (FocusRules.left(f, now) + 999) / 1000 * 1000   // as FocusRules.face rounds it
    val left by produceState(whole(System.currentTimeMillis()), f) {
        while (true) {
            val now = System.currentTimeMillis()
            value = whole(now)
            if (FocusRules.at(f, now) != f) Focusing.tick(context)
            delay(250)
        }
    }
    return left
}

/** Four parts, and then the long rest. */
@Composable
internal fun Parts(f: Focus) {
    val full = if (f.phase == Phase.Work) (f.round - 1) % 4 else if (f.justBegun) 0 else (f.round - 1) % 4 + 1
    Row(Modifier.named("$full de 4 bloques"), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(4) { i -> Box(Modifier.size(width = 34.dp, height = 8.dp).clip(CircleShape).background(if (i < full) Color.White else Color(0xFF374151))) }
    }
}

/** What was worked, with the sessions before this one. */
internal fun workedText(store: Store, f: Focus): String? {
    val worked = FocusRules.worked(f, System.currentTimeMillis()) / 60
    val before = store.workedOn(f.taskId)
    return if (worked < 1 && before < 1) null else if (before < 1) "Llevas ${durationText(worked)}" else "Llevas ${durationText(before + worked)} en total"
}

/** The main one of each moment. */
@Composable
internal fun FocusButton(f: Focus) {
    val context = LocalContext.current
    when {
        f.phase == Phase.Ready -> EdgeButton(FocusRules.nextWord(f), icon = I.play, edge = false) { Focusing.next(context) }
        f.phase == Phase.Rest -> EdgeButton("Volver ya", icon = I.play, edge = false) { Focusing.next(context) }
        f.paused -> EdgeButton("Seguir", icon = I.play, edge = false) { Focusing.resume(context) }
        else -> EdgeButton("Pausar", icon = I.pause, edge = false) { Focusing.pause(context) }
    }
}

/** Dark and alone: the task, the time, and one main button. */
@Composable
fun FocusScreen(store: Store, onBack: () -> Unit) {
    val context = LocalContext.current
    val view = LocalView.current
    val f = Focusing.now
    if (f == null) { LaunchedEffect(Unit) { onBack() }; Box(Modifier.fillMaxSize().background(C.ink)); return }
    var stop by rememberSaveable { mutableStateOf(false) }
    var desk by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Focusing.stopping) { if (Focusing.stopping) { stop = true; Focusing.stopping = false } }
    // The phone does not turn off its screen while the time runs in front of the person.
    DisposableEffect(f.paused) { view.keepScreenOn = !f.paused; onDispose { view.keepScreenOn = false } }
    val activity = context as? android.app.Activity
    DisposableEffect(Unit) {
        val bars = activity?.window?.let { androidx.core.view.WindowCompat.getInsetsController(it, view) }
        @Suppress("DEPRECATION") fun bar(color: Long) { activity?.window?.statusBarColor = color.toInt() }
        bar(0xFF111827)
        bars?.isAppearanceLightStatusBars = false; bars?.isAppearanceLightNavigationBars = false
        onDispose { bar(0xFFECEFF5); bars?.isAppearanceLightStatusBars = true; bars?.isAppearanceLightNavigationBars = true }
    }
    BackHandler { onBack() }
    val left = leftOf(f)
    val ready = f.phase == Phase.Ready
    val rest = f.phase == Phase.Rest
    val small = f.justBegun
    fun done() { f.taskId?.let { store.complete(it, f.title) }; Focusing.finish(context); onBack() }

    Box(Modifier.fillMaxSize().background(C.ink), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 600.dp).fillMaxSize().systemBarsPadding().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Box(Modifier.size(48.dp).named("Volver a la app; el tiempo sigue").clickable(onClick = onBack), contentAlignment = Alignment.Center) { Icon(I.down, Color.White) }
                Quiet("Modo mesa", dim) { desk = true }
            }
            Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(FocusRules.word(f), style = T.row, color = dim)
                Gap(8.dp)
                Text(f.title, style = T.first, color = Color.White, textAlign = TextAlign.Center, maxLines = 4, overflow = TextOverflow.Ellipsis)
                Gap(20.dp)
                if (ready) Text(if (f.timer) "¿Quedó hecha?" else if (small) "¿Sigues?" else "¿Otro bloque?", style = T.big.copy(fontSize = 44.sp, lineHeight = 50.sp), color = Color.White, textAlign = TextAlign.Center)
                else Text(FocusRules.face(left), maxLines = 1, softWrap = false, style = T.big.copy(fontSize = if (left >= 100 * FocusRules.MIN) 72.sp else 88.sp, lineHeight = 96.sp, fontFeatureSettings = "tnum"), color = if (rest) restInk else Color.White.copy(alpha = if (f.paused) 0.5f else 1f))
                Gap(20.dp)
                if (!f.timer) Parts(f)
                workedText(store, f)?.let { Gap(16.dp); Text(it, style = T.row, color = dim) }
                if (ready && !f.timer) Phrases.of(context, Moment.Back, f.startedAt / 1000 + f.round)?.let { Gap(28.dp); Text(it, style = T.row.copy(fontSize = 18.sp, lineHeight = 26.sp), color = C.streakBg, textAlign = TextAlign.Center) }
                if (rest) { Gap(28.dp); Text("Levántate y suelta el teléfono.", style = T.row, color = dim) }
            }
            FocusButton(f)
            Gap(8.dp)
            Row(Modifier.fillMaxWidth()) {
                if (f.taskId != null) Quiet("Hecha", Color.White, Modifier.weight(1f)) { done() }
                // With time left it asks first; between parts it just ends.
                Quiet(if (ready || rest) "Terminar" else "Dejarlo", dim, Modifier.weight(1f)) { if (ready || rest) { Focusing.finish(context); onBack() } else stop = true }
            }
        }
    }
    if (desk) Sheet("Modo mesa", "Para dejar este aparato parado y ver de lejos en qué estás y cuánto falta.", onClose = { desk = false }) {
        Text("La pantalla queda encendida, con poca luz. Si la apagas y la enciendes, el enfoque sigue ahí sin desbloquear: quien la mire verá el nombre de la tarea.", style = T.row.copy(fontSize = 17.sp, lineHeight = 24.sp))
        Gap(20.dp)
        MainButton("Usar en este aparato", icon = I.check) { desk = false; Focusing.setDesk(context, true); context.startActivity(DeskActivity.intent(context)); onBack() }
    }
    if (stop && !ready && !rest) {
        val min = ((FocusRules.left(f, System.currentTimeMillis()) + FocusRules.MIN - 1) / FocusRules.MIN).toInt()
        val seed = f.startedAt / 1000 + f.revision
        Sheet(if (min == 1) "Te falta 1 minuto" else "Te faltan $min minutos", onClose = { stop = false }) {
            pushFor(context, store, Moment.Stop, seed)?.let { Text(it, style = T.row.copy(fontSize = 18.sp, lineHeight = 26.sp), color = C.streakInk) }
            if (store.antivision.isNotBlank()) Phrases.of(context, Moment.Stop, seed)?.let { Gap(8.dp); Text(it, style = T.second.copy(fontSize = 16.sp, lineHeight = 22.sp)) }
            Gap(20.dp)
            MainButton("Sigo", icon = I.play) { stop = false; Focusing.resume(context) }
            Quiet("Dejarlo aquí", C.soft, Modifier.fillMaxWidth()) { stop = false; Focusing.finish(context); onBack() }
        }
    } else if (stop) LaunchedEffect(Unit) { stop = false }   // the part ended meanwhile. Being opened never ends anything: another app could open this
}

/** On every other screen: that it is running, and the way back. */
@Composable
fun FocusStrip() {
    val f = Focusing.now ?: return
    val left = leftOf(f)
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clip(RoundedCornerShape(16.dp)).background(C.ink).clickable { Focusing.open() }
        .heightIn(min = 52.dp).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(if (f.paused) I.pause else I.play, Color.White, 20.dp); GapW(10.dp)
        Text(if (f.phase == Phase.Rest) "Descanso" else f.title, Modifier.weight(1f), style = T.second, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
        GapW(10.dp)
        Text(if (f.phase == Phase.Ready) (if (f.timer) "¿Hecha?" else "¿Sigues?") else FocusRules.face(left), style = T.row.copy(fontFeatureSettings = "tnum"), color = Color.White)
    }
}
