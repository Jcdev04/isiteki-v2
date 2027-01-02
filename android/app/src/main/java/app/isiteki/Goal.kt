package app.isiteki

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDate

// How the day goes, and the three places where the person chooses: what to
// focus on, what goes to a day, and what was already done.

/** A number that rolls up when it grows. Still the first time it is seen. */
@Composable
fun Rolling(n: Int, style: TextStyle, color: Color) =
    AnimatedContent(n, transitionSpec = {
        val up = if (targetState > initialState) 1 else -1
        (slideInVertically(tween(300)) { it * up } + fadeIn(tween(300))) togetherWith (slideOutVertically(tween(300)) { -it * up } + fadeOut(tween(200)))
    }, label = "number") { Text("$it", style = style, color = color) }

/** One circle for each one of the goal, a line that says how it goes, and the way to begin. Nothing is chosen for the person. `slim`: without the phrase for the doubt, over the calendar or beside the task the morning points at. */
@Composable
fun GoalCard(store: Store, p: Progress, slim: Boolean, onWin: () -> Unit, onPlan: () -> Unit, onFocus: () -> Unit) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val won = p.won
    val hour by produceState(store.minutesNow() / 60) { while (true) { delay(30_000); value = store.minutesNow() / 60 } }
    // Only in doubt: late, and nothing done. All day long it would stop being seen.
    val push = if (!slim && hour >= 15 && p.done + p.apart == 0 && store.focusToday == 0) pushFor(context, store, Moment.Start, LocalDate.parse(store.today).toEpochDay()) else null
    // The last one beats, and there is a party. Once a day, the first time it is seen.
    val beat = remember { Animatable(1f) }
    LaunchedEffect(won, store.today) {
        if (won && p.done > 0 && store.firstWin()) { delay(150); onWin(); haptic.performHapticFeedback(HapticFeedbackType.LongPress); beat.animateTo(1.18f, tween(160)); beat.animateTo(1f, tween(240)) }
    }
    val ink = if (won) C.doneInk else C.ink
    Card(big = true, color = animateColorAsState(if (won) C.doneBg else C.card, tween(250), label = "goal").value) {
        // What still waits to be sent has no id to focus on yet.
        val some = store.tasks.let { it.ofDay(store.today) + it.overdue(store.today) }.any { !it.waiting }
        Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 16.dp, end = 10.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.scale(beat.value).named("${minOf(p.done, p.of)} de ${p.of} de tu meta"), horizontalArrangement = Arrangement.spacedBy(5.dp)) { repeat(p.of) { Dot(it < p.done) } }
            GapW(12.dp)
            Column(Modifier.weight(1f)) {
                Text(goalTitle(p, store.focusToday), style = T.row, color = ink, maxLines = 3)
                goalDetail(p)?.let { Text(it, style = T.second, color = if (won) C.doneInk else C.soft) }
            }
            // Who kept their word is not asked for more.
            if (some && !(won && p.planned) && Focusing.now == null) {
                val words = androidx.compose.ui.platform.LocalDensity.current.fontScale <= 1.15f   // with big letters the room is for how the day goes
                GapW()
                Row(Modifier.heightIn(min = 48.dp).clip(CircleShape).background(C.ink).named("Enfocar").clickable(onClick = onFocus).padding(start = 14.dp, end = if (words) 18.dp else 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(I.play, Color.White, if (words) 18.dp else 20.dp)
                    if (words) GapW(6.dp)
                    if (words) Text("Enfocar", style = T.second, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                }
            }
        }
        if (push != null) Text(push, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp), style = T.second.copy(fontWeight = FontWeight.SemiBold), color = C.streakInk, maxLines = 3)
        // What is left of a good day, only once it is one.
        if ((won || p.closed) && !store.tomorrowConfirmed) Box(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) { EdgeButton("Preparar mañana", icon = I.sunrise, edge = false, onClick = onPlan) }
    }
}

@Composable
private fun Dot(full: Boolean) {
    val size by animateFloatAsState(if (full) 1f else 0f, tween(200), label = "dot")
    Box(Modifier.size(20.dp).border(2.5.dp, if (full) C.done else C.line, CircleShape), contentAlignment = Alignment.Center) {
        Box(Modifier.size(20.dp).scale(size).clip(CircleShape).background(C.done), contentAlignment = Alignment.Center) { Icon(I.check, Color.White, 13.dp) }
    }
}

/**
 * What to work on. Nothing comes marked: the person touches one and it
 * begins. `first`: a task already said, because its hour just came or because
 * the person chose it (`byHand`).
 */
@Composable
fun FocusPicker(store: Store, first: Task? = null, byHand: Boolean = false, onClose: () -> Unit) {
    val context = LocalContext.current
    var one by remember(first?.id) { mutableStateOf(first) }   // another alarm answered with this open: that one
    var how by remember { mutableStateOf(How.Parts) }
    var timed by remember { mutableStateOf<Task?>(null) }
    fun start(t: Task, small: Boolean) { onClose(); Focusing.start(context, t.id, t.title, small); Focusing.open() }
    val task = one
    val counted = timed
    if (counted != null) TimerSheet(counted, onClose)
    else if (task != null) Sheet(task.title, Focusing.now?.takeIf { it.taskId != task.id }?.let { "Estás en \"${it.title}\". Su tiempo se guarda y cambias a esta." } ?: if (byHand) "¿Cuánto tiempo?" else "Es la hora. ¿Empiezas?", onClose = onClose) {
        MainButton("Empezar ${Focusing.lengths(context).first} min", icon = I.play) { start(task, false) }
        Gap(8.dp)
        Row(horizontalArrangement = rowArrangement) {
            EdgeButton("Solo ${FocusRules.SMALL} min", modifier = Modifier.weight(1f)) { start(task, true) }
            EdgeButton("Elegir tiempo", modifier = Modifier.weight(1f)) { timed = task }
        }
        if (!byHand) Quiet("Otra tarea", C.soft, Modifier.fillMaxWidth()) { one = null }
    } else Sheet("¿En qué vas a trabajar?", if (how == How.Timer) "Toca una y di cuánto tiempo." else "Toca una y empieza el tiempo.", onClose = onClose) {
        Row(horizontalArrangement = rowArrangement) {
            listOf(How.Parts to "${Focusing.lengths(context).first} min", How.Small to "Solo ${FocusRules.SMALL} min", How.Timer to "Elegir tiempo").forEach { (value, text) -> Chip(text, how == value, Modifier.weight(if (value == How.Timer) 1.3f else 1f), pad = 6.dp) { how = value } }
        }
        Gap()
        val today = store.today
        val list = (store.tasks.chosenOf(today) + store.tasks.ofDay(today).filter { !it.chosen }.ordered(store.view) + store.tasks.overdue(today)).filter { !it.waiting }
        list.forEachIndexed { i, t ->
            if (i > 0) Divider()
            Row(Modifier.fillMaxWidth().clickable { if (how == How.Timer) timed = t else start(t, how == How.Small) }.heightIn(min = 56.dp).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(I.play, C.soft, 20.dp); GapW(12.dp)
                TaskWords(store, t, Modifier.weight(1f), if (t.day == today) null else dayLabel(t.day!!, store.clockToday))
            }
        }
    }
}

private enum class How { Parts, Small, Timer }

/** How long that activity takes, counted down in one go. It comes with the time it has, and one touch begins. */
@Composable
fun TimerSheet(task: Task, onClose: () -> Unit) {
    val context = LocalContext.current
    var min by rememberSaveable(task.id) { mutableStateOf(Focusing.timerFor(context, task.title, task.durationMin)) }
    Sheet(task.title, "De corrido, sin descansos. Suena al terminar.", onClose = onClose) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Chip("− 5", modifier = Modifier.named("5 minutos menos"), enabled = min > 5) { min = maxOf(5, min - 5) }
            Text(durationText(min), Modifier.weight(1f), style = T.first, textAlign = TextAlign.Center)
            Chip("+ 5", modifier = Modifier.named("5 minutos más"), enabled = min < FocusRules.LONGEST) { min = minOf(FocusRules.LONGEST, min + 5) }
        }
        Gap()
        listOf(listOf(15, 30, 45), listOf(60, 90, 120)).forEach { row ->
            Row(Modifier.padding(bottom = 8.dp), horizontalArrangement = rowArrangement) { row.forEach { m -> Chip(durationText(m), selected = m == min, modifier = Modifier.weight(1f)) { min = m } } }
        }
        Gap()
        MainButton("Empezar ${durationText(min)}", icon = I.play) { onClose(); Focusing.start(context, task.id, task.title, timer = min); Focusing.open() }
    }
}

@Composable
private fun TaskWords(store: Store, t: Task, modifier: Modifier, where: String?) = Column(modifier) {
    Text(t.title, style = T.row, maxLines = 2, overflow = TextOverflow.Ellipsis)
    val facts = listOfNotNull(where, t.startTime?.let { clock(it) }, store.areaOf(t)?.name, store.workedOn(t.id).takeIf { it >= 1 }?.let { "llevas ${durationText(it)}" }).joinToString(" · ")
    if (facts.isNotEmpty()) Text(facts, style = T.small)
}

/** What could go to that day: the Inbox first, and what is still pending until today. Several at once. */
@Composable
fun PickSheet(store: Store, day: String, onClose: () -> Unit) {
    val context = LocalContext.current
    val today = store.clockToday
    var picked by rememberSaveable { mutableStateOf(setOf<String>()) }
    val inbox = store.tasks.inbox().filter { !it.waiting }
    val pending = store.tasks.let { it.overdue(store.today) + it.ofDay(store.today) }.filter { !it.waiting && it.day != day }
    fun send(to: String) { store.toDay((inbox + pending).filter { it.id in picked }, to); onClose() }
    Sheet("Escoger tareas", "Marca las que quieras y di para cuándo.", onClose = onClose, footer = if (inbox.isEmpty() && pending.isEmpty()) null else ({
        MainButton(if (picked.size > 1) "Pasar ${picked.size} a ${store.dayWord(day)}" else "Pasar a ${store.dayWord(day)}", enabled = picked.isNotEmpty(), icon = I.check) { send(day) }
        if (picked.isNotEmpty()) Row {
            if (day != store.tomorrow) Quiet("Mañana", C.ink, Modifier.weight(1f)) { send(store.tomorrow) }
            Quiet("Otra fecha", C.ink, Modifier.weight(1f)) {
                val at = LocalDate.parse(day)
                DatePickerDialog(context, { _, y, m, d -> send(LocalDate.of(y, m + 1, d).toString()) }, at.year, at.monthValue - 1, at.dayOfMonth)
                    .apply { datePicker.minDate = System.currentTimeMillis() - 1000 }.show()
            }
        }
    })) {
        listOf("Inbox" to inbox, "Pendientes" to pending).filter { it.second.isNotEmpty() }.forEach { (name, list) ->
            Text(name, Modifier.padding(top = 8.dp, bottom = 4.dp), style = T.small)
            list.forEach { t ->
                val on = t.id in picked
                Row(Modifier.fillMaxWidth().toggleable(on, role = Role.Checkbox) { picked = if (it) picked + t.id else picked - t.id }.heightIn(min = 56.dp).padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(26.dp).clip(CircleShape).background(if (on) C.ink else C.card).border(2.5.dp, if (on) C.ink else C.soft, CircleShape), contentAlignment = Alignment.Center) { if (on) Icon(I.check, Color.White, 16.dp) }
                    GapW(14.dp)
                    TaskWords(store, t, Modifier.weight(1f), t.day?.let { dayLabel(it, today) })
                }
            }
        }
        if (inbox.isEmpty() && pending.isEmpty()) Text("No hay nada por escoger.", style = T.second)
    }
}

/** What was done in the last seven days, day by day. Touching one corrects a mistake. */
@Composable
fun HistoryScreen(store: Store, onBack: () -> Unit) {
    var chosen by remember { mutableStateOf<Task?>(null) }
    LaunchedEffect(store.savedAt) { if (store.today.isNotEmpty()) store.loadHistory() }
    val list = store.history
    val today = store.clockToday   // by the clock: the list may be of before midnight
    Column(Modifier.fillMaxSize()) {
        Header("Historial", "Lo que hiciste en $HISTORY_DAYS días", onBack)
        Screen {
            Text(when {
                list == null -> if (store.offline) "Se verá al volver la conexión." else "Buscando…"
                list.isEmpty() -> "Lo que completes aparecerá aquí."
                else -> "¿Te equivocaste en una? Tócala."
            }, Modifier.padding(start = 4.dp), style = T.second)
            list?.groupBy { it.doneOn!! }?.forEach { (day, tasks) ->
                Label(dayLabel(day, today) + " · " + if (tasks.size == 1) "1 hecha" else "${tasks.size} hechas")
                Card { tasks.forEachIndexed { i, t -> key(t.id) { if (i > 0) Divider(); DoneRow(store, t) { chosen = t } } } }
            }
        }
    }
    chosen?.let { t ->
        Sheet(t.title, "Hecha " + (if (t.doneOn == today.toString()) "hoy" else "el ${dayName(t.doneOn!!)}") + t.doneAt?.let { " a las ${clock(it)}" }.orEmpty(), onClose = { chosen = null }) {
            SettingRow(I.undo, "No la hice: volver a pendientes") { store.reopen(t); chosen = null }
            SettingRow(I.trash, "Eliminar", color = C.danger) { store.delete(t); chosen = null }
        }
    }
}

@Composable
private fun DoneRow(store: Store, task: Task, onOpen: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClickLabel = "Corregir", onClick = onOpen).heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(I.check, C.done, 22.dp); GapW(12.dp)
        Column(Modifier.weight(1f)) {
            Text(task.title, style = T.row, maxLines = 3, overflow = TextOverflow.Ellipsis)
            listOfNotNull(task.doneAt?.let { clock(it) }, store.areaOf(task)?.name).joinToString(" · ").ifEmpty { null }?.let { Text(it, style = T.small) }
        }
        GapW(8.dp); Icon(I.next, C.soft, 20.dp)
    }
}
