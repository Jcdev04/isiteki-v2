package app.isiteki

import androidx.compose.foundation.background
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
import androidx.compose.material3.DropdownMenu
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
private val NAMES = 52.dp   // the names of the hours, on the left
private fun hourName(h: Int) = "${(h + 11) % 12 + 1} ${if (h % 24 < 12) "am" else "pm"}"

/** Three ways to see Hoy behind one icon, which is the one of the way chosen. */
@Composable
fun ViewButton(store: Store) = Box {
    var open by remember { mutableStateOf(false) }
    Box(Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button) { open = true }.named("Ver Hoy por: ${store.view.label}"), contentAlignment = Alignment.Center) { Icon(icon(store.view), C.soft, 24.dp) }
    DropdownMenu(open, { open = false }, shape = RoundedCornerShape(20.dp), containerColor = C.card) {
        DayView.entries.forEach { v ->
            val on = v == store.view
            Row(Modifier.width(190.dp).heightIn(min = 52.dp).selectable(on, role = Role.RadioButton) { open = false; store.look(v) }.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(icon(v), if (on) C.ink else C.soft, 22.dp); GapW(14.dp)
                Text(v.label, Modifier.weight(1f), style = T.row, color = if (on) C.ink else C.soft)
                if (on) Icon(I.check, C.ink, 20.dp)
            }
        }
    }
}
private fun icon(v: DayView) = when (v) { DayView.Priority -> I.flag; DayView.Hour -> I.clock; DayView.Calendar -> I.calendar }

/** What has no hour, then the day by hours. The rows on top are the same as in the list, with everything they can do. */
@Composable
fun CalendarView(store: Store, tasks: List<Task>, late: List<Task>, onOpen: (Task) -> Unit) {
    val bare = tasks.filter { it.startTime == null }
    val timed = tasks.filter { it.startTime != null }
    if (bare.isNotEmpty()) Folded("Sin hora · ${bare.size}", open = bare.size <= 3) { TaskCard(store, bare, onOpen = onOpen) }
    if (late.isNotEmpty()) Folded("De días anteriores · ${late.size}", open = false) {
        TaskCard(store, late, day = true, onOpen = onOpen)
        Quiet("Pasar todo a hoy", modifier = Modifier.fillMaxWidth()) { store.toDay(late, store.today) }
    }
    Gap(4.dp)
    if (timed.isEmpty()) Text("Nada con hora hoy. Toca una tarea para ponérsela.", Modifier.fillMaxWidth().padding(20.dp), style = T.second, textAlign = TextAlign.Center)
    else Hours(store, timed, onOpen)
}

@Composable
private fun Folded(title: String, open: Boolean, content: @Composable () -> Unit) {
    var seen by rememberSaveable { mutableStateOf(open) }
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
    fun y(min: Int) = HOUR * big * blocks.down(hours.first, min)
    Card {
        Box(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 14.dp, end = 10.dp).height(y(end) + 8.dp)) {
            hours.forEach { h ->
                Row(Modifier.offset(y = y(h * 60) - 9.dp * big).height(18.dp * big), verticalAlignment = Alignment.CenterVertically) {
                    Text(hourName(h), Modifier.width(names).padding(end = 8.dp), style = T.small.copy(fontSize = 12.sp), textAlign = TextAlign.End, maxLines = 1)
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
            // Now: a mark beside the hours. It never crosses the words of a task.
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
        .named("${task.title}, de ${clock(time)} a $until" + (if (task.priority < 4) ". Prioridad ${task.priority}" else "") + if (late) ". Su hora ya pasó" else "")
    val check: @Composable () -> Unit = {
        Checkbox(task.priority, task.done, (if (task.done) "Devolver a pendientes: " else "Marcar como hecha: ") + task.title) {
            if (task.waiting) store.sayUnsent() else { if (!task.done) haptic.performHapticFeedback(HapticFeedbackType.Confirm); store.complete(task, !task.done) }
        }
    }
    val hour = clock(time).substringBefore(' ')
    val box = modifier.clip(RoundedCornerShape(12.dp)).background(tone.soft)
    // Three or more side by side: the title goes under the circle, with all the width for it.
    if (narrow && b.to - b.from >= 60) Box(box.then(touch)) {
        Row(verticalAlignment = Alignment.CenterVertically) { check(); Text(hour, style = T.small, color = ink, fontWeight = FontWeight.Bold, maxLines = 1) }
        Text(task.title, Modifier.padding(start = 10.dp, end = 4.dp, top = 44.dp), style = title.copy(fontSize = 14.sp, lineHeight = 18.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
    } else Row(box) {
        check()
        Column(Modifier.weight(1f).fillMaxHeight().then(touch).padding(end = 6.dp, top = if (short) 12.dp else 13.dp)) {
            if (short || narrow) Row {
                if (!narrow) Text("$hour · ", style = title, color = ink)
                Text(task.title, style = title, color = if (narrow && late) C.danger else C.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            } else {
                Text(task.title, style = title, maxLines = if (length >= 60) 2 else 1, overflow = TextOverflow.Ellipsis)
                Text("${if (clock(time).takeLast(2) == until.takeLast(2)) hour else clock(time)} – $until", style = T.small, color = ink, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
    if (hold) HoldSheet(store, task) { hold = false }
}
