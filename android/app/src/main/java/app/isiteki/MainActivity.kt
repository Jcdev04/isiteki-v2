package app.isiteki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    /** The date the alarm asked to plan. It keeps that date even if midnight passed. */
    private var dayFromAlarm by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Only once: turning the phone, or coming back from the recent apps, must not open that day again.
        dayFromAlarm = when {
            savedInstanceState != null -> savedInstanceState.getString(PENDING_DAY)
            intent.flags and android.content.Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0 -> null
            else -> intent.getStringExtra(PlanAlarm.EXTRA_DAY)
        }
        // Asked when opening, not each time the phone turns: without it the alarm cannot show.
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            val ask = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) {}
            if (savedInstanceState == null) ask.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent { App(dayFromAlarm = dayFromAlarm, onAlarmDayOpened = { dayFromAlarm = null }) }
    }

    /** A day still not opened (nobody signed in yet) is kept; one already opened is not. */
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(PENDING_DAY, dayFromAlarm)
    }

    private companion object { const val PENDING_DAY = "pending_day" }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        intent.getStringExtra(PlanAlarm.EXTRA_DAY)?.let { dayFromAlarm = it }
    }
}

enum class Tab(val label: String, val icon: String) { Hoy("Hoy", I.sun), Inbox("Inbox", I.inbox), Racha("Racha", I.flame) }

/** An inner screen on top of the tabs. */
enum class Inner { None, Day, Later, Profile, Connect }

@Composable
fun App(store: Store = viewModel(), dayFromAlarm: String? = null, onAlarmDayOpened: () -> Unit = {}) {
    if (!store.signedIn) {
        SignIn(store)
        return
    }
    var tab by rememberSaveable { mutableStateOf(Tab.Hoy) }
    var inner by rememberSaveable { mutableStateOf(Inner.None) }
    // The phone closed the app in the background: it remembers "a day was open" but not which. Back to the tabs, not to a blank page.
    LaunchedEffect(Unit) { if (inner == Inner.Day && !store.dayAsked && dayFromAlarm == null) inner = Inner.None }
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
    LaunchedEffect(Unit) { while (true) { delay(30_000); store.checkDay() } }   // the day may change with the app open
    var draft by rememberSaveable { mutableStateOf("") }   // what is half written survives a look at another screen
    BackHandler(inner != Inner.None) {
        if (inner == Inner.Day) store.closeDay()
        inner = if (inner == Inner.Connect) Inner.Profile else Inner.None
    }
    fun openDay(day: String) { store.open(day); inner = Inner.Day }
    LaunchedEffect(Unit) { PlanAlarm.scheduleDaily(context) }   // signed in: the alarm is set
    LaunchedEffect(dayFromAlarm) { if (dayFromAlarm != null) { openDay(dayFromAlarm); onAlarmDayOpened() } }

    Box(Modifier.fillMaxSize().background(C.bg), contentAlignment = Alignment.TopCenter) {
    Column(Modifier.widthIn(max = 600.dp).fillMaxSize().systemBarsPadding().imePadding()) {
        // A confirmation in doubt already says it next to its button: one notice only there.
        val doubtShown = inner == Inner.Day && store.pendingPlan != null
        val banner: @Composable () -> Unit = { Banners(store, doubtShown, alarmProblem) }
        Box(Modifier.weight(1f)) {
            androidx.compose.runtime.CompositionLocalProvider(LocalBanner provides banner) {
            when (inner) {
                Inner.Day -> DayScreen(store, onBack = { store.closeDay(); inner = Inner.None },
                    onConfirmedTomorrow = { store.closeDay(); inner = Inner.None; tab = Tab.Racha })
                Inner.Later -> LaterScreen(store, onBack = { inner = Inner.None })
                Inner.Profile -> ProfileScreen(store, onBack = { inner = Inner.None }, onConnect = { inner = Inner.Connect })
                Inner.Connect -> ConnectScreen(store, onBack = { inner = Inner.Profile })
                Inner.None -> when (tab) {
                    Tab.Hoy -> TodayScreen(store, onStreak = { tab = Tab.Racha }, onProfile = { inner = Inner.Profile }, onDay = ::openDay)
                    Tab.Inbox -> InboxScreen(store, onLater = { inner = Inner.Later })
                    Tab.Racha -> StreakScreen(store, onPlan = { openDay(store.tomorrow) })
                }
            }
            }
            Notice(store, Modifier.align(Alignment.BottomCenter))
        }
        // A day carries its own field, which writes into that day.
        if (inner == Inner.None && tab != Tab.Racha) {
            Capture("¿Qué tienes en la cabeza?", draft, { draft = it }) { store.capture(it) }
        }
        if (inner == Inner.None && !keyboardOpen) {
            Row(Modifier.fillMaxWidth().background(C.card).heightIn(min = 68.dp)) {
                Tab.entries.forEach { t ->
                    Column(Modifier.weight(1f).heightIn(min = 68.dp).clickable { if (tab != t) { tab = t; store.refresh() /* Claude may have changed things meanwhile */ } },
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

/** No connection, an old copy, an alarm that cannot ring: said under the title of the screen. */
@Composable
fun Banners(store: Store, doubtShown: Boolean, alarmProblem: PlanAlarm.Problem?) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val old = store.oldCopyDay
    if ((store.offline || old != null) && !doubtShown) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clip(RoundedCornerShape(16.dp)).background(C.ink)
            .padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(I.wifiOff, androidx.compose.ui.graphics.Color.White, 20.dp)
            GapW(10.dp)
            Text(when {
                old != null && !store.offline -> "Actualizando. Esto es del ${dayName(old)}."
                old != null -> "Sin conexión. Última copia del ${dayName(old)}."
                store.waiting == 1 -> "Sin conexión. 1 anotación por enviar."
                store.waiting > 1 -> "Sin conexión. ${store.waiting} anotaciones por enviar."
                else -> "Sin conexión. Puedes seguir anotando."
            }, style = T.second, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
        }
    }
    alarmProblem?.let { p ->
        // An alarm that cannot ring must never be a surprise at night.
        Text(p.text + " Toca para arreglarlo.", Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clip(RoundedCornerShape(16.dp))
            .background(C.streakBg).clickable { runCatching { context.startActivity(p.fix) } }.padding(14.dp), style = T.second, color = C.streakInk)
    }
}

/** The capture field: write and send. It asks nothing. */
@Composable
fun Capture(hint: String, onSend: (String) -> Boolean) {
    var text by rememberSaveable { mutableStateOf("") }
    Capture(hint, text, { text = it }, onSend)
}

@Composable
fun Capture(hint: String, text: String, onText: (String) -> Unit, onSend: (String) -> Boolean) {
    // The field is emptied only when the phone really saved what was written.
    fun send() { val t = text.trim(); if (t.isNotEmpty() && onSend(t)) onText("") }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).heightIn(min = 52.dp)
            .clip(RoundedCornerShape(26.dp)).background(C.card).padding(start = 2.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp).clip(CircleShape).named("Guardar").clickable { send() }, contentAlignment = Alignment.Center) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(C.ink), contentAlignment = Alignment.Center) {
                Icon(I.plus, androidx.compose.ui.graphics.Color.White, 20.dp)
            }
        }
        GapW(6.dp)
        Box(Modifier.weight(1f)) {
            if (text.isEmpty()) Text(hint, style = T.row, color = C.hint, fontWeight = FontWeight.Medium, maxLines = 1)
            BasicTextField(
                value = text, onValueChange = { onText(it.take(200)) }, singleLine = true, textStyle = T.row.copy(fontWeight = FontWeight.Medium),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { send() }), modifier = Modifier.fillMaxWidth().named(hint),
            )
        }
    }
}

/** One line saying what happened, with "Deshacer" when it can be undone. */
@Composable
fun Notice(store: Store, modifier: Modifier = Modifier) {
    val text = store.notice ?: return
    LaunchedEffect(text, store.undo) {   // the same words with another "Deshacer" are a new notice
        delay(if (store.undo != null) 8000 else 5000)   // with "Deshacer", time to reach it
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
    Column(Modifier.widthIn(max = 600.dp).fillMaxSize().systemBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
        Box(Modifier.size(64.dp).clip(RoundedCornerShape(20.dp)).background(C.ink), contentAlignment = Alignment.Center) {
            Icon(I.check, androidx.compose.ui.graphics.Color.White, 34.dp)
        }
        Gap(20.dp)
        Text("Isiteki", style = T.screen.copy(fontSize = 40.sp, lineHeight = 44.sp))
        Gap(8.dp)
        Text("Empieza por lo primero.", style = T.second.copy(fontSize = 18.sp, lineHeight = 24.sp))
        Gap(32.dp)
        if (BuildConfig.GOOGLE_WEB_CLIENT_ID.isNotEmpty()) {
            Box(Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(18.dp)).background(C.card)
                .border(2.dp, C.line, RoundedCornerShape(18.dp)).clickable(enabled = !store.signingIn) { Google.signIn(context, scope, store) },
                contentAlignment = Alignment.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("G", style = T.button.copy(fontSize = 22.sp), color = androidx.compose.ui.graphics.Color(0xFF4285F4))
                    GapW(12.dp)
                    Text(if (store.signingIn) "Entrando…" else "Continuar con Google", style = T.button, color = C.ink)
                }
            }
            Gap(12.dp)
            Text("No hay contraseña. Usamos tu cuenta de Google solo para saber quién eres.", Modifier.padding(horizontal = 4.dp), style = T.second)
        }
        DevSignIn(store)   // empty in the real app; test accounts only in the debug build
        store.notice?.let { Gap(16.dp); Text(it, style = T.second, color = C.danger) }
    }
    }
}
