package app.isiteki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    /** The date the alarm asked to plan. It keeps that date even if midnight passed. */
    private var dayFromAlarm by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dayFromAlarm = intent.getStringExtra(PlanAlarm.EXTRA_DAY)
        // Asked once: without it the alarm cannot show.
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) {}
                .launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent { App(dayFromAlarm = dayFromAlarm, onAlarmDayOpened = { dayFromAlarm = null }) }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        intent.getStringExtra(PlanAlarm.EXTRA_DAY)?.let { dayFromAlarm = it }
    }
}

enum class Tab(val label: String, val icon: String) { Hoy("Hoy", I.sun), Inbox("Inbox", I.inbox), Racha("Racha", I.flame) }

/** An inner screen on top of the tabs. */
enum class Inner { None, Day, Later, Profile }

@Composable
fun App(store: Store = viewModel(), dayFromAlarm: String? = null, onAlarmDayOpened: () -> Unit = {}) {
    if (!store.signedIn) {
        SignIn(store)
        return
    }
    var tab by rememberSaveable { mutableStateOf(Tab.Hoy) }
    var inner by rememberSaveable { mutableStateOf(Inner.None) }
    val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    val context = androidx.compose.ui.platform.LocalContext.current
    // Checked each time the app comes back: the person may have just changed it in the phone's settings.
    var alarmProblem by remember { mutableStateOf<PlanAlarm.Problem?>(null) }
    LifecycleResumeEffect(Unit) {
        store.refresh()
        alarmProblem = PlanAlarm.problem(context)
        PlanAlarm.scheduleDaily(context)   // a permission may have just been given: set it again, exact this time
        onPauseOrDispose { }
    }
    BackHandler(inner != Inner.None) {
        if (inner == Inner.Day) store.closeDay()
        inner = Inner.None
    }
    fun openDay(day: String) { store.open(day); inner = Inner.Day }
    LaunchedEffect(Unit) { PlanAlarm.scheduleDaily(context) }   // signed in: the alarm is set
    LaunchedEffect(dayFromAlarm) { if (dayFromAlarm != null) { openDay(dayFromAlarm); onAlarmDayOpened() } }

    Box(Modifier.fillMaxSize().background(C.bg), contentAlignment = Alignment.TopCenter) {
    Column(Modifier.widthIn(max = 600.dp).fillMaxSize().systemBarsPadding().imePadding()) {
        val old = store.oldCopyDay
        if (store.offline || old != null) {
            Text(if (old != null && !store.offline) "Actualizando. Esto es la última copia, del ${dayName(old)}." else if (old != null) "Sin conexión. Última copia del ${dayName(old)}." else if (store.waiting > 0) "Sin conexión. ${store.waiting} por enviar. Puedes seguir anotando." else "Sin conexión. Puedes seguir anotando.", Modifier.fillMaxWidth().background(C.ink).padding(12.dp),
                style = T.second, color = androidx.compose.ui.graphics.Color.White)
        }
        alarmProblem?.let { p ->
            // An alarm that cannot ring must never be a surprise at night.
            Text(p.text + " Toca para arreglarlo.", Modifier.fillMaxWidth().background(C.streakBg)
                .clickable { runCatching { context.startActivity(p.fix) } }.padding(12.dp), style = T.second, color = C.streakInk)
        }
        Box(Modifier.weight(1f)) {
            when (inner) {
                Inner.Day -> DayScreen(store, onBack = { store.closeDay(); inner = Inner.None },
                    onConfirmedTomorrow = { store.closeDay(); inner = Inner.None; tab = Tab.Racha })
                Inner.Later -> LaterScreen(store, onBack = { inner = Inner.None })
                Inner.Profile -> ProfileScreen(store, onBack = { inner = Inner.None })
                Inner.None -> when (tab) {
                    Tab.Hoy -> TodayScreen(store, onStreak = { tab = Tab.Racha }, onProfile = { inner = Inner.Profile }, onDay = ::openDay)
                    Tab.Inbox -> InboxScreen(store, onLater = { inner = Inner.Later })
                    Tab.Racha -> StreakScreen(store, onPlan = { openDay(store.tomorrow) })
                }
            }
            Notice(store, Modifier.align(Alignment.BottomCenter))
        }
        val captureDay = if (inner == Inner.Day) store.openDay?.day else null
        if ((inner == Inner.None && tab != Tab.Racha) || inner == Inner.Day) {
            Capture(if (captureDay != null) "Anotar para ${store.openDay?.name}" else "¿Qué tienes en la cabeza?") { store.capture(it, captureDay) }
        }
        if (inner == Inner.None && !keyboardOpen) {
            Row(Modifier.fillMaxWidth().background(C.card).height(68.dp)) {
                Tab.entries.forEach { t ->
                    Column(Modifier.weight(1f).fillMaxSize().clickable { if (tab != t) { tab = t; store.refresh() /* Claude may have changed things meanwhile */ } },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
                        Icon(t.icon, if (tab == t) C.ink else C.hint)
                        Text(t.label, style = T.small, color = if (tab == t) C.ink else C.hint,
                            fontWeight = if (tab == t) FontWeight.Bold else FontWeight.SemiBold)
                    }
                }
            }
        }
    }
    }
}

/** The capture field: write and send. It asks nothing. */
@Composable
fun Capture(hint: String, onSend: (String) -> Boolean) {
    var text by rememberSaveable { mutableStateOf("") }
    // The field is emptied only when the phone really saved what was written.
    fun send() { val t = text.trim(); if (t.isNotEmpty() && onSend(t)) text = "" }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).height(52.dp)
            .clip(RoundedCornerShape(26.dp)).background(C.card).padding(start = 8.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(C.ink).clickable { send() }, contentAlignment = Alignment.Center) {
            Icon(I.plus, androidx.compose.ui.graphics.Color.White, 20.dp)
        }
        GapW(12.dp)
        Box(Modifier.weight(1f)) {
            if (text.isEmpty()) Text(hint, style = T.row, color = C.hint, fontWeight = FontWeight.Medium, maxLines = 1)
            BasicTextField(
                value = text, onValueChange = { text = it }, singleLine = true, textStyle = T.row.copy(fontWeight = FontWeight.Medium),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { send() }), modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** One line saying what happened, with "Deshacer" when it can be undone. */
@Composable
fun Notice(store: Store, modifier: Modifier = Modifier) {
    val text = store.notice ?: return
    LaunchedEffect(text) {
        delay(5000)
        store.notice = null
        store.undo = null
    }
    Row(
        modifier.fillMaxWidth().padding(12.dp).clip(RoundedCornerShape(18.dp)).background(C.ink).padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, Modifier.weight(1f).padding(vertical = 14.dp), style = T.second, color = androidx.compose.ui.graphics.Color.White)
        val undo = store.undo
        if (undo != null) {
            Quiet("Deshacer", androidx.compose.ui.graphics.Color.White) { store.notice = null; store.undo = null; undo() }
        }
    }
}

@Composable
fun SignIn(store: Store) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    Box(Modifier.fillMaxSize().background(C.bg), contentAlignment = Alignment.Center) {
    Column(Modifier.widthIn(max = 600.dp).fillMaxSize().systemBarsPadding().padding(24.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
        Text("Isiteki", style = T.screen)
        Gap(8.dp)
        Text("Pocas cosas, bien elegidas.", style = T.second)
        Gap(32.dp)
        if (BuildConfig.GOOGLE_WEB_CLIENT_ID.isNotEmpty()) {
            MainButton("Continuar con Google") { Google.signIn(context, scope, store) }
            Gap(12.dp)
            Text("No hay contraseña. Usamos tu cuenta de Google solo para saber quién eres.", style = T.second)
        }
        DevSignIn(store)   // empty in the real app; test accounts only in the debug build
        store.notice?.let { Gap(16.dp); Text(it, style = T.second, color = C.danger) }
    }
    }
}
