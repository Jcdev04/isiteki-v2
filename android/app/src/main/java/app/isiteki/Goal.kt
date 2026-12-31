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
import androidx.compose.foundation.selection.selectable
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

/** Three circles that fill, one line that says how it goes, and the way to begin. Nothing is chosen for the person. `slim`: over the calendar, which needs the room. */
@Composable
fun GoalCard(store: Store, done: Int, left: Int, slim: Boolean, onHistory: () -> Unit, onPlan: () -> Unit, onFocus: () -> Unit) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val won = done >= GOAL || left == 0
    val hour by produceState(store.minutesNow() / 60) { while (true) { delay(30_000); value = store.minutesNow() / 60 } }
    // Only in doubt: late, and nothing done. All day long it would stop being seen.
    val push = if (!slim && hour >= 15 && done == 0 && store.focusToday == 0) pushFor(context, store, Moment.Start, LocalDate.parse(store.today).toEpochDay()) else null
    // The third one beats once. Not when the screen is opened with the goal already met.
    val beat = remember { Animatable(1f) }
    var seen by rememberSaveable { mutableStateOf(done) }
    LaunchedEffect(done) {
        val met = seen < GOAL && done >= GOAL
        seen = done
        if (met) { delay(150); haptic.performHapticFeedback(HapticFeedbackType.LongPress); beat.animateTo(1.18f, tween(160)); beat.animateTo(1f, tween(240)) }
    }
    val ink = if (won) C.doneInk else C.ink
    Card(big = true, color = animateColorAsState(if (won) C.doneBg else C.card, tween(250), label = "goal").value) {
        Row(Modifier.fillMaxWidth().clickable(enabled = done > 0, onClickLabel = "Ver las hechas", onClick = onHistory).padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.scale(beat.value).named("${minOf(done, GOAL)} de $GOAL de tu meta"), horizontalArrangement = Arrangement.spacedBy(6.dp)) { repeat(GOAL) { Dot(it < done) } }
            GapW(14.dp)
            Column(Modifier.weight(1f)) {
                Text(goalTitle(done, left, store.focusToday), style = T.row.copy(fontSize = 18.sp, lineHeight = 24.sp), color = ink)
                goalDetail(done, left, store.focusToday)?.let { Text(it, style = T.second, color = if (won) C.doneInk else C.soft) }
            }
            if (done > 0) Icon(I.next, if (won) C.doneInk else C.soft, 20.dp)
        }
        if (push != null) Text(push, Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp), style = T.row.copy(fontWeight = FontWeight.SemiBold), color = C.streakInk)
        // What still waits to be sent has no id to focus on yet.
        val some = store.tasks.let { it.ofDay(store.today) + it.overdue(store.today) }.any { !it.waiting }
        if (some && !slim && Focusing.now == null) Box(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) { MainButton("Enfocarme", icon = I.play, onClick = onFocus) }
        // What is left of a good day, only once it is one.
        if (won && !store.tomorrowConfirmed) Box(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) { EdgeButton("Preparar mañana", icon = I.sunrise, edge = false, onClick = onPlan) }
    }
}

@Composable
private fun Dot(full: Boolean) {
    val size by animateFloatAsState(if (full) 1f else 0f, tween(200), label = "dot")
    Box(Modifier.size(26.dp).border(2.5.dp, if (full) C.done else C.line, CircleShape), contentAlignment = Alignment.Center) {
        Box(Modifier.size(26.dp).scale(size).clip(CircleShape).background(C.done), contentAlignment = Alignment.Center) { Icon(I.check, Color.White, 16.dp) }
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
        val list = (store.tasks.ofDay(today).ordered(store.view) + store.tasks.overdue(today)).filter { !it.waiting }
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

/** What was done, day by day: these two weeks. One day open at a time; a mistake is undone in its circle. */
@Composable
fun HistoryScreen(store: Store, onBack: () -> Unit) {
    if (store.today.isEmpty()) { Column { Header("Historial", onBack = onBack) }; return }
    val today = LocalDate.parse(store.today)
    val monday = today.minusDays(today.dayOfWeek.value - 1L)
    var open by rememberSaveable { mutableStateOf(store.today) }
    LaunchedEffect(store.savedAt) { store.loadWeek(monday.minusWeeks(1).toString()) }
    LaunchedEffect(open, store.savedAt) { if (open.isNotEmpty()) store.loadFinished(open) }
    val first = monday.minusWeeks(1)
    val days = generateSequence(today) { it.minusDays(1) }.takeWhile { !it.isBefore(first) }.map { d ->
        val start = d.minusDays(d.dayOfWeek.value - 1L).toString()
        d.toString() to if (d == today) store.doneToday else store.weeks[start]?.doneByDay?.get(d.toString()) ?: 0
    }.filter { it.second > 0 }.toList()
    Column(Modifier.fillMaxSize()) {
        Header("Historial", "Lo que ya hiciste", onBack)
        Screen {
            if (days.isEmpty()) Text("Lo que completes aparecerá aquí.", Modifier.padding(start = 4.dp, top = 8.dp), style = T.second)
            days.forEach { (day, n) ->
                Card {
                    Row(Modifier.fillMaxWidth().selectable(open == day) { open = if (open == day) "" else day }.heightIn(min = 60.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(dayLabel(day, today), Modifier.weight(1f), style = T.row)
                        Text(if (n == 1) "1 hecha" else "$n hechas", style = T.second); GapW(8.dp)
                        Icon(if (open == day) I.up else I.down, C.soft, 20.dp)
                    }
                    if (open == day) {
                        val list = store.finished?.takeIf { it.first == day }?.second
                        if (list == null) Text(if (store.offline) "Se verá al volver la conexión." else "Buscando…", Modifier.padding(start = 16.dp, bottom = 16.dp), style = T.second)
                        else {
                            list.forEach { t -> key(t.id) { Divider(); TaskRow(store, t) {} } }
                            if (list.size < n) Text((if (n - list.size == 1) "1 más, anotada" else "${n - list.size} más, anotadas") + " para otro día.", Modifier.padding(start = 16.dp, top = 4.dp, bottom = 16.dp), style = T.second)
                        }
                    }
                }
                Gap(8.dp)
            }
        }
    }
}
