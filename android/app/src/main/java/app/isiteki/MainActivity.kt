package app.isiteki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    /** The date the alarm asked to plan. It keeps that date even if midnight passed. */
    private var dayFromAlarm by mutableStateOf<String?>(null)
    /** The task whose alarm was just answered with "Ver y empezar". */
    private var taskFromAlarm by mutableStateOf<String?>(null)
    /** "Empezar" on the alarm of the morning. */
    private var begin by mutableStateOf(false)
    /** The notice of a habit, touched: which one, and of what day. */
    private var habit by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Art.warm(applicationContext)   // while the day is being read, so no screen waits for its drawing
        // Only once: turning the phone, or coming back from the recent apps, must not open that day again.
        dayFromAlarm = when {
            savedInstanceState != null -> savedInstanceState.getString(PENDING_DAY)
            intent.flags and android.content.Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0 -> null
            else -> dayOf(intent)
        }
        // Asked when opening, not each time the phone turns: without it the alarm cannot show.
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            val ask = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) {}
            if (savedInstanceState == null) ask.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
        if (savedInstanceState == null) { openFocus(intent); openTask(intent); openDay(intent); openHabits(intent) } else taskFromAlarm = savedInstanceState.getString(PENDING_TASK)
        val store = Store.get(this)
        // Another person, another screen from the start: nothing half written passes from one to the next.
        setContent { androidx.compose.runtime.key(store.signedIn, store.api.userId) { App(store, dayFromAlarm = dayFromAlarm, onAlarmDayOpened = { dayFromAlarm = null }, taskFromAlarm = taskFromAlarm, onAlarmTaskSeen = { taskFromAlarm = null }, begin = begin, onBegun = { begin = false }, habit = habit, onHabit = { habit = null }) } }
    }

    /** A day still not opened (nobody signed in yet) is kept; one already opened is not. */
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(PENDING_DAY, dayFromAlarm)
        outState.putString(PENDING_TASK, taskFromAlarm)
    }

    private companion object { const val PENDING_DAY = "pending_day"; const val PENDING_TASK = "pending_task" }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        dayOf(intent)?.let { dayFromAlarm = it }
        openFocus(intent)
        openTask(intent)
        openDay(intent)
        openHabits(intent)
        // Something was asked for, and it goes first: the sheet of the permissions leaves, and this once does not ask.
        if (dayFromAlarm != null || taskFromAlarm != null || begin || habit != null || intent.getBooleanExtra(Focusing.EXTRA_OPEN, false)) { Setup.quiet = true; Store.get(this).setupOpen = false }
    }

    /** Another app may open this one with anything written in it: only a real date counts. */
    private fun dayOf(intent: android.content.Intent): String? = intent.getStringExtra(PlanAlarm.EXTRA_DAY)?.let { runCatching { java.time.LocalDate.parse(it).toString() }.getOrNull() }

    /** Somebody is there: what was sounding is quiet. Only being on the screen is not enough, they may be across the room. */
    override fun dispatchTouchEvent(e: android.view.MotionEvent): Boolean { Focusing.hush(this); return super.dispatchTouchEvent(e) }

    private fun openTask(intent: android.content.Intent) {
        if (intent.flags and android.content.Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0) intent.getStringExtra(TaskAlarm.EXTRA_ID)?.let { taskFromAlarm = it }
    }

    private fun openDay(intent: android.content.Intent) {
        if (intent.flags and android.content.Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0 && intent.getBooleanExtra(Morning.EXTRA_BEGIN, false)) { Morning.silence(this); begin = true }
    }

    private fun openHabits(intent: android.content.Intent) {
        if (intent.flags and android.content.Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0 && intent.hasExtra(HabitAlarm.EXTRA_OPEN)) habit = intent.getStringExtra(HabitAlarm.EXTRA_OPEN)
    }

    /** Touched on the fixed notice. Not when coming back from the recent apps. */
    private fun openFocus(intent: android.content.Intent) {
        if (intent.getBooleanExtra(Focusing.EXTRA_OPEN, false) && intent.flags and android.content.Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0 && Focusing.load(this) != null) {
            Focusing.hush(this)
            Focusing.open(intent.getBooleanExtra(Focusing.EXTRA_STOP, false))
        }
    }
}

enum class Tab(val label: String, val icon: String, val place: Place) { Hoy("Hoy", I.sun, Place.Hoy), Inbox("Inbox", I.inbox, Place.Inbox), Semana("Semana", I.calendar, Place.Semana), Habitos("Hábitos", I.repeat, Place.Habitos), Racha("Racha", I.flame, Place.Racha) }

/** An inner screen on top of the tabs. */
enum class Inner { None, Focus, Day, Profile, Connect, History, Habits }

@Composable
fun App(store: Store, dayFromAlarm: String? = null, onAlarmDayOpened: () -> Unit = {}, taskFromAlarm: String? = null, onAlarmTaskSeen: () -> Unit = {}, begin: Boolean = false, onBegun: () -> Unit = {}, habit: String? = null, onHabit: () -> Unit = {}) {
    if (!store.signedIn) {
        SignIn(store)
        return
    }
    var tab by rememberSaveable { mutableStateOf(Tab.Hoy) }
    var inner by rememberSaveable { mutableStateOf(Inner.None) }
    var week by rememberSaveable { mutableStateOf(0) }   // how far from this one; a day opened from it comes back to it
    var day by rememberSaveable { mutableStateOf("") }   // the one open in Inner.Day
    val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    val context = androidx.compose.ui.platform.LocalContext.current
    var alarmProblem by remember { mutableStateOf<PlanAlarm.Problem?>(null) }
    LifecycleResumeEffect(Unit) {
        store.refresh()
        Focusing.restore(context)   // its notice too: updating the app takes it away
        PlanAlarm.scheduleDaily(context)   // a permission may have just been given: set it again, exact this time
        onPauseOrDispose { }
    }
    // Each time the app is in front again (from the settings, or from the bar where the phone is silenced), and when today's alarms change.
    val window = androidx.compose.ui.platform.LocalWindowInfo.current
    val inFront = window.isWindowFocused
    LaunchedEffect(inFront, TaskAlarm.changes) { alarmProblem = PlanAlarm.problem(context) }
    // The permissions, asked in one sheet when opening. Not over a focus, nor a day or a task that an alarm just opened.
    // Read on each return, not by the focus: with the sheet open the focus is the sheet's.
    var needs by remember { mutableStateOf(emptyList<Setup.Need>()) }
    LifecycleResumeEffect(Unit) {
        needs = Setup.needs(context)
        val quiet = Setup.quiet.also { Setup.quiet = false }   // said by onNewIntent: this block still sees the values it began with
        if (!quiet && !begin && dayFromAlarm == null && taskFromAlarm == null && Focusing.now == null && Setup.asks(needs, Setup.later(context))) store.setupOpen = true
        onPauseOrDispose { }
    }
    if (store.setupOpen) SetupSheet(needs, onOpen = { Setup.open(context, it) }) { Setup.leave(context, needs); store.setupOpen = false }
    LaunchedEffect(begin) { if (begin) { tab = Tab.Hoy; inner = Inner.None; store.beginning = true; onBegun() } }
    LaunchedEffect(habit) { if (habit != null) { tab = Tab.Habitos; inner = Inner.None } }
    // The hour of the morning, asked once: with the day already here, and nothing else open or asked for.
    var askMorning by remember { mutableStateOf(!Morning.asked(context)) }
    if (askMorning && !Morning.asked(context) && needs.isNotEmpty() && !store.setupOpen && store.today.isNotEmpty() && inner == Inner.None && !store.beginning && dayFromAlarm == null && taskFromAlarm == null && Focusing.now == null)
        MorningSheet(store) { askMorning = false }
    LaunchedEffect(Unit) { while (true) { delay(30_000); store.checkDay(seen = window.isWindowFocused) } }   // the day may change with the app open
    var draft by rememberSaveable { mutableStateOf("") }   // what is half written survives a look at another screen
    fun back() { inner = if (inner == Inner.Connect || inner == Inner.History) Inner.Profile else Inner.None }
    BackHandler(inner != Inner.None) {
        back()
    }
    var askedSeen by rememberSaveable { mutableStateOf(0) }
    LaunchedEffect(Focusing.asked) { if (Focusing.asked != askedSeen) { askedSeen = Focusing.asked; if (Focusing.now != null) { if (Focusing.desk(context) && !Focusing.stopping) context.startActivity(DeskActivity.intent(context)) else inner = Inner.Focus } } }
    fun openDay(which: String) { day = which; inner = Inner.Day }
    LaunchedEffect(Unit) { PlanAlarm.scheduleDaily(context) }   // signed in: the alarm is set
    LaunchedEffect(dayFromAlarm) {
        if (dayFromAlarm != null) {
            context.getSystemService(android.app.NotificationManager::class.java).cancel(PlanAlarm.NOTIFICATION)
            openDay(dayFromAlarm); onAlarmDayOpened()
        }
    }

    // "Ver y empezar" on an alarm: straight to beginning that task. Done or gone meanwhile, there is nothing to begin.
    val answered = if (taskFromAlarm == null || Focusing.now != null) null else store.tasks.firstOrNull { it.id == taskFromAlarm && !it.done && !it.waiting }
    val found = androidx.compose.runtime.rememberUpdatedState(answered != null)
    LaunchedEffect(taskFromAlarm) {
        if (taskFromAlarm == null) return@LaunchedEffect
        TaskAlarm.offerGone(context, taskFromAlarm)
        if (Focusing.now != null) { onAlarmTaskSeen(); return@LaunchedEffect }   // working on another one: it is not asked now, nor later by surprise
        tab = Tab.Hoy; inner = Inner.None
        delay(6_000)   // time for the list to arrive
        if (!found.value) onAlarmTaskSeen()
    }
    if (answered != null) FocusPicker(store, answered, onClose = onAlarmTaskSeen)

    if (inner == Inner.Focus) { FocusScreen(store) { inner = Inner.None }; return }
    val place = when (inner) { Inner.None -> tab.place; Inner.Day -> Place.Day; Inner.Habits -> Place.Habitos; else -> Place.Other }
    // Read only when painting: the screen is not made again for each step of the color.
    val behind = androidx.compose.animation.animateColorAsState(place.bg, androidx.compose.animation.core.tween(220), label = "place")
    Box(Modifier.fillMaxSize().drawBehind { drawRect(behind.value) }, contentAlignment = Alignment.TopCenter) {
    Column(Modifier.widthIn(max = 600.dp).fillMaxSize().systemBarsPadding().imePadding()) {
        val banner: @Composable () -> Unit = { Banners(store, alarmProblem, missing = needs.count { !it.ok }) }
        Box(Modifier.weight(1f)) {
            androidx.compose.runtime.CompositionLocalProvider(LocalBanner provides banner, LocalWriting provides keyboardOpen) {
            when (inner) {
                Inner.Focus -> {}
                Inner.Day -> DayScreen(store, day, onBack = { inner = Inner.None })
                Inner.Profile -> ProfileScreen(store, needs.count { !it.ok }, onBack = { inner = Inner.None }, onConnect = { inner = Inner.Connect }, onHistory = { inner = Inner.History })
                Inner.Habits -> MyHabitsScreen(store, onBack = ::back)
                Inner.History -> HistoryScreen(store, onBack = ::back)
                Inner.Connect -> ConnectScreen(store, onBack = { inner = Inner.Profile })
                Inner.None -> when (tab) {
                    Tab.Hoy -> TodayScreen(store, onStreak = { tab = Tab.Racha }, onProfile = { inner = Inner.Profile }, onPlan = { openDay(store.tomorrow) }, onHabits = { tab = Tab.Habitos })
                    Tab.Inbox -> InboxScreen(store)
                    Tab.Semana -> WeekScreen(store, week, { week = it }, onDay = ::openDay)
                    Tab.Habitos -> HabitsScreen(store, habit, onHabit, onManage = { inner = Inner.Habits }, onPlan = { openDay(store.tomorrow) })
                    Tab.Racha -> StreakScreen(store, onPlan = { openDay(store.tomorrow) })
                }
            }
            }
            if (inner != Inner.Day) Notice(store, Modifier.align(Alignment.BottomCenter))   // a day has its own, above its buttons
        }
        // A day carries its own field, which writes into that day.
        if (inner == Inner.None && tab != Tab.Racha && tab != Tab.Habitos) {
            // From Hoy it goes to today; from the Inbox, without a date. The button of the date says it, and changes it.
            QuickAdd(store, "¿Qué tienes en la cabeza?", if (tab == Tab.Hoy) store.clockToday.toString() else null, draft, { draft = it }) { new -> store.capture(new, seen = if (tab == Tab.Hoy) new.all { it.day == store.clockToday.toString() } else tab == Tab.Inbox && new.all { it.day == null }) }
        }
        if (inner == Inner.None && !keyboardOpen) {
            // Five names in one line: with big letters they grow only to what fits, and never break.
            val most = (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp / 5f - 4f) / 3.9f / androidx.compose.ui.platform.LocalDensity.current.fontScale
            Row(Modifier.fillMaxWidth().background(C.card).heightIn(min = 68.dp)) {
                Tab.entries.forEach { t ->
                    Column(Modifier.weight(1f).heightIn(min = 68.dp).selectable(tab == t, role = androidx.compose.ui.semantics.Role.Tab) { if (tab != t) { tab = t; week = 0; if (System.currentTimeMillis() - store.savedAt > 60_000) store.refresh() /* Claude may have changed things meanwhile */ } },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
                        Icon(t.icon, if (tab == t) t.place.accent else C.hint)
                        Text(t.label, style = T.small.copy(fontSize = minOf(13f, most).sp), maxLines = 1, softWrap = false, color = if (tab == t) t.place.accent else C.hint,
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
fun Banners(store: Store, alarmProblem: PlanAlarm.Problem?, missing: Int = 0) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val old = store.oldCopyDay
    FocusStrip()
    if (store.offline || old != null) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clip(RoundedCornerShape(16.dp)).background(C.ink)
            .padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(I.wifiOff, androidx.compose.ui.graphics.Color.White, 20.dp)
            GapW(10.dp)
            Text(when {
                old != null && !store.offline -> "Actualizando. Esto es del ${dayName(old)}."
                old != null -> "Sin conexión. Última copia del ${dayName(old)}."
                store.unsent == 1 -> "Sin conexión. 1 cambio por enviar."
                store.unsent > 1 -> "Sin conexión. ${store.unsent} cambios por enviar."
                else -> "Sin conexión. Puedes seguir anotando y completando."
            }, style = T.second, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
        }
    }
    // An alarm that cannot ring must never be a surprise at night.
    // What the sheet does not ask for (the phone in silence, today) goes before what it does.
    val sheet = missing > 0 && alarmProblem?.permission != false
    val say = if (sheet) "Tus alarmas pueden fallar: falta${if (missing == 1) " 1 permiso" else "n $missing permisos"}." else alarmProblem?.text
    if (say != null) {
        Text(say + " Toca para arreglarlo.", Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).clip(RoundedCornerShape(16.dp))
            .background(C.streakBg).clickable { if (sheet) store.setupOpen = true else runCatching { context.startActivity(alarmProblem?.fix) } }.padding(14.dp), style = T.second, color = C.streakInk)
    }
}

/** One line saying what happened, with "Deshacer" when it can be undone. */
@Composable
fun Notice(store: Store, modifier: Modifier = Modifier) {
    val text = store.notice ?: return
    LaunchedEffect(text, store.undo) {   // the same words with another "Deshacer" are a new notice
        delay(if (store.undo != null) 5000L else 5000L + 40 * (text.length - 80).coerceAtLeast(0))   // a long reason stays longer
        store.notice = null
        store.undo = null
    }
    Row(
        modifier.fillMaxWidth().padding(12.dp).clip(RoundedCornerShape(18.dp)).background(C.ink).padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, Modifier.weight(1f).padding(vertical = 14.dp).semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite }, style = T.second, color = androidx.compose.ui.graphics.Color.White,
            // With "Deshacer" the title may be long, and it is just what was touched. A reason is read whole.
            maxLines = if (store.undo != null) 1 else 10, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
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
