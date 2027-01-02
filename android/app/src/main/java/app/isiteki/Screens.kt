@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package app.isiteki

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

/** A screen that scrolls, with the side margin. The capture field and the tabs stay fixed below. */
@Composable
fun Screen(content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 4.dp, bottom = 24.dp), content = content)

/**
 * One task, the same on every screen: its circle, its text, and under it what
 * is known of it. Touching the text opens it whole; the three dots (or holding
 * it down) open the usual; to the left it is deleted, to the right it is
 * focused on. `day`: say the date too.
 */
@Composable
fun TaskRow(store: Store, task: Task, day: Boolean = false, big: Boolean = false, onOpen: (Task) -> Unit) {
    val leaving = task.id in store.leaving
    val swept = task.id in store.swept
    // Ticked: it is seen done for a moment, and then the row folds. Swept away: it folds as it goes.
    val wait = if (swept) 80 else 260
    androidx.compose.animation.AnimatedVisibility(!leaving && !swept, enter = androidx.compose.animation.EnterTransition.None,
        exit = androidx.compose.animation.shrinkVertically(androidx.compose.animation.core.tween(220, wait)) + androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(180, wait))) {
        TaskLine(store, if (leaving) task.copy(done = true) else task, day, big, onOpen)
    }
}

/** Written just now: the list goes to it by itself, so it is always seen where it landed. */
@Composable
fun Modifier.inSight(store: Store, task: Task): Modifier {
    val sight = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    // Also when the service answers: the row is another one then, and the first may not have had the time.
    val last = store.isNewest(task)
    LaunchedEffect(last) { if (last) { kotlinx.coroutines.delay(60); sight.bringIntoView() } }
    return bringIntoViewRequester(sight)
}

@Composable
private fun TaskLine(store: Store, task: Task, day: Boolean, big: Boolean, onOpen: (Task) -> Unit) {
    val haptic = LocalHapticFeedback.current
    var hold by remember { mutableStateOf(false) }
    var begin by remember { mutableStateOf(false) }
    fun options() { if (task.waiting) store.sayUnsent() else hold = true }
    SwipeRow(!task.done, onAway = { if (task.waiting) { store.sayUnsent(); false } else store.sweep(task) },
        onFocus = { if (task.waiting) store.sayUnsent() else if (Focusing.now?.taskId == task.id) Focusing.open() else begin = true }) {
    val lit by androidx.compose.animation.animateColorAsState(if (store.isFresh(task)) C.fresh else C.card, androidx.compose.animation.core.tween(600), label = "lit")
    Row(Modifier.inSight(store, task).background(lit).padding(start = 6.dp, end = if (task.done) 16.dp else 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(task.priority, task.done, (if (task.done) "Devolver a pendientes: " else "Marcar como hecha: ") + task.title) {
            if (task.waiting) store.sayUnsent() else { if (!task.done) haptic.performHapticFeedback(HapticFeedbackType.Confirm); store.complete(task, !task.done) }
        }
        Column(Modifier.weight(1f).tap(onHold = { if (!task.done) options() }) { if (task.waiting) store.sayUnsent() else if (!task.done) onOpen(task) }.padding(start = 4.dp, top = 12.dp, bottom = 12.dp)) {
            Text(task.title, style = if (big) T.inner.copy(fontSize = 22.sp, lineHeight = 28.sp) else T.row, color = if (task.done) C.soft else C.ink, textDecoration = if (task.done) TextDecoration.LineThrough else null, maxLines = 3, overflow = TextOverflow.Ellipsis)
            val area = store.areaOf(task)
            val late = store.isLate(task)
            val gone = day && task.day != null && task.day < store.today
            val facts = listOfNotNull(
                if (task.waiting && store.offline) "Por enviar" else null,
                if (day) task.day?.let { dayLabel(it, store.clockToday) } else null,
                task.startTime?.let { clock(it) },
                task.durationMin?.let { durationText(it) },
                store.workedOn(task.id).takeIf { it >= 1 }?.let { "llevas ${durationText(it)}" },
            ).joinToString(" · ")
            if (!task.done && (facts.isNotEmpty() || area != null)) FlowRow(itemVerticalAlignment = Alignment.CenterVertically) {
                // One thing in red, and only one: the date if it is of another day, the hour if it was today.
                val red = if (gone) task.day?.let { dayLabel(it, store.clockToday) } else if (late) task.startTime?.let { clock(it) } else null
                if (facts.isNotEmpty()) Text(androidx.compose.ui.text.buildAnnotatedString {
                    append(facts)
                    if (red != null) facts.indexOf(red).takeIf { it >= 0 }?.let { addStyle(androidx.compose.ui.text.SpanStyle(C.danger, fontWeight = FontWeight.Bold), it, it + red.length) }
                }, if (red != null) Modifier.named(facts + if (gone) ". De un día que pasó" else ". Su hora ya pasó") else Modifier, style = T.small)
                if (task.rings) { GapW(4.dp); Icon(I.alarm, C.soft, 16.dp, Modifier.named("Con alarma")) }
                if (area != null) {
                    if (facts.isNotEmpty()) Text(" · ", style = T.small)
                    AreaIcon(area.icon, tone(area.color).text, 15.dp); GapW(4.dp)
                    Text(area.name, style = T.small, color = tone(area.color).text)
                }
            }
        }
        if (!task.done) Box(Modifier.size(width = 44.dp, height = 48.dp).clip(CircleShape).named("Opciones: " + task.title).clickable { options() }, contentAlignment = Alignment.Center) { Icon(I.dots, C.soft, 20.dp) }
    }
    }
    if (hold) HoldSheet(store, task) { hold = false }
    if (begin) FocusPicker(store, task, byHand = true) { begin = false }
}

/** `rest`: what goes after, apart but in sight, under a line that says it. */
@Composable
fun TaskCard(store: Store, tasks: List<Task>, day: Boolean = false, rest: List<Task> = emptyList(), onOpen: (Task) -> Unit) = Card {
    tasks.forEachIndexed { i, t -> key(t.id) { if (i > 0) Divider(); TaskRow(store, t, day, onOpen = onOpen) } }
    if (rest.isNotEmpty()) Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Lo demás · ${rest.size}", style = T.small); GapW()
        Box(Modifier.weight(1f).height(1.dp).background(C.line))
    }
    rest.forEachIndexed { i, t -> key(t.id) { if (i > 0) Divider(); TaskRow(store, t, day, onOpen = onOpen) } }
}

/** The done ones, folded under one line. */
@Composable
private fun DoneTasks(store: Store, done: List<Task>) {
    if (done.isEmpty()) return
    var open by rememberSaveable { mutableStateOf(false) }
    Gap(4.dp)
    Unfold(if (open) "Ocultar hechas" else "Ver " + plural(done.size, "hecha", "hechas"), open) { open = !open }
    if (open) TaskCard(store, done) {}
}

private fun plural(n: Int, one: String, many: String) = if (n == 1) "1 $one" else "$n $many"

/** Opened without connection and without a kept copy: say it instead of a blank page. */
@Composable
fun NothingYet(store: Store) {
    if (store.offline && !store.loading)
        Text("Se verá al volver la conexión. Lo que anotes se guarda en este teléfono.", Modifier.fillMaxWidth().padding(24.dp), style = T.second, textAlign = TextAlign.Center)
}

// ------------------------------------------------------------------ Hoy

@Composable
fun TodayScreen(store: Store, onStreak: () -> Unit, onProfile: () -> Unit, onPlan: () -> Unit, onHabits: () -> Unit) {
    var sheet by remember { mutableStateOf<Task?>(null) }
    var choosing by rememberSaveable { mutableStateOf(false) }
    var first by remember { mutableStateOf<Task?>(null) }   // the one the morning points at, touched to begin
    var party by remember { mutableStateOf(false) }
    val today = store.today
    val writing = LocalWriting.current
    val activity = LocalContext.current as? android.app.Activity
    DisposableEffect(Unit) { onDispose { if (activity?.isChangingConfigurations != true) store.beginning = false } }   // turning the phone is not leaving
    // Counted from what is true now: the circle of the goal fills while the row is still leaving.
    val progress = store.tasks.progress(today, store.doneToday, store.pickedToday)
    val nothing = today.isNotEmpty() && progress.done + progress.apart == 0 && store.shown.ofDay(today).isEmpty() && store.shown.overdue(today).isEmpty()
    Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize()) {
        // A copy of another day is never shown under the word "Hoy".
        Header(if (store.oldCopyDay != null) "Última copia" else "Hoy", today.ifEmpty { null }?.let { if (store.oldCopyDay != null) longDate(it) else headerDate(it) },
            art = if (store.oldCopyDay != null || nothing) null else if (progress.won && progress.done > 0) R.drawable.teki_listo else Place.Hoy.art) {
            // Off while the plan of tomorrow is missing, soft while the partner's is, and lit when both are there.
            val s = store.streak
            val alone = s?.optBoolean("has_partner") != true
            val known = store.oldCopyDay == null
            val mine = known && store.tomorrowConfirmed
            val both = mine && (alone || s?.optJSONObject("partner")?.optBoolean("tomorrow_confirmed") == true)
            val ink = if (both) C.streakBg else if (mine || !known) C.streakInk else C.soft
            Row(Modifier.height(48.dp).clip(RoundedCornerShape(24.dp)).background(if (both) C.streakInk else if (mine || !known) C.streakBg else C.card).clickable(onClick = onStreak)
                .named("Racha: ${s?.optInt("streak") ?: 0}. " + (if (!known) "" else if (both) "Mañana listo" else if (mine) "Falta ${s?.str("partner_name")}" else "Falta tu plan de mañana")).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(I.flame, ink, 22.dp)
                GapW(6.dp)
                Rolling(s?.optInt("streak") ?: 0, T.row.copy(fontSize = 18.sp), ink)
            }
            GapW()
            Avatar(store.name, 48.dp, modifier = Modifier.clip(CircleShape).named("Perfil").clickable(onClick = onProfile))
        }
        if (today.isEmpty()) { NothingYet(store); return@Column }
        val late = store.shown.overdue(today)
        val now = store.shown.ofDay(today).ordered(store.view)
        val chosen = store.shown.chosenOf(today)
        // Only with a plan is there something apart from it.
        val planned = store.tasks.any { it.chosen && it.day == today }
        val rest = if (planned) now.filter { !it.chosen } else emptyList()
        val calendar = store.view == DayView.Calendar && now.isNotEmpty()
        val pointed = if (store.beginning && store.oldCopyDay == null) (if (planned) chosen else now).firstOrNull { !it.waiting && it.id !in store.leaving } else null
        val apart = store.tasks.apart(today, store.clockToday.toString())
        Screen {
            if (apart.isNotEmpty()) { Label("Recién anotado para hoy"); TaskCard(store, apart) {}; if (now.isNotEmpty()) Label("Del ${dayName(today)}") }
            // With a copy of another day there is no "today" to count.
            if (!writing && store.oldCopyDay == null && (progress.done > 0 || progress.apart > 0 || progress.left > 0)) { GoalCard(store, progress, slim = calendar || pointed != null, { party = true }, onPlan) { choosing = true }; Gap() }
            if (pointed != null && Focusing.now == null && !writing) {
                Card(big = true, color = C.streakBg) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Empieza por esta", style = T.second, color = C.streakInk)
                        Text(pointed.title, style = T.first, color = C.streakInk, maxLines = 4, overflow = TextOverflow.Ellipsis)
                        Gap(14.dp)
                        MainButton("Empezar", icon = I.play) { first = pointed }
                    }
                }
                Gap()
            }
            if (now.isNotEmpty() && !writing) { ViewRow(store); Gap() }
            if (calendar) CalendarView(store, now, late) { sheet = it }
            else if (now.isNotEmpty()) TaskCard(store, if (chosen.isEmpty()) now else if (store.view == DayView.Hour) chosen.ordered(DayView.Hour) else chosen, rest = if (chosen.isNotEmpty()) rest else emptyList()) { sheet = it }   // all of it, what was chosen first
            else if (nothing && apart.isEmpty()) Empty(R.drawable.teki_libre, "Nada para hoy", "Escríbelo abajo. También con hora: \"Llamar al banco 3pm\".")
            if (late.isNotEmpty() && !calendar) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { Label("De días anteriores") }
                    Quiet("Pasar todo a hoy") { store.toDay(late, today) }
                }
                TaskCard(store, late, day = true) { sheet = it }
            }
            // After everything else: the tasks go first.
            if (!writing && store.habitsToday.isNotEmpty()) { Gap(16.dp); HabitsCard(store, onHabits, onPlan) }
        }
    }
    if (party) Confetti { party = false }
    }
    if (choosing) FocusPicker(store) { choosing = false }
    first?.let { t -> FocusPicker(store, t, byHand = true) { first = null } }
    sheet?.let { TaskSheet(store, it) { sheet = null } }
}

/** What to say in a moment of doubt: the person's own words first. Null: they want no phrases. */
fun pushFor(c: android.content.Context, store: Store, moment: Moment, seed: Long): String? =
    if (Phrases.voice(c) == Voice.Nada) null else if (store.antivision.isNotBlank()) "Tú lo escribiste: \"${store.antivision}\"" else Phrases.of(c, moment, seed)

/** "Mañana listo", and what it says while the answer is in doubt: never "listo" without the service. */
@Composable
private fun ReadyButton(store: Store) {
    val pending = store.pendingPlan
    val noted = store.tasks.ofDay(store.tomorrow)
    val missing = store.planMin - noted.count { !it.waiting }
    when {
        // They are written, and the service does not have them all yet.
        pending == null && missing > 0 && noted.size >= store.planMin -> MainButton(if (store.offline) "Esperando conexión" else "Guardando tus tareas…", enabled = false) {}
        pending == null -> MainButton(if (missing <= 0) "Mañana listo" else if (missing == 1) "Falta 1 tarea" else "Faltan $missing tareas", enabled = missing <= 0, icon = I.check.takeIf { missing <= 0 },
            whyOff = { store.notice = "Con ${store.planMin} tareas para mañana ya puedes dejarlo listo." }) { store.tomorrowReady() }
        store.planSending -> MainButton("Confirmando…", enabled = false) {}
        else -> Column {
            // Sent without an answer, or never sent: say which.
            Warning(when {
                pending.sent -> "No pudimos comprobar la confirmación."
                store.offline -> "Sin conexión. Tu plan todavía no se confirmó."
                else -> "Tu plan todavía no se confirmó."
            }, if (store.offline) I.wifiOff else I.clock)
            Gap(8.dp)
            if (!pending.sent && store.offline) MainButton("Esperando conexión", enabled = false) {}
            else if (pending.sent) MainButton("Comprobar", enabled = !store.loading) { store.checkPlan() }
            else MainButton("Reintentar", enabled = !store.loading) { store.retryPlan() }
        }
    }
}

// ---------------------------------------------------------------- Inbox

@Composable
fun InboxScreen(store: Store) {
    var fixing by remember { mutableStateOf<Rejected?>(null) }
    var sheet by remember { mutableStateOf<Task?>(null) }
    val tasks = store.shown.inbox()
    Column(Modifier.fillMaxSize()) {
        Header("Inbox", when {
            store.today.isEmpty() -> null   // nothing was ever loaded: not the same as nothing there
            store.rejected.isNotEmpty() -> plural(store.rejected.size, "anotación sin guardar", "anotaciones sin guardar")
            tasks.isEmpty() -> "Todo tiene su día"
            else -> "${tasks.size} sin fecha"
        }, art = Place.Inbox.art.takeIf { tasks.isNotEmpty() || store.rejected.isNotEmpty() })
        Screen {
            // What the service did not accept stays here until it is corrected or discarded.
            store.rejected.forEach { r ->
                Card(color = C.dangerBg) {
                    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp)) {
                        Text("No se guardó", style = T.small, color = C.dangerInk)
                        Text(r.title, style = T.row, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Text(r.reason, style = T.second, color = C.dangerInk)
                    }
                    Row(Modifier.padding(horizontal = 8.dp).padding(bottom = 4.dp)) {
                        Quiet("Corregir") { fixing = r }
                        Quiet("Descartar", C.danger) { store.dropRejected(r) }
                    }
                }
                Gap()
            }
            if (tasks.isNotEmpty()) TaskCard(store, tasks) { sheet = it }
            else if (store.today.isNotEmpty() && store.rejected.isEmpty()) Empty(R.drawable.teki_vacio, "Nada pendiente de ordenar", "Lo que anotes sin fecha espera aquí.")
        }
    }
    sheet?.let { TaskSheet(store, it) { sheet = null } }
    fixing?.let { r -> TaskSheet(store, r.asTask(store.areas), wrong = r) { fixing = null } }
}

// --------------------------------------------------------------- Semana

/** Seven days in a list. The ones that passed in one line; today with its edge; the rest with up to three tasks. */
@Composable
fun WeekScreen(store: Store, shift: Int, onShift: (Int) -> Unit, onDay: (String) -> Unit) {
    if (store.today.isEmpty()) { Column { Header("Semana", art = Place.Semana.art); NothingYet(store) }; return }
    val today = LocalDate.parse(store.today)
    val monday = today.minusDays(today.dayOfWeek.value - 1L).plusWeeks(shift.toLong())
    val haptic = LocalHapticFeedback.current
    val far = with(androidx.compose.ui.platform.LocalDensity.current) { 56.dp.toPx() }
    val at = remember { androidx.compose.runtime.mutableIntStateOf(shift) }.also { it.intValue = shift }   // the gesture was made once: it reads the week of now
    fun go(by: Int) { onShift(at.intValue + by); haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    // What comes is already here. What was done in a week that passed has to be asked.
    LaunchedEffect(monday, store.savedAt) { if (shift < 0) store.loadWeek(monday.toString()) }
    Column(Modifier.fillMaxSize()) {
        Header("Semana", art = Place.Semana.art, under = {
            WeekBadge(shift)
            Text(shortRange(monday), Modifier.named(weekRange(monday)), style = T.second)
        }) {
            RoundButton(I.back, "Semana anterior") { go(-1) }
            GapW()
            RoundButton(I.next, "Semana siguiente") { go(1) }
        }
        // To the sides, from one week to another: it moves the way it goes, so it is never the same screen.
        androidx.compose.animation.AnimatedContent(shift, Modifier.weight(1f).pointerInput(Unit) {
            var x = 0f
            detectHorizontalDragGestures(onDragStart = { x = 0f }, onDragEnd = { if (x <= -far) go(1) else if (x >= far) go(-1) }) { _, by -> x += by }
        }, transitionSpec = {
            val way = if (targetState > initialState) 1 else -1
            (androidx.compose.animation.slideInHorizontally { it / 3 * way } + androidx.compose.animation.fadeIn()) togetherWith (androidx.compose.animation.slideOutHorizontally { -it / 3 * way } + androidx.compose.animation.fadeOut())
        }, label = "week") { at ->
        val monday = today.minusDays(today.dayOfWeek.value - 1L).plusWeeks(at.toLong())
        val week = store.weeks[monday.toString()]
        Screen {
            if (at != 0) { EdgeButton("Volver a esta semana", icon = I.undo, edge = false) { go(-shift) }; Gap() }
            if (week != null && week.done > 0) {
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text(plural(week.done, "tarea hecha", "tareas hechas") + (if (week.focusMin >= 1) " · ${durationText(week.focusMin)} de enfoque" else ""), style = T.row.copy(fontSize = 17.sp))
                        Gap(10.dp)
                        Row(Modifier.fillMaxWidth().height(12.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            week.doneByArea.forEach { (id, n) -> Box(Modifier.weight(n.toFloat()).fillMaxHeight().clip(CircleShape).background(tone(store.areaById(id)?.color).strong)) }
                        }
                        Gap(10.dp)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            week.doneByArea.forEach { (id, n) ->
                                val area = store.areaById(id)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Dot(tone(area?.color).strong); GapW(6.dp)
                                    Text("${area?.name ?: "Sin área"} $n", style = T.second)
                                }
                            }
                        }
                    }
                }
                Gap()
            }
            Card {
                (0L..6L).forEach { i ->
                    val day = monday.plusDays(i)
                    if (i > 0) Divider()
                    WeekDay(store, day, today, if (week == null) null else week.doneByDay[day.toString()] ?: 0) { onDay(day.toString()) }
                }
            }
        }
        }
    }
}

/** Which week is on screen: full for this one, gray for the ones that passed, only its edge for the ones to come. */
@Composable
private fun WeekBadge(shift: Int) {
    val shape = CircleShape
    val accent = Place.Semana.accent
    Box(Modifier.padding(vertical = 2.dp).clip(shape).background(if (shift == 0) accent else if (shift < 0) C.line else C.card)
        .then(if (shift > 0) Modifier.border(1.5.dp, accent, shape) else Modifier).padding(horizontal = 10.dp, vertical = 3.dp)) {
        Text(weekName(shift), style = T.small, fontWeight = FontWeight.Bold, color = if (shift == 0) Color.White else if (shift < 0) C.ink else accent, maxLines = 1)
    }
}

@Composable
private fun WeekDay(store: Store, day: LocalDate, today: LocalDate, done: Int?, onClick: () -> Unit) {
    val isToday = day == today
    val past = day.isBefore(today)
    val tasks = store.tasks.ofDay(day.toString())
    val edge = RoundedCornerShape(18.dp)
    Row(Modifier.fillMaxWidth().then(if (isToday) Modifier.padding(4.dp).border(2.dp, Place.Semana.accent, edge).clip(edge) else Modifier)
        .clickable(onClick = onClick).padding(horizontal = if (isToday) 8.dp else 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.width(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(if (isToday) "Hoy" else shortDay(day.toString()).substringBefore(' '), style = T.small, color = if (isToday) Place.Semana.accent else C.soft)
            Text("${day.dayOfMonth}", style = T.row.copy(fontSize = 20.sp, lineHeight = 24.sp), color = if (past) C.soft else C.ink)
        }
        GapW(12.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val shown = if (past) emptyList() else tasks.take(3)
            shown.forEach { t ->
                Row {
                    PriorityDot(t.priority, 10.dp, Modifier.offset(y = 6.dp).then(if (t.priority < 4) Modifier.named("Prioridad ${priorityName(t.priority).lowercase()}") else Modifier)); GapW(8.dp)
                    Text(t.title, Modifier.weight(1f), style = T.row.copy(fontSize = 15.sp, lineHeight = 21.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (t.startTime != null) { GapW(8.dp); Text(clock(t.startTime), if (store.isLate(t)) Modifier.named("${clock(t.startTime)}, ya pasó") else Modifier, style = T.second, color = if (store.isLate(t)) C.danger else C.soft) }
                }
            }
            val more = listOfNotNull(
                if (done != null && done > 0) plural(done, "hecha", "hechas") else null,
                if (past && tasks.isNotEmpty()) plural(tasks.size, "pendiente", "pendientes") else null,
                if (tasks.size > shown.size && !past) "${tasks.size - shown.size} más" else null,
                if (day == today.plusDays(1)) (if (store.tomorrowRest) "Descanso" else if (store.tomorrowConfirmed) "Listo" else if (tasks.isNotEmpty()) "Sin confirmar" else null) else null,
            )
            if (more.isNotEmpty()) Text(more.joinToString(" · "), style = T.second)
            else if (tasks.isEmpty()) Text(if (!past) "Libre" else if (done == null) "…" else "Nada", style = T.second)
        }
    }
}

@Composable
private fun Dot(color: Color, modifier: Modifier = Modifier) = Box(modifier.size(8.dp).clip(CircleShape).background(color))

@Composable
private fun RoundButton(icon: String, name: String, onClick: () -> Unit) =
    Box(Modifier.size(48.dp).clip(CircleShape).background(C.card).named(name).clickable(onClick = onClick), contentAlignment = Alignment.Center) { Icon(icon, C.ink) }

// --------------------------------------------------------------- Un día

@Composable
fun DayScreen(store: Store, day: String, onBack: () -> Unit) {
    val isToday = day == store.today
    val isTomorrow = day == store.tomorrow
    val past = store.today.isNotEmpty() && day < store.today
    var sheet by remember { mutableStateOf<Task?>(null) }
    var askRest by remember { mutableStateOf(false) }
    var picking by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable(day) { mutableStateOf("") }
    val tasks = store.shown.ofDay(day)
    val writing = LocalWriting.current
    val missing = if (store.tomorrowConfirmed) 0 else store.planMin - tasks.size
    LaunchedEffect(day, store.savedAt) { if (past) store.lookBack(day) }
    Column(Modifier.fillMaxSize()) {
        Header(dayName(day).replaceFirstChar { it.uppercase() }, if (isToday) "Hoy" else if (isTomorrow) "Mañana" + (if (writing && missing > 0) " · falta${if (missing == 1) "" else "n"} $missing" else "") else null, onBack)
        Box(Modifier.weight(1f)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 4.dp, bottom = 16.dp)) {
            if (tasks.isNotEmpty()) TaskCard(store, tasks, day = past) { sheet = it }
            else if (past) Text("Nada quedó pendiente.", Modifier.padding(start = 4.dp, top = 8.dp), style = T.second)
            else if (store.doneOf(day).isEmpty()) Empty(R.drawable.teki_libre, "Día libre", "Escribe abajo lo que quieras hacer.")
            DoneTasks(store, store.doneOf(day))
            if (!past) {
                Gap()
                EdgeButton("Escoger del Inbox", icon = I.inbox, edge = false) { picking = true }
            }
            if (isTomorrow && store.tomorrowConfirmed) {
                Gap(16.dp)
                Row(Modifier.padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(I.check, C.done); GapW()
                    Text(if (store.tomorrowRest) "Descanso confirmado" else "Mañana listo", style = T.row, color = C.doneInk)
                }
            }
        }
        // Here, and not over the buttons below: they are what comes next.
        Notice(store, Modifier.align(Alignment.BottomCenter))
        }
        // Below, fixed: the field writes straight into this day.
        if (!past) QuickAdd(store, if (isToday) "Para hoy" else "Para el ${dayName(day).substringBefore(' ')}", day, draft, { draft = it }) { new -> store.capture(new, seen = new.all { it.day == day }) }
        if (isTomorrow && !store.tomorrowConfirmed && !writing) Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 4.dp)) {
            ReadyButton(store)
            if (store.pendingPlan == null) Quiet("Mañana descanso", C.soft, Modifier.fillMaxWidth()) { askRest = true }
        }
    }
    sheet?.let { TaskSheet(store, it) { sheet = null } }
    if (picking) PickSheet(store, day) { picking = false }
    if (askRest) Confirm("¿Mañana descansas?", "Cuenta para la racha. Tus tareas se quedan donde están.", "Confirmar descanso", onClose = { askRest = false }) { store.tomorrowRests() }
}

// ---------------------------------------------------------------- Racha

/** "Última actualización, 9:42 pm": said whenever what is shown may be old. */
fun lastUpdate(store: Store): String? =
    if ((store.offline || store.fromCopy || store.oldCopyDay != null) && store.savedAt > 0)
        "Última actualización, " + java.time.Instant.ofEpochMilli(store.savedAt).atZone(java.time.ZoneId.systemDefault()).toLocalTime()
            .let { clockAt(it.hour * 60 + it.minute) }
    else null

@Composable
fun StreakScreen(store: Store, onPlan: () -> Unit) {
    val s = store.streak
    var inviting by remember { mutableStateOf(false) }
    var withCode by remember { mutableStateOf(false) }
    val has = s?.optBoolean("has_partner") == true
    val partnerName = s?.str("partner_name") ?: ""
    Column(Modifier.fillMaxSize()) {
        Header("Racha", lastUpdate(store) ?: if (s == null) null else if (has) "Tú y $partnerName" else "Todavía sin compañero", art = Place.Racha.art)
        if (s == null) { NothingYet(store); return@Column }
        val n = s.optInt("streak")
        val me = s.getJSONObject("me")
        val partner = s.optJSONObject("partner")
        val meDone = me.optBoolean("tomorrow_confirmed")
        val partnerDone = partner?.optBoolean("tomorrow_confirmed") == true
        val old = store.oldCopyDay != null   // data of another day: its "mañana" is not tomorrow
        val bothDone = !old && meDone && (!has || partnerDone)
        Screen {
            Card(big = true, color = C.streakBg) {
                Column(Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(I.flame, C.streakInk, 56.dp)
                        GapW(10.dp)
                        Rolling(n, T.big, C.streakInk)
                        GapW(14.dp)
                        Column {
                            Text((if (n == 1) "día" else "días") + (if (has) " juntos" else " planificando"), style = T.inner, color = C.streakInk)
                            if (!store.tomorrow.isEmpty() && !old) Text((if (bothDone) "Mañana listo · " else "Para mañana · ") + dayName(store.tomorrow),
                                style = T.row.copy(fontSize = 15.sp), color = C.streakInk)
                        }
                    }
                    // When it is done, it only says so: no rule, no deadline.
                    if (!bothDone) {
                        Gap(12.dp)
                        Text(if (has) "Sube cuando los dos confirman el plan de mañana." else "Con un compañero, sube cuando los dos confirman.",
                            style = T.second.copy(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold), color = C.streakInk)
                    }
                    val lives = s.optInt("lives", -1)   // someone alone has none
                    if (lives >= 0 && !old) {   // of an old copy, they may be of another month
                        val max = s.optInt("lives_max", 5)
                        Gap(16.dp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            repeat(max) { i -> Icon(I.heart, C.streakInk.copy(alpha = if (i < lives) 1f else 0.25f), 22.dp); GapW(4.dp) }
                            GapW(6.dp)
                            Text(livesText(lives, max), style = T.row.copy(fontSize = 15.sp), color = C.streakInk)
                        }
                    }
                    if (!old) nightText(s.str("night"))?.let { Gap(12.dp); Text(it, style = T.second.copy(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold), color = C.streakInk) }
                }
            }
            if (store.streakStale) {
                Gap(8.dp)
                Text("Plan confirmado. Falta actualizar la racha.", Modifier.padding(start = 4.dp), style = T.second)
            }
            Gap()
            if (has && !old) {
                PersonCard(store.name, "Tú", 1, when {
                    me.optBoolean("tomorrow_rest") -> "Mañana descanso"
                    meDone -> me.str("tomorrow_confirmed_at")?.let { "Confirmaste a las $it" } ?: "Confirmaste tu plan"
                    else -> "Pendiente · tienes hasta las 11:59 pm"
                }, meDone)
                Gap(8.dp)
                PersonCard(partnerName, partnerName, 2,
                    if (partnerDone) partner?.str("tomorrow_confirmed_at")?.let { "Confirmó a las $it" } ?: "Confirmó" else "Pendiente", partnerDone)
                Gap()
                if (old) Unit
                else if (!meDone) MainButton("Planificar mañana", icon = I.sunrise, onClick = onPlan)
                else if (!partnerDone) {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    EdgeButton("Avisarle a $partnerName", icon = I.share, edge = false) { runCatching { context.startActivity(Nudges.invite()) } }
                }
            } else if (!has) {
                MainButton("Invitar a alguien", icon = I.userPlus) { inviting = true }
                Gap(8.dp)
                EdgeButton("Tengo un código", icon = I.ticket, edge = false) { withCode = true }
            }

            val goal = s.optJSONObject("next_goal")
            val reached = s.optJSONArray("achievements").objects().map { it.getInt("days") }
            if (goal != null || reached.isNotEmpty()) {
                Gap(8.dp)
                Label("Logros")
                Card {
                    if (goal != null) GoalRow(I.flag, C.ink, "Próximo: ${goal.getInt("days")} días" + if (has) " juntos" else " seguidos",
                        goal.getInt("left").let { if (it == 1) "Falta 1 día" else "Faltan $it días" })
                    if (reached.isNotEmpty()) {
                        if (goal != null) Divider()
                        GoalRow(I.check, C.done, (if (has) "Ya lograron " else "Ya lograste ") + reachedDays(reached), "Mejor racha: ${s.optInt("best")} días")
                    }
                }
            }

            val days = s.optJSONArray("days").objects().filter { it.getString("status") != "pendiente" }
            if (days.isNotEmpty()) {
                // Only the ones that were: a day without a plan is not thrown at anyone.
                val planned = days.filter { it.getString("status") == "cumplida" }
                Gap(8.dp)
                Label(plannedDays(planned.size, days.size, has))
                if (planned.isNotEmpty()) Card {
                    planned.forEachIndexed { i, d ->
                        if (i > 0) Divider()
                        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(shortDay(d.getString("day")), Modifier.width(80.dp), style = T.row)
                            Text(listOfNotNull(d.str("me")?.let { "Tú $it" }, d.str("partner")?.let { "$partnerName $it" }).joinToString(" · ").ifEmpty { "Descanso" },
                                style = T.second.copy(fontSize = 15.sp), color = C.soft)
                        }
                    }
                }
            }
        }
    }
    if (inviting) InviteSheet(store) { inviting = false }
    if (withCode) CodeSheet(store) { withCode = false }
}

@Composable
private fun GoalRow(icon: String, color: Color, title: String, detail: String) {
    Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, color, 24.dp); GapW(14.dp)
        Column { Text(title, style = T.row); Text(detail, style = T.second) }
    }
}

@Composable
private fun PersonCard(name: String, label: String, letters: Int, text: String, done: Boolean) {
    Card {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(name, 44.dp, letters); GapW(14.dp)
            Column(Modifier.weight(1f)) {
                Text(label, style = T.row)
                Text(text, style = T.second, color = C.soft)   // the mark on the right says the state
            }
            StateMark(done)
        }
    }
}

// --------------------------------------------------------------- Perfil

@Composable
fun ProfileScreen(store: Store, missing: Int, onBack: () -> Unit, onConnect: () -> Unit, onHistory: () -> Unit) {
    var showDeleted by remember { mutableStateOf(false) }
    var areas by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val s = store.streak
    val has = s?.optBoolean("has_partner") == true
    var rename by remember { mutableStateOf(false) }
    var partnerSheet by remember { mutableStateOf(false) }
    var askLeave by remember { mutableStateOf(false) }
    var inviting by remember { mutableStateOf(false) }
    var withCode by remember { mutableStateOf(false) }
    var tones by remember { mutableStateOf(false) }
    var anti by remember { mutableStateOf(false) }
    var focusSet by remember { mutableStateOf(false) }
    var nudging by remember { mutableStateOf(false) }
    var leaving by remember { mutableStateOf(false) }
    var buttons by remember { mutableStateOf(false) }
    var morning by remember { mutableStateOf(false) }
    var morningAt by remember { mutableStateOf(Morning.minute(context)) }
    var alarmAt by remember { mutableStateOf(PlanAlarm.hour(context) to PlanAlarm.minute(context)) }
    Column(Modifier.fillMaxSize()) {
        Header("Perfil", onBack = onBack)
        Screen {
            Card {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Avatar(store.name, 56.dp); GapW(14.dp)
                    Column(Modifier.weight(1f)) {
                        Text(store.name, style = T.row.copy(fontSize = 18.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(store.api.email, style = T.second, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Box(Modifier.size(48.dp).clip(CircleShape).background(C.bg).named("Cambiar tu nombre").clickable { rename = true }, contentAlignment = Alignment.Center) {
                        Icon(I.pencil, C.ink, 22.dp)
                    }
                }
            }
            Gap()
            Card {
                SettingRow(I.check, "Historial", onClick = onHistory)
                Divider()
                SettingRow(I.trash, "Eliminadas") { showDeleted = true }
            }
            Gap()
            Card {
                SettingRow(I.tag, "Áreas", store.areas.size.takeIf { it > 0 }?.toString()) { areas = true }
                Divider()
                SettingRow(I.link, "Conectar con Claude", onClick = onConnect)
                Divider()
                SettingRow(I.users, "Racha con", if (has) s?.str("partner_name") else "Sin compañero") { partnerSheet = true }
            }
            Gap()
            Card {
                SettingRow(I.key, "Permisos de las alarmas", if (missing == 0) "Listos" else if (missing == 1) "Falta 1" else "Faltan $missing") { store.setupOpen = true }
                Divider()
                SettingRow(I.bell, "Sonido de los avisos", Tones.chosen(context).label) { tones = true }
                Divider()
                SettingRow(I.sun, "Alarma para empezar", morningAt?.let { clockAt(it) } ?: "Apagada") { morning = true }
                Divider()
                SettingRow(I.alarm, "Alarma para planificar", clockAt(alarmAt.first * 60 + alarmAt.second)) {
                    android.app.TimePickerDialog(context, { _, h, m -> PlanAlarm.setTime(context, h, m); alarmAt = h to m },
                        alarmAt.first, alarmAt.second, false).show()
                }
                val problem = PlanAlarm.problem(context)
                if (problem != null) {
                    Text(problem.text + " Toca para arreglarlo.", Modifier.fillMaxWidth().clickable { runCatching { context.startActivity(problem.fix) } }
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp), style = T.second, color = C.danger)
                } else {
                    Text("Suena solo si mañana no está confirmado.", Modifier.padding(start = 66.dp, end = 16.dp, bottom = 14.dp), style = T.small)
                }
            }
            Gap()
            Card {
                SettingRow(I.flame, "Avisos de la racha", if (Nudges.on(context)) "Activados" else "Apagados") { nudging = true }
            }
            Gap()
            Card {
                SettingRow(I.target, "Enfoque", Focusing.lengths(context).let { "${it.first} / ${it.second}" } + " · " + Phrases.voice(context).label) { focusSet = true }
                Divider()
                SettingRow(I.flame, "Tu antivisión", if (store.antivision.isBlank()) "Sin escribir" else null) { anti = true }
                if (android.os.Build.VERSION.SDK_INT >= 30) { Divider(); SettingRow(I.plus, "Anotar con los botones") { buttons = true } }
            }
            Gap()
            Card { SettingRow(I.logout, "Cerrar sesión", color = C.danger) { leaving = true } }
        }
    }
    if (areas) AreasSheet(store) { areas = false }
    if (showDeleted) DeletedSheet(store) { showDeleted = false }
    if (tones) TonesSheet { tones = false }
    if (morning) MorningSheet(store) { morning = false; morningAt = Morning.minute(context) }
    if (focusSet) FocusSheet { focusSet = false }
    if (nudging) NudgeSheet { nudging = false }
    if (leaving) Confirm("¿Cerrar sesión?", "Tus alarmas dejan de sonar en este teléfono hasta que entres otra vez.", "Cerrar sesión", danger = true, onClose = { leaving = false }) { store.signOut() }
    if (buttons) ButtonsSheet { buttons = false }
    if (anti) AntivisionSheet(store) { anti = false }
    if (rename) RenameSheet(store.name, "Tu nombre", { rename = false }) { store.saveName(it); rename = false }
    if (partnerSheet) {
        if (has) PartnerSheet(store, onClose = { partnerSheet = false }) { partnerSheet = false; askLeave = true }
        else NoPartnerSheet(onClose = { partnerSheet = false }, onInvite = { partnerSheet = false; inviting = true }, onCode = { partnerSheet = false; withCode = true })
    }
    if (inviting) InviteSheet(store) { inviting = false }
    if (withCode) CodeSheet(store) { withCode = false }
    if (askLeave) Confirm("¿Salir de la racha?", "Se pierde la racha de ${plural(s?.optInt("streak") ?: 0, "día", "días")} para los dos.", "Salir de la racha",
        danger = true, onClose = { askLeave = false }) { store.leaveDuo() }
}

/** The address of the connector and the key, seen once. */
@Composable
fun ConnectScreen(store: Store, onBack: () -> Unit) {
    val context = LocalContext.current
    var askKey by remember { mutableStateOf(false) }
    // The key is seen once: leaving this screen forgets it. Turning the phone is not leaving.
    DisposableEffect(Unit) { onDispose { if ((context as? android.app.Activity)?.isChangingConfigurations != true) store.connectorKey = null } }
    val key = store.connectorKey
    Column(Modifier.fillMaxSize()) {
        Header("Conectar con Claude", "Para que Claude maneje tus tareas", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Text("En Claude, agrega un conector propio con esta dirección y tu clave.", Modifier.padding(start = 4.dp, end = 4.dp, top = 12.dp), style = T.second.copy(fontSize = 16.sp, lineHeight = 22.sp))
            Label("Dirección", color = C.ink)
            CopyCard(store.api.connectorUrl) { copyText(context, store.api.connectorUrl, store) }
            Label("Tu clave", color = C.ink)
            if (key != null) {
                CopyCard(if (key.length > 20) key.take(12) + "…" + key.takeLast(4) else key, code = true) { copyText(context, key, store) }
                Gap()
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(C.streakBg).padding(16.dp)) {
                    Icon(I.key, C.streakInk, 24.dp); GapW(12.dp)
                    Text("Solo se ve ahora. Guárdala en Claude. Si la pierdes, crea otra.", style = T.row.copy(fontWeight = FontWeight.SemiBold), color = C.streakInk)
                }
            } else {
                Card { Text("Por seguridad, la clave se ve una sola vez, al crearla.", Modifier.padding(16.dp), style = T.second) }
            }
        }
        Column(Modifier.padding(16.dp)) {
            if (key != null) {
                MainButton("Listo", icon = I.check, onClick = onBack)
                Quiet("Crear otra clave", C.danger, Modifier.fillMaxWidth()) { askKey = true }
                Text("Crear otra anula esta. Claude dejará de entrar hasta que pegues la nueva.", Modifier.fillMaxWidth(), style = T.second, textAlign = TextAlign.Center)
            } else {
                MainButton("Crear mi clave", icon = I.key, enabled = !store.loading) { askKey = true }
            }
        }
    }
    if (askKey) Confirm(if (key != null) "Crear otra clave" else "Crear mi clave", "Si ya tenías una clave, deja de funcionar. Claude dejará de entrar hasta que pegues la nueva.",
        "Crear clave", onClose = { askKey = false }) { store.createKey() }
}

@Composable
private fun CopyCard(text: String, code: Boolean = false, onCopy: () -> Unit) {
    Card {
        Row(Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text, Modifier.weight(1f), style = if (code) T.code.copy(fontSize = 16.sp) else T.row.copy(fontWeight = FontWeight.SemiBold))
            GapW(8.dp)
            Chip("Copiar", icon = I.copy, onClick = onCopy)
        }
    }
}
