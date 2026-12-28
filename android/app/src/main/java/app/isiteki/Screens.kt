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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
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
 * is known of it. Touching the text opens it whole. `day`: say the date too.
 */
@Composable
fun TaskRow(store: Store, task: Task, day: Boolean = false, big: Boolean = false, onOpen: (Task) -> Unit) {
    val leaving = task.id in store.leaving
    // Ticked: it is seen done for a moment, and then the row folds.
    androidx.compose.animation.AnimatedVisibility(!leaving, enter = androidx.compose.animation.EnterTransition.None,
        exit = androidx.compose.animation.shrinkVertically(androidx.compose.animation.core.tween(220, 260)) + androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(180, 240))) {
        TaskLine(store, if (leaving) task.copy(done = true) else task, day, big, onOpen)
    }
}

@Composable
private fun TaskLine(store: Store, task: Task, day: Boolean, big: Boolean, onOpen: (Task) -> Unit) {
    val haptic = LocalHapticFeedback.current
    var hold by remember { mutableStateOf(false) }
    Row(Modifier.padding(start = 6.dp, end = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        fun unsent() { store.notice = if (store.offline) "Todavía no se envía. Podrás cambiarla al volver la conexión." else "Se está guardando. Prueba en un segundo." }
        Checkbox(task.priority, task.done, (if (task.done) "Devolver a pendientes: " else "Marcar como hecha: ") + task.title) {
            if (task.waiting) unsent() else { haptic.performHapticFeedback(HapticFeedbackType.LongPress); store.complete(task, !task.done) }
        }
        Column(Modifier.weight(1f).tap(onHold = { if (task.waiting) unsent() else if (!task.done) hold = true }) { if (task.waiting) unsent() else if (!task.done) onOpen(task) }.padding(start = 4.dp, top = 12.dp, bottom = 12.dp)) {
            Text(task.title, style = if (big) T.inner.copy(fontSize = 22.sp, lineHeight = 28.sp) else T.row, color = if (task.done) C.soft else C.ink, textDecoration = if (task.done) TextDecoration.LineThrough else null, maxLines = 3, overflow = TextOverflow.Ellipsis)
            val area = store.areaOf(task)
            val facts = listOfNotNull(
                if (task.waiting && store.offline) "Por enviar" else null,
                if (day) task.day?.let { dayLabel(it, store.clockToday) } else null,
                task.startTime?.let { clock(it) },
                task.durationMin?.let { durationText(it) },
            ).joinToString(" · ")
            if (!task.done && (facts.isNotEmpty() || area != null)) FlowRow(itemVerticalAlignment = Alignment.CenterVertically) {
                if (facts.isNotEmpty()) Text(facts, style = T.small)
                if (task.rings) { GapW(4.dp); Icon(I.alarm, C.soft, 16.dp, Modifier.named("Con alarma")) }
                if (area != null) {
                    if (facts.isNotEmpty()) Text(" · ", style = T.small)
                    Icon(I.area(area.icon), tone(area.color).text, 15.dp); GapW(4.dp)
                    Text(area.name, style = T.small, color = tone(area.color).text)
                }
            }
        }
        if (task.priority < 4 && !task.done) { GapW(8.dp); Text("P${task.priority}", Modifier.named("Prioridad ${task.priority}"), style = T.small, color = priorityColor(task.priority), fontWeight = FontWeight.Bold) }
    }
    if (hold) HoldSheet(store, task) { hold = false }
}

@Composable
fun TaskCard(store: Store, tasks: List<Task>, day: Boolean = false, onOpen: (Task) -> Unit) = Card {
    tasks.forEachIndexed { i, t -> key(t.id) { if (i > 0) Divider(); TaskRow(store, t, day, onOpen = onOpen) } }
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
private fun NothingYet(store: Store) {
    if (store.offline && !store.loading)
        Text("Se verá al volver la conexión. Lo que anotes se guarda en este teléfono.", Modifier.fillMaxWidth().padding(24.dp), style = T.second, textAlign = TextAlign.Center)
}

// ------------------------------------------------------------------ Hoy

@Composable
fun TodayScreen(store: Store, onStreak: () -> Unit, onProfile: () -> Unit) {
    var sheet by remember { mutableStateOf<Task?>(null) }
    val today = store.today
    Column(Modifier.fillMaxSize()) {
        // A copy of another day is never shown under the word "Hoy".
        val doneToday = store.tasks.doneOf(today).size
        val allToday = doneToday + store.tasks.ofDay(today).size
        Header(if (store.oldCopyDay != null) "Última copia" else "Hoy", today.ifEmpty { null }?.let { longDate(it) + if (doneToday > 0) " · $doneToday de $allToday" else "" }) {
            Row(Modifier.height(48.dp).clip(RoundedCornerShape(24.dp)).background(C.streakBg).clickable(onClick = onStreak).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(I.flame, C.streakInk, 22.dp)
                GapW(6.dp)
                Text("${store.streak?.optInt("streak") ?: 0}", style = T.row.copy(fontSize = 18.sp), color = C.streakInk)
            }
            GapW()
            Avatar(store.name, 48.dp, modifier = Modifier.clip(CircleShape).named("Perfil").clickable(onClick = onProfile))
        }
        if (today.isEmpty()) { NothingYet(store); return@Column }
        // One thing first. Of today, or if today is empty, of what was left behind.
        val first = if (store.oldCopyDay != null) null else (store.shown.ofDay(today).firstOrNull() ?: store.shown.overdue(today).firstOrNull())
        val late = store.shown.overdue(today).filter { it.id != first?.id }
        val now = store.shown.ofDay(today).filter { it.id != first?.id }
        val done = store.doneOf(today)
        Screen {
            if (first != null) { FirstCard(store, first) { sheet = it }; if (late.isEmpty() && now.isNotEmpty()) Label("Después") }
            if (late.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { Label("De días anteriores", Modifier.padding(top = 0.dp)) }
                    Quiet("Pasar todo a hoy") { store.toDay(late, today) }
                }
                TaskCard(store, late, day = true) { sheet = it }
                if (now.isNotEmpty()) Label("Para hoy")
            }
            when {
                now.isNotEmpty() -> TaskCard(store, now) { sheet = it }
                late.isNotEmpty() || first != null -> {}
                done.isNotEmpty() -> Card(big = true, color = C.doneBg) {
                    Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(48.dp).clip(CircleShape).background(C.done), contentAlignment = Alignment.Center) { Icon(I.check, Color.White, 28.dp) }
                        GapW(16.dp)
                        Column {
                            Text("Listo por hoy", style = T.first, color = C.doneInk)
                            Text(plural(done.size, "tarea hecha", "tareas hechas"), style = T.second, color = C.doneInk)
                        }
                    }
                }
                else -> Card(big = true) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Nada para hoy", style = T.first)
                        Gap(4.dp)
                        Text("Escríbelo abajo. También con hora: \"Llamar al banco 3pm\".", style = T.second.copy(fontSize = 16.sp, lineHeight = 22.sp))
                    }
                }
            }
            DoneTasks(store, done)
        }
    }
    sheet?.let { TaskSheet(store, it) { sheet = null } }
}

/** Where to begin. On a heavy day this is all there is to look at. */
@Composable
private fun FirstCard(store: Store, task: Task, onOpen: (Task) -> Unit) {
    val context = LocalContext.current
    val hour by produceState(store.minutesNow() / 60) { while (true) { delay(30_000); value = store.minutesNow() / 60 } }
    // Only in doubt: late, and nothing done. All day long it would stop being seen.
    val push = if (hour >= 15 && store.doneOf(store.today).isEmpty() && store.focusToday == 0) pushFor(context, store, Moment.Start, LocalDate.parse(store.today).toEpochDay()) else null
    Card(big = true) {
        Text("Lo primero", Modifier.padding(start = 20.dp, top = 16.dp), style = T.small)
        key(task.id) { TaskRow(store, task, day = task.day != store.today, big = true, onOpen = onOpen) }
        if (push != null) Text(push, Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp), style = T.row.copy(fontWeight = FontWeight.SemiBold), color = C.streakInk)
        if (Focusing.now == null && !task.waiting) Row(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), horizontalArrangement = rowArrangement) {
            MainButton("Empezar", icon = I.play, modifier = Modifier.weight(1.4f)) { Focusing.start(context, task.id, task.title); Focusing.open() }
            EdgeButton("Solo 5 min", modifier = Modifier.weight(1f)) { Focusing.start(context, task.id, task.title, small = true); Focusing.open() }
        }
    }
}

/** What to say in a moment of doubt: the person's own words first. Null: they want no phrases. */
fun pushFor(c: android.content.Context, store: Store, moment: Moment, seed: Long): String? =
    if (Phrases.voice(c) == Voice.Nada) null else if (store.antivision.isNotBlank()) "Tú lo escribiste: \"${store.antivision}\"" else Phrases.of(c, moment, seed)

/** "Mañana listo", and what it says while the answer is in doubt: never "listo" without the service. */
@Composable
private fun ReadyButton(store: Store) {
    val pending = store.pendingPlan
    val enough = store.tasks.ofDay(store.tomorrow).count { !it.waiting } >= 2
    when {
        pending == null -> MainButton("Mañana listo", enabled = enough, icon = I.check, whyOff = { store.notice = "Con 2 tareas para mañana ya puedes dejarlo listo." }) { store.tomorrowReady() }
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
    var showDeleted by remember { mutableStateOf(false) }
    val tasks = store.shown.inbox()
    Column(Modifier.fillMaxSize()) {
        Header("Inbox", when {
            store.today.isEmpty() -> null   // nothing was ever loaded: not the same as nothing there
            store.rejected.isNotEmpty() -> plural(store.rejected.size, "anotación sin guardar", "anotaciones sin guardar")
            tasks.isEmpty() -> "Todo tiene su día"
            else -> "${tasks.size} sin fecha"
        })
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
            Gap(4.dp)
            Quiet("Ver eliminadas", C.soft) { showDeleted = true }
        }
    }
    sheet?.let { TaskSheet(store, it) { sheet = null } }
    if (showDeleted) DeletedSheet(store) { showDeleted = false }
    fixing?.let { r -> RenameSheet(r.title, "Corregir", onClose = { fixing = null }) { if (store.fixRejected(r, it)) fixing = null } }
}

// --------------------------------------------------------------- Semana

/** Seven days in a list. The ones that passed in one line; today with its edge; the rest with up to three tasks. */
@Composable
fun WeekScreen(store: Store, onDay: (String) -> Unit) {
    var shift by rememberSaveable { mutableStateOf(0) }
    if (store.today.isEmpty()) { Column { Header("Semana"); NothingYet(store) }; return }
    val today = LocalDate.parse(store.today)
    val monday = today.minusDays(today.dayOfWeek.value - 1L).plusWeeks(shift.toLong())
    val week = store.weeks[monday.toString()]
    // What comes is already here. What was done in a week that passed has to be asked.
    LaunchedEffect(monday, store.savedAt) { if (shift < 0) store.loadWeek(monday.toString()) }
    Column(Modifier.fillMaxSize()) {
        Header("Semana", weekRange(monday)) {
            RoundButton(I.back, "Semana anterior") { shift-- }
            GapW()
            RoundButton(I.next, "Semana siguiente") { shift++ }
        }
        Screen {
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
            if (shift != 0) { Gap(4.dp); Quiet("Volver a esta semana", C.soft, Modifier.fillMaxWidth()) { shift = 0 } }
        }
    }
}

@Composable
private fun WeekDay(store: Store, day: LocalDate, today: LocalDate, done: Int?, onClick: () -> Unit) {
    val isToday = day == today
    val past = day.isBefore(today)
    val tasks = store.tasks.ofDay(day.toString())
    val edge = RoundedCornerShape(18.dp)
    Row(Modifier.fillMaxWidth().then(if (isToday) Modifier.padding(4.dp).border(2.dp, C.ink, edge).clip(edge) else Modifier)
        .clickable(onClick = onClick).padding(horizontal = if (isToday) 8.dp else 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.width(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(if (isToday) "Hoy" else shortDay(day.toString()).substringBefore(' '), style = T.small, color = if (isToday) C.ink else C.soft)
            Text("${day.dayOfMonth}", style = T.row.copy(fontSize = 20.sp, lineHeight = 24.sp))
        }
        GapW(12.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val shown = if (past) emptyList() else tasks.take(3)
            shown.forEach { t ->
                Row {
                    Dot(tone(store.areaOf(t)?.color).strong, Modifier.padding(top = 7.dp)); GapW(8.dp)
                    Text(t.title, Modifier.weight(1f), style = T.row.copy(fontSize = 15.sp, lineHeight = 21.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (t.startTime != null) { GapW(8.dp); Text(clock(t.startTime), style = T.second) }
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
    var showAll by remember { mutableStateOf(false) }
    var draft by rememberSaveable(day) { mutableStateOf("") }
    val tasks = store.shown.ofDay(day)
    LaunchedEffect(day, store.savedAt) { if (past) store.lookBack(day) }
    Column(Modifier.fillMaxSize()) {
        Header(dayName(day).replaceFirstChar { it.uppercase() }, if (isToday) "Hoy" else if (isTomorrow) "Mañana" else null, onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 4.dp, bottom = 16.dp)) {
            if (tasks.isNotEmpty()) TaskCard(store, tasks) { sheet = it }
            else Text(if (past) "Nada quedó pendiente." else "Libre. Nada anotado para este día.", Modifier.padding(start = 4.dp, top = 8.dp), style = T.second)
            DoneTasks(store, store.doneOf(day))
            if (isTomorrow && !store.tomorrowConfirmed) {
                // What could go to tomorrow: what is pending until today, and the Inbox.
                val others = store.tasks.let { it.overdue(store.today) + it.ofDay(store.today) + it.inbox() }.filter { !it.waiting }
                if (others.isNotEmpty()) {
                    Label("¿Algo de esto va mañana?")
                    val shown = if (showAll) others else others.take(5)
                    Card {
                        shown.forEachIndexed { i, t ->
                            key(t.id) {
                                if (i > 0) Divider()
                                Row(Modifier.padding(start = 16.dp, end = 10.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f).tap { sheet = t }) {
                                        Text(t.title, style = T.row, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Text(listOfNotNull(if (t.priority < 4) "P${t.priority}" else null, t.day?.let { dayLabel(it, store.clockToday) } ?: "Inbox").joinToString(" · "), style = T.small)
                                    }
                                    GapW(8.dp)
                                    Chip("Mañana", icon = I.plus) { store.toDay(listOf(t), day) }
                                }
                            }
                        }
                    }
                    if (others.size > shown.size) Unfold("Ver ${others.size - shown.size} más", false) { showAll = true }
                }
            }
            if (isTomorrow && store.tomorrowConfirmed) {
                Gap(16.dp)
                Row(Modifier.padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(I.check, C.done); GapW()
                    Text(if (store.tomorrowRest) "Descanso confirmado" else "Mañana listo", style = T.row, color = C.doneInk)
                }
            }
        }
        // Below, fixed: the field writes straight into this day.
        if (!past) QuickAdd(store, if (isToday) "Para hoy" else "Para el ${dayName(day).substringBefore(' ')}", day, draft, { draft = it }) { store.capture(it) }
        if (isTomorrow && !store.tomorrowConfirmed) Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 4.dp)) {
            ReadyButton(store)
            if (store.pendingPlan == null) Quiet("Mañana descanso", C.soft, Modifier.fillMaxWidth()) { askRest = true }
        }
    }
    sheet?.let { TaskSheet(store, it) { sheet = null } }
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
        Header("Racha", lastUpdate(store) ?: if (s == null) null else if (has) "Tú y $partnerName" else "Todavía sin compañero")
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
                        Text("$n", style = T.big)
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
                else if (!partnerDone) Text("Tu plan está listo. Falta $partnerName.", Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    style = T.second.copy(fontSize = 16.sp), textAlign = TextAlign.Center)
            } else if (!has) {
                MainButton("Invitar a alguien", icon = I.userPlus) { inviting = true }
                Gap(8.dp)
                EdgeButton("Tengo un código", icon = I.ticket, edge = false) { withCode = true }
            }

            val days = s.optJSONArray("days").objects().filter { it.getString("status") != "pendiente" }
            if (days.isNotEmpty()) {
                Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.Bottom) {
                    Box(Modifier.weight(1f)) { Label("Días planificados") }
                    if (has) Text("Confirmado la noche antes", Modifier.padding(bottom = 8.dp, end = 4.dp), style = T.small)
                }
                Card {
                    days.forEachIndexed { i, d ->
                        if (i > 0) Divider()
                        val reset = d.getString("status") == "reiniciada"
                        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(shortDay(d.getString("day")), Modifier.width(80.dp), style = T.row)
                            Text(if (reset) "Se reinició: faltó un plan"
                                 else listOfNotNull(d.str("me")?.let { "Tú $it" }, d.str("partner")?.let { "$partnerName $it" }).joinToString(" · ").ifEmpty { "Descanso" },
                                style = T.second.copy(fontSize = 15.sp), color = if (reset) C.danger else C.soft)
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
fun ProfileScreen(store: Store, onBack: () -> Unit, onConnect: () -> Unit) {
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
    var leaving by remember { mutableStateOf(false) }
    var buttons by remember { mutableStateOf(false) }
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
                SettingRow(I.link, "Conectar con Claude", onClick = onConnect)
                Divider()
                SettingRow(I.users, "Racha con", if (has) s?.str("partner_name") else "Sin compañero") { partnerSheet = true }
            }
            Gap()
            Card {
                SettingRow(I.bell, "Sonido de los avisos", Tones.chosen(context).label) { tones = true }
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
                SettingRow(I.target, "Enfoque", Focusing.lengths(context).let { "${it.first} / ${it.second}" } + " · " + Phrases.voice(context).label) { focusSet = true }
                Divider()
                SettingRow(I.flame, "Tu antivisión", if (store.antivision.isBlank()) "Sin escribir" else null) { anti = true }
                if (android.os.Build.VERSION.SDK_INT >= 30) { Divider(); SettingRow(I.plus, "Anotar con los botones") { buttons = true } }
            }
            Gap()
            Card { SettingRow(I.logout, "Cerrar sesión", color = C.danger) { leaving = true } }
        }
    }
    if (tones) TonesSheet { tones = false }
    if (focusSet) FocusSheet { focusSet = false }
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
