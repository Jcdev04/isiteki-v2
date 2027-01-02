package app.isiteki

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Hoy drawn by hours. Where each thing goes is decided in Lists.kt, with its tests.

private val HOUR = 96.dp   // half an hour is 48: what a finger needs
private val NAMES = 56.dp   // the names of the hours, on the left
private fun hourName(h: Int) = "${(h + 11) % 12 + 1} ${if (h % 24 < 12) "am" else "pm"}"

/** Three ways to see Hoy, side by side over the tasks they change. */
@Composable
fun ViewRow(store: Store) = Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(C.line).padding(3.dp)) {
    val letters = androidx.compose.ui.platform.LocalDensity.current.fontScale   // with big ones the word goes alone; with huge ones, the icon
    DayView.entries.forEach { v ->
        val on = v == store.view
        Row(Modifier.weight(1f).heightIn(min = 42.dp).clip(RoundedCornerShape(15.dp)).background(if (on) C.card else C.line).selectable(on, role = Role.RadioButton) { store.look(v) }.named("Ver Hoy por: ${v.label}"),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            val ink = if (on) Place.Hoy.accent else C.soft
            if (letters <= 1.15f || letters > 1.5f) Icon(icon(v), ink, if (letters > 1.5f) 26.dp else 18.dp)
            if (letters <= 1.15f) GapW(6.dp)
            if (letters <= 1.5f) Text(v.label, style = T.small, fontWeight = FontWeight.Bold, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
private fun icon(v: DayView) = when (v) { DayView.Priority -> I.flag; DayView.Hour -> I.clock; DayView.Calendar -> I.calendar }

/** What has no hour, then the day by hours. The rows on top are the same as in the list, with everything they can do. */
@Composable
fun CalendarView(store: Store, tasks: List<Task>, late: List<Task>, onOpen: (Task) -> Unit) {
    val bare = tasks.filter { it.startTime == null }
    val timed = tasks.filter { it.startTime != null }
    if (bare.isNotEmpty()) Folded("Sin hora · ${bare.size}", open = bare.size <= 3, now = bare.any { store.isFresh(it) }) { TaskCard(store, bare, onOpen = onOpen) }
    if (late.isNotEmpty()) Folded("De días anteriores · ${late.size}", open = false) {
        TaskCard(store, late, day = true, onOpen = onOpen)
        Quiet("Pasar todo a hoy", modifier = Modifier.fillMaxWidth()) { store.toDay(late, store.today) }
    }
    Gap(4.dp)
    if (timed.isEmpty()) Text("Nada con hora hoy. Toca una tarea para ponérsela.", Modifier.fillMaxWidth().padding(20.dp), style = T.second, textAlign = TextAlign.Center)
    else Hours(store, timed, onOpen)
}

/** `now`: something was just written in it, and it has to be seen. */
@Composable
private fun Folded(title: String, open: Boolean, now: Boolean = false, content: @Composable () -> Unit) {
    var seen by rememberSaveable { mutableStateOf(open) }
    androidx.compose.runtime.LaunchedEffect(now) { if (now) seen = true }
    Quiet(title, C.soft, icon = if (seen) I.up else I.down) { seen = !seen }
    if (seen) content()
}

@Composable
private fun Hours(store: Store, tasks: List<Task>, onOpen: (Task) -> Unit) {
    val now = store.minute.takeIf { store.oldCopyDay == null }   // an old copy is of another day: there is no "now" in it
    val blocks = remember(tasks) { tasks.blocks() }
    val hours = hoursDrawn(blocks, now)
    val end = maxOf(hours.last * 60, blocks.maxOf { it.to })
    val big = androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceIn(1f, 2f)   // big letters need room
    val names = NAMES * big
    val folds = blocks.folds(hours, now)
    fun y(min: Int) = HOUR * big * blocks.down(hours.first, min, folds)
    Card {
        Box(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 14.dp, end = 10.dp).height(y(end) + 8.dp)) {
            folds.forEach { f ->
                Box(Modifier.padding(start = names).fillMaxWidth().offset(y = y(f.first * 60)).height(HOUR * big * EMPTY_HOUR), contentAlignment = Alignment.Center) { Text("Libre hasta las ${hourName(f.last + 1)}", style = T.small) }
            }
            hours.filter { h -> folds.none { h in it && h != it.first } }.forEach { h ->
                Row(Modifier.offset(y = y(h * 60) - 9.dp * big).height(18.dp * big), verticalAlignment = Alignment.CenterVertically) {
                    Text(hourName(h), Modifier.width(names).padding(end = 12.dp), style = T.small, textAlign = TextAlign.End, maxLines = 1)
                    Box(Modifier.weight(1f).height(1.dp).background(C.line))
                }
            }
            BoxWithConstraints(Modifier.padding(start = names + 4.dp).fillMaxWidth()) {
                val all = maxWidth
                blocks.forEach { b ->
                    val each = all / b.lanes
                    key(b.task.id) { TaskBlock(store, b, Modifier.offset(x = each * b.lane, y = y(b.from) + 1.dp).width(each - 2.dp).height(y(b.to) - y(b.from) - 2.dp), onOpen) }
                }
            }
            // Now: a mark beside the hours. It never crosses the words of a task. On coming in, the day goes down to it by itself.
            val sight = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
            var went by rememberSaveable { mutableStateOf(false) }   // once: turning the phone does not lose the place
            androidx.compose.runtime.LaunchedEffect(now != null) { if (now != null && !went) { kotlinx.coroutines.delay(150); sight.bringIntoView(); went = true } }
            if (now != null) Box(Modifier.offset(y = y(now)).bringIntoViewRequester(sight).width(1.dp).height(HOUR))
            if (now != null) Row(Modifier.offset(x = names - 8.dp, y = y(now) - 5.dp).named("Ahora"), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(C.danger))
                Box(Modifier.width(6.dp).height(2.dp).background(C.danger))
            }
        }
    }
}

@Composable
private fun TaskBlock(store: Store, b: Block, modifier: Modifier, onOpen: (Task) -> Unit) {
    val haptic = LocalHapticFeedback.current
    val leaving = b.task.id in store.leaving
    val task = if (leaving) b.task.copy(done = true) else b.task
    val tone = tone(store.areaOf(task)?.color)
    var hold by remember { mutableStateOf(false) }
    val time = task.startTime ?: return
    val length = task.durationMin ?: 60
    val until = clockAt((minutes(time) + length) % (24 * 60))
    val late = store.isLate(task)
    val ink = if (late) C.danger else tone.text
    val short = b.to - b.from < 45
    val narrow = b.lanes > 2
    val title = T.row.copy(fontSize = 15.sp, lineHeight = 20.sp)
    val touch = Modifier.tap(onHold = { if (task.waiting) store.sayUnsent() else hold = true }) { if (task.waiting) store.sayUnsent() else onOpen(task) }
        .named("${task.title}, de ${clock(time)} a $until" + (if (task.priority < 4) ". Prioridad ${priorityName(task.priority).lowercase()}" else "") + if (late) ". Su hora ya pasó" else "")
    val check: @Composable () -> Unit = {
        Checkbox(task.priority, task.done, (if (task.done) "Devolver a pendientes: " else "Marcar como hecha: ") + task.title) {
            if (task.waiting) store.sayUnsent() else { if (!task.done) haptic.performHapticFeedback(HapticFeedbackType.Confirm); store.complete(task, !task.done) }
        }
    }
    val hour = clock(time).substringBefore(' ')
    val shape = RoundedCornerShape(12.dp)
    // What was chosen for the day carries an edge: in a full day it is what has to be found.
    val box = modifier.inSight(store, b.task).clip(shape).background(androidx.compose.animation.animateColorAsState(if (store.isFresh(b.task)) Place.Hoy.accent.copy(alpha = 0.25f).compositeOver(Color.White) else tone.soft, androidx.compose.animation.core.tween(600), label = "lit").value).then(if (task.chosen) Modifier.border(2.dp, tone.strong, shape) else Modifier)
    Row(box) {
        // Three or more side by side: the circle would leave five letters for the title. Only its color stays, and touching it opens the task.
        if (narrow) Box(Modifier.padding(start = 8.dp, end = 6.dp, top = 17.dp).size(10.dp).clip(CircleShape).background(priorityColor(task.priority)))
        else check()
        Column(Modifier.weight(1f).fillMaxHeight().then(touch).padding(end = 6.dp, top = if (short) 12.dp else 13.dp)) {
            if (narrow) Text(task.title, style = title.copy(fontSize = 14.sp, lineHeight = 18.sp), color = if (late) C.danger else C.ink, maxLines = if (short) 1 else 3, overflow = TextOverflow.Ellipsis)
            else if (short) Row {
                Text("$hour · ", style = title, color = ink)
                Text(task.title, style = title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            } else {
                Text(task.title, style = title, maxLines = if (length >= 60) 2 else 1, overflow = TextOverflow.Ellipsis)
                Text("${if (clock(time).takeLast(2) == until.takeLast(2)) hour else clock(time)} – $until", style = T.small, color = ink, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
    if (hold) HoldSheet(store, task) { hold = false }
}
