@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package app.isiteki

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun Sheet(title: String, sub: String? = null, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    // Always open whole: on a wide screen lying down, half a sheet hid the save button.
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onClose, sheetState = state, containerColor = C.card, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 16.dp)) {
            Text(title, style = T.inner, maxLines = 3, overflow = TextOverflow.Ellipsis)
            if (sub != null) { Gap(4.dp); Text(sub, style = T.second, maxLines = 3, overflow = TextOverflow.Ellipsis) }
            Gap(16.dp)
            content()
        }
    }
}

/** One action of a sheet: its icon, its name, and what it is now, if that helps. */
@Composable
fun SheetRow(icon: String, text: String, value: String? = null, color: Color = C.ink, line: Boolean = true, onClick: () -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth().defaultMinSize(minHeight = 58.dp).clickable(onClick = onClick).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, color, 24.dp); GapW(16.dp)
            Text(text, Modifier.weight(1f), style = T.row, color = color)
            if (value != null) Text(value, style = T.second)
        }
        if (line) Box(Modifier.fillMaxWidth().height(1.dp).background(C.line))
    }
}

private val es = Locale.forLanguageTag("es")

/** "sábado 26" for any date. */
fun dayName(day: String): String {
    val d = LocalDate.parse(day)
    return "${d.dayOfWeek.getDisplayName(TextStyle.FULL, es)} ${d.dayOfMonth}"
}

fun copyText(context: Context, text: String, store: Store) {
    // Marked as sensitive, so the system does not show it in the clipboard preview.
    val clip = ClipData.newPlainText("Isiteki", text)
    clip.description.extras = android.os.PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE", true) }
    (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(clip)
    store.notice = "Copiado."
}

/** What can be done with one task. Tapping its title opens it, in Hoy, in a day, in the Inbox and in Para después. */
@Composable
fun TaskSheet(store: Store, task: Task, onClose: () -> Unit) {
    var step by remember { mutableStateOf("menu") }
    when (step) {
        "when" -> WhenSheet(store, task, startAtTime = false, onClose = onClose)
        "time" -> WhenSheet(store, task, startAtTime = true, onClose = onClose)
        "rename" -> RenameSheet(task.title, "Cambiar texto", onClose) { store.rename(task, it); onClose() }
        "area" -> AreaSheet(store, task, onClose)
        "priority" -> Sheet("Prioridad", task.title, onClose) {
            (1..4).forEach { p ->
                SheetRow(I.flag, if (p == 4) "P4 · Normal" else "P$p", if (p == task.priority) "Ahora" else null, priorityColor(p)) { store.setPriority(task, p); onClose() }
            }
        }
        else -> Sheet(task.title, onClose = onClose) {
            val area = store.areaOf(task)
            when (task.place) {
                "day" -> {
                    SheetRow(I.flag, "Prioridad", "P${task.priority}") { step = "priority" }
                    SheetRow(if (task.startTime != null) I.clock else I.clockPlus, if (task.startTime != null) "Cambiar hora" else "Poner hora") { step = "time" }
                    if (task.startTime != null) SheetRow(I.alarm, if (task.rings) "Que no suene" else "Que suene a las ${clock(task.startTime)}") { store.setRings(task, !task.rings); onClose() }
                    if (task.startTime != null) SheetRow(I.clockOff, "Quitar hora") { store.move(task, "day", task.day, time = ""); onClose() }
                    SheetRow(I.calendarPlus, "Otro día") { step = "when" }
                    SheetRow(I.inbox, "Al Inbox") { store.move(task, "inbox"); onClose() }
                    SheetRow(I.pencil, "Cambiar texto") { step = "rename" }
                    SheetRow(I.area(area?.icon), "Cambiar área", area?.name ?: "Sin área") { step = "area" }
                }
                "later" -> {
                    SheetRow(I.calendarPlus, "Poner fecha") { step = "when" }
                    SheetRow(I.inbox, "Al Inbox") { store.move(task, "inbox"); onClose() }
                    SheetRow(I.pencil, "Cambiar texto") { step = "rename" }
                    SheetRow(I.area(area?.icon), "Cambiar área", area?.name ?: "Sin área") { step = "area" }
                }
                else -> {
                    SheetRow(I.flag, "Prioridad", "P${task.priority}") { step = "priority" }
                    SheetRow(I.pencil, "Cambiar texto") { step = "rename" }
                    SheetRow(I.area(area?.icon), "Cambiar área", area?.name ?: "Sin área") { step = "area" }
                    SheetRow(I.later, "Para después, sin fecha") { store.move(task, "later"); onClose() }
                }
            }
            SheetRow(I.trash, "Eliminar", color = C.danger, line = false) { store.delete(task); onClose() }
        }
    }
}

/** The areas of the person, one touch. */
@Composable
fun AreaSheet(store: Store, task: Task, onClose: () -> Unit) {
    Sheet("Cambiar área", task.title, onClose) {
        (store.areas.map { it as Area? } + null).forEach { a ->
            Row(Modifier.fillMaxWidth().clickable { store.setArea(task, a?.id); onClose() }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                AreaBadge(a); GapW(14.dp)
                Text(a?.name ?: "Sin área", Modifier.weight(1f), style = T.row, color = tone(a?.color).text)
                if (task.areaId == a?.id) Icon(I.check, C.ink, 22.dp)
            }
        }
    }
}

@Composable
fun RenameSheet(initial: String, title: String, onClose: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(300); runCatching { focus.requestFocus() } }
    Sheet(title, onClose = onClose) {
        BasicTextField(
            value = text, onValueChange = { text = it.take(200) }, textStyle = T.row,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth().focusRequester(focus).clip(RoundedCornerShape(16.dp)).background(C.bg).padding(16.dp),
        )
        Gap(16.dp)
        MainButton("Guardar", enabled = text.isNotBlank(), icon = I.check) { onSave(text.trim()) }
    }
}

/** "15:30" as minutes of the day. */
fun minutes(hhmm: String): Int = hhmm.split(":").let { it[0].toInt() * 60 + it[1].toInt() }
private fun hhmm(minutes: Int) = "%02d:%02d".format(minutes / 60, minutes % 60)

/** Where a timed task sits, in minutes of the day. Without a duration the service counts one hour. */
private fun Task.span(): IntRange? = startTime?.let { minutes(it).let { s -> s until s + (durationMin ?: 60) } }

private fun Task.overlaps(start: Int, duration: Int): Boolean =
    span()?.let { it.first < start + duration && start < it.last + 1 } == true

/**
 * The free stretches of a day from `from` (minutes) to midnight, between
 * the given timed tasks. The task being placed is never among them: its own
 * hour is free for itself.
 */
fun freeSlots(busy: List<Task>, from: Int): List<Pair<Int, Int>> {
    var cursor = from
    val out = mutableListOf<Pair<Int, Int>>()
    busy.mapNotNull { it.span() }.sortedBy { it.first }.forEach { r ->
        if (r.first > cursor) out += cursor to r.first
        cursor = maxOf(cursor, r.last + 1)
    }
    if (cursor < 24 * 60) out += cursor to 24 * 60
    return out
}

/** The first minute at or after `after` where `duration` fits whole in a free stretch. */
fun firstFit(slots: List<Pair<Int, Int>>, duration: Int, after: Int): Int? =
    slots.firstNotNullOfOrNull { (s, e) -> maxOf(s, after).takeIf { it + duration <= e } }

/**
 * Up to two hours to offer, only where the whole duration fits: the first
 * free ones from `from`, and the first one in the afternoon (3:00 pm), so a
 * morning and an afternoon choice show when there is room for both.
 */
fun suggestedHours(slots: List<Pair<Int, Int>>, duration: Int, from: Int): List<Int> {
    val first = firstFit(slots, duration, from) ?: return emptyList()
    // The afternoon one first; if there is none, the next free one.
    val second = firstFit(slots, duration, maxOf(from, 15 * 60))?.takeIf { it != first }
        ?: slots.mapNotNull { (s, e) -> maxOf(s, from).takeIf { it + duration <= e } }.firstOrNull { it != first }
    return listOfNotNull(first, second).sorted()
}

/** "1 hora", "2 h 30". */
fun durationText(min: Int): String = when {
    min < 60 -> "$min min"
    min == 60 -> "1 hora"
    min % 60 == 0 -> "${min / 60} horas"
    else -> "${min / 60} h ${min % 60}"
}

/** "2 horas seguidas", "30 minutos seguidos". */
private fun stretchText(min: Int): String = when {
    min < 60 -> "$min minutos seguidos"
    min == 60 -> "1 hora seguida"
    min % 60 == 0 -> "${min / 60} horas seguidas"
    else -> "${durationText(min)} seguidas"
}

/**
 * One sheet to decide day and time. Day first; hour only if asked. Two
 * things at once are allowed: this sheet says it before saving, and offers
 * the next free hour.
 */
@Composable
fun WhenSheet(store: Store, task: Task, startAtTime: Boolean, forDay: String? = null, onClose: () -> Unit) {
    val context = LocalContext.current
    // From a day's screen, that day; otherwise the task's own day, or today if an hour is being put.
    var day by remember { mutableStateOf(forDay ?: task.day ?: if (startAtTime) store.today else null) }
    var showTime by remember { mutableStateOf(startAtTime) }
    var time by remember { mutableStateOf(task.startTime) }
    var duration by remember { mutableStateOf(task.durationMin ?: 60) }
    var moreDurations by remember { mutableStateOf(false) }
    // On when the hour is being put for the first time (asked by the person, 22 Dec). A task that had its hour keeps its own choice.
    var rings by remember { mutableStateOf(task.rings || task.startTime == null) }
    var seeing by remember { mutableStateOf<Task?>(null) }
    // Moving a task with an hour to a day where that hour is taken: the day, and what is there.
    var moving by remember { mutableStateOf<Pair<String, Task>?>(null) }
    var checking by remember { mutableStateOf(false) }   // asking what is on that day: a second tap waits

    // The tasks of the chosen day, asked again when the day changes and after any change.
    var known by remember { mutableStateOf<Pair<String, List<Task>>?>(null) }
    LaunchedEffect(day, showTime, store.savedAt) {
        val d = day
        if (showTime && d != null) store.dayTasks(d) { tasks -> if (tasks != null) known = d to tasks }
    }
    val d = day
    val isToday = d == store.today
    val there = known?.takeIf { it.first == d }?.second
    val busy = there.orEmpty().filter { it.id != task.id && !it.done && it.startTime != null }
    // Today, from the next half hour; another day, from midnight.
    val cursor = if (isToday) (store.minutesNow() + 29) / 30 * 30 else 0
    val slots = freeSlots(busy, cursor)
    fun fit(after: Int) = firstFit(slots, duration, after)
    // From now today, from 9:00 am another day.
    val suggested = if (there == null) emptyList() else suggestedHours(slots, duration, if (isToday) cursor else 9 * 60)
    val start = time?.let { minutes(it) }
    val clash = if (start == null) null else busy.firstOrNull { it.overlaps(start, duration) }
    val nextFree = if (clash == null || start == null) null else fit(start) ?: fit(cursor)
    val tooLong = start != null && start + duration > 24 * 60
    val noRoom = there != null && fit(cursor) == null

    fun pickTime() {
        val (h, m) = (time ?: "09:00").split(":").map { it.toInt() }
        TimePickerDialog(context, { _, hh, mm -> time = "%02d:%02d".format(hh, mm) }, h, m, false).show()
    }

    fun save() {
        val target = day ?: return
        if (showTime) { store.move(task, "day", target, time = time ?: "", durationMin = duration, rings = rings); onClose(); return }
        // Only the day changes. A task with an hour keeps it; if there it is taken, ask first.
        val st = task.startTime
        if (st == null || target == task.day) { store.move(task, "day", target); onClose(); return }
        if (checking) return
        checking = true
        store.dayTasks(target) { tasks ->
            checking = false
            val other = tasks?.firstOrNull { it.id != task.id && !it.done && it.overlaps(minutes(st), task.durationMin ?: 60) }
            if (other == null) { store.move(task, "day", target); onClose() } else moving = target to other
        }
    }

    Sheet("¿Cuándo?", task.title, onClose) {
        val m = moving
        if (m != null) {
            val (target, other) = m
            Text("El ${dayName(target)} a las ${clock(task.startTime!!)} ya tienes \"${other.title}\".", style = T.row)
            Gap(16.dp)
            MainButton("Cambiar hora", icon = I.clock) { day = target; showTime = true; moving = null }
            Gap(8.dp)
            EdgeButton("Mover sin hora") { store.move(task, "day", target, time = ""); onClose() }
            Quiet("Cancelar", C.soft, Modifier.fillMaxWidth()) { moving = null }
            return@Sheet
        }
        if (!showTime || d == null) {
            DayGrid(store, d) { day = it }
            Gap()
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(C.bg).clickable { showTime = true }
                .padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(I.clockPlus, C.ink, 22.dp); GapW(12.dp)
                Text("Poner hora", Modifier.weight(1f), style = T.row)
                Text("Opcional", style = T.second)
            }
        } else {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(C.bg).clickable { showTime = false }
                .padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(I.calendar, C.ink, 22.dp); GapW(12.dp)
                Text(if (isToday) "Hoy, ${dayName(d)}" else dayName(d).replaceFirstChar { it.uppercase() }, Modifier.weight(1f), style = T.row)
                Quiet("Cambiar", C.soft) { showTime = false }
            }
            Gap(16.dp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Hora", Modifier.weight(1f), style = T.row)
                if (time != null) Quiet("Quitar hora", C.soft) { time = null }
            }
            Gap(4.dp)
            Row(horizontalArrangement = rowArrangement) {
                val chip = Modifier.weight(1f)
                if (clash != null && start != null) {
                    // The chosen hour, and the next free one next to it: fixed with one touch.
                    Chip(clockAt(start), selected = true, modifier = chip) { pickTime() }
                    if (nextFree != null) Chip(clockAt(nextFree), modifier = chip) { time = hhmm(nextFree) }
                    Chip("Otra hora", modifier = chip) { pickTime() }
                } else {
                    suggested.forEach { s -> Chip(clockAt(s), selected = start == s, modifier = chip) { time = hhmm(s) } }
                    val other = start != null && start !in suggested
                    Chip(if (other) clockAt(start!!) else "Otra hora", selected = other, modifier = chip) { pickTime() }
                }
            }
            if (clash != null) {
                val span = clash.span()!!
                Gap(8.dp)
                Warning("\"${clash.title}\" ocupa de ${clockAt(span.first)} a ${clockAt(span.last + 1)}.", I.clock) {
                    Text("Ver esa tarea", Modifier.clickable { seeing = clash }.defaultMinSize(minHeight = 48.dp).wrapContentHeight(), style = T.second,
                        color = C.dangerInk, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)
                }
            } else if (tooLong) {
                Gap(8.dp)
                Warning(if (isToday) "Elige una duración que termine hoy." else "Elige una duración que termine ese día.", I.clock)
            } else if (noRoom && time == null) {
                Gap(8.dp)
                Warning("${if (isToday) "Hoy" else "Ese día"} ya no quedan ${stretchText(duration)}.", I.clock) {
                    Gap(8.dp)
                    Row(horizontalArrangement = rowArrangement) {
                        Chip("Guardar sin hora", color = C.card) { store.move(task, "day", d, time = ""); onClose() }
                        Chip("Cambiar de día", color = C.card) { showTime = false }
                    }
                }
            }
            Gap(16.dp)
            Text("Duración", style = T.row)
            Gap(8.dp)
            val usual = listOf(30, 60, 120)
            Row(horizontalArrangement = rowArrangement) {
                // Four in a row: little side room, so "30 min" fits on a narrow phone.
                usual.forEach { min -> Chip(durationText(min), selected = duration == min, modifier = Modifier.weight(1f), pad = 4.dp) { duration = min; moreDurations = false } }
                val custom = duration !in usual
                Chip(if (custom) durationText(duration) else "Otra", selected = custom, modifier = Modifier.weight(1f), pad = 4.dp) { moreDurations = !moreDurations }
            }
            if (moreDurations) {
                Gap(8.dp)
                FlowRow(horizontalArrangement = rowArrangement, verticalArrangement = rowArrangement) {
                    listOf(15, 45, 90, 150, 180, 210, 240, 300, 360, 480).forEach { min ->
                        Chip(durationText(min), selected = duration == min) { duration = min; moreDurations = false }
                    }
                }
            }
        }
        if (showTime && d != null && start != null) {
            Gap(12.dp)
            // One touch anywhere on the line.
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(if (rings) C.streakBg else C.bg)
                .toggleable(value = rings, role = androidx.compose.ui.semantics.Role.Switch) { rings = it }
                .defaultMinSize(minHeight = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(I.alarm, if (rings) C.streakInk else C.ink, 22.dp); GapW(12.dp)
                Column(Modifier.weight(1f)) {
                    Text("Sonar una alarma a esa hora", style = T.row, color = if (rings) C.streakInk else C.ink)
                    if (rings && isToday && start <= store.minutesNow()) Text("Esa hora ya pasó: hoy no sonará.", style = T.second, color = C.streakInk)
                }
                GapW(12.dp)
                androidx.compose.material3.Switch(checked = rings, onCheckedChange = null, colors = androidx.compose.material3.SwitchDefaults.colors(
                    checkedTrackColor = C.ink, checkedThumbColor = Color.White, uncheckedTrackColor = C.line, uncheckedThumbColor = C.soft, uncheckedBorderColor = C.soft))
            }
        }
        Gap(20.dp)
        val blocked = showTime && tooLong
        MainButton(
            when {
                d == null -> "Elige un día"
                showTime && tooLong -> "Elige otra duración"
                else -> "Guardar para el ${dayName(d)}" + (if (showTime && time != null) ", ${clock(time!!)}" else "")
            },
            enabled = d != null && !blocked,
        ) { save() }
        if (task.place != "later") {
            Quiet("Para después, sin fecha", C.soft, Modifier.fillMaxWidth()) { store.move(task, "later"); onClose() }
        }
    }
    seeing?.let { other -> TaskSheet(store, other) { seeing = null } }
}

/** The next seven days and "Otra fecha", four to a row. */
@Composable
private fun DayGrid(store: Store, selected: String?, onPick: (String) -> Unit) {
    val context = LocalContext.current
    val cells = store.nextDays.mapIndexed { i, (day, _) ->
        Triple(when (i) { 0 -> "Hoy"; 1 -> "Mañana"; else -> shortDay(day).substringBefore(' ') }, LocalDate.parse(day).dayOfMonth.toString(), day)
    } + Triple("Otra", "fecha", null as String?)
    Column(verticalArrangement = rowArrangement) {
        cells.chunked(4).forEach { row ->
            Row(horizontalArrangement = rowArrangement) {
                row.forEach { (top, bottom, day) ->
                    val on = if (day != null) selected == day else selected != null && store.nextDays.none { it.first == selected }
                    Column(Modifier.weight(1f).defaultMinSize(minHeight = 68.dp).clip(RoundedCornerShape(16.dp)).background(if (on) C.ink else C.bg)
                        .clickable {
                            if (day != null) onPick(day) else {
                                val base = LocalDate.parse(selected ?: store.today.ifEmpty { LocalDate.now().toString() })
                                DatePickerDialog(context, { _, y, mo, dd -> onPick(LocalDate.of(y, mo + 1, dd).toString()) }, base.year, base.monthValue - 1, base.dayOfMonth)
                                    .apply { datePicker.minDate = System.currentTimeMillis() - 1000 }.show()
                            }
                        },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        val ink = if (on) Color.White else C.ink
                        if (day != null) {
                            Text(top, style = T.second, color = ink, maxLines = 1)
                            Text(bottom, style = T.first.copy(fontSize = 22.sp, lineHeight = 26.sp), color = ink)
                        } else {
                            Text(top, style = T.row.copy(fontSize = 15.sp), color = ink)
                            Text(bottom, style = T.row.copy(fontSize = 15.sp), color = ink)
                        }
                    }
                }
                repeat(4 - row.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

/** The plan is full: which one leaves so this one enters. */
@Composable
fun ReplaceSheet(store: Store, incoming: Task, onClose: () -> Unit) {
    Sheet("¿Qué tarea reemplazas?", onClose = onClose) {
        Text(buildAnnotatedString {
            append("Entra ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = C.ink)) { append("“${incoming.title}”") }
            append(".")
        }, style = T.second)
        Gap(16.dp)
        store.todayView?.tasks.orEmpty().filter { it.position != null && !it.done }.sortedBy { it.position }.forEachIndexed { i, t ->
            val area = store.areaOf(t)
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(C.bg).padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Number(i + 1)
                GapW(12.dp)
                Column(Modifier.weight(1f)) {
                    Text(t.title, style = T.row, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    Row {
                        Text(t.startTime?.let { clock(it) } ?: "Sin hora", style = T.small)
                        if (area != null) Text(" · ${area.name}", style = T.small, color = tone(area.color).text)
                    }
                }
                GapW(8.dp)
                Chip("Sacar", color = C.card) { store.replace(t, incoming); onClose() }
            }
            Gap(8.dp)
        }
        Text("La que saques seguirá anotada para hoy.", Modifier.fillMaxWidth().padding(vertical = 8.dp), style = T.second, textAlign = TextAlign.Center)
        EdgeButton("Solo anotar para hoy") { store.move(incoming, "day", store.today); onClose() }
    }
}

/** What was deleted, after its "Deshacer" is gone: each one can come back to where it was. */
@Composable
fun DeletedSheet(store: Store, onClose: () -> Unit) {
    LaunchedEffect(Unit) { store.loadDeleted() }
    Sheet("Eliminadas", onClose = onClose) {
        val tasks = store.deleted
        if (tasks == null) Text(if (store.loading) "Buscando…" else "No se pudo cargar. Cierra y prueba otra vez.", style = T.second)
        else if (tasks.isEmpty()) Text("No hay tareas eliminadas.", style = T.second)
        else tasks.forEach { t ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(C.bg).padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(t.title, style = T.row, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    Text(store.areaOf(t)?.name ?: "Sin área", style = T.small)
                }
                GapW(8.dp)
                Chip("Recuperar", color = C.card) { store.recover(t); onClose() }
            }
            Gap(8.dp)
        }
    }
}

/** The place of a task in a plan: 1, 2, 3, in a dark circle. */
@Composable
fun Number(n: Int) {
    Box(Modifier.size(32.dp).clip(CircleShape).background(C.ink), contentAlignment = Alignment.Center) {
        Text("$n", style = T.row, color = Color.White)
    }
}

@Composable
fun Confirm(title: String, text: String, yes: String, danger: Boolean = false, onClose: () -> Unit, onYes: () -> Unit) {
    Sheet(title, onClose = onClose) {
        Text(text, style = T.second)
        Gap(20.dp)
        MainButton(yes, color = if (danger) C.danger else C.ink) { onYes(); onClose() }
        Quiet("Volver", C.soft, Modifier.fillMaxWidth(), onClick = onClose)
    }
}

@Composable
fun Label(text: String, modifier: Modifier = Modifier, color: Color = C.soft) =
    Text(text, modifier.padding(start = 4.dp, top = 16.dp, bottom = 8.dp), style = T.second, fontWeight = FontWeight.Bold, color = color)

// ------------------------------------------------------------------ racha

/** "Tu código": made when it opens, to share or copy. */
@Composable
fun InviteSheet(store: Store, onClose: () -> Unit) {
    val context = LocalContext.current
    var asked by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { if (store.inviteCode == null) store.invite(); asked = true }
    val code = store.inviteCode
    Sheet("Tu código", "Pásaselo a tu compañero. Vale 7 días y sirve una vez.", onClose) {
        Box(Modifier.fillMaxWidth().height(88.dp).clip(RoundedCornerShape(20.dp)).background(C.bg), contentAlignment = Alignment.Center) {
            if (code == null && asked && !store.loading) Quiet("No se pudo crear. Probar otra vez") { store.invite() }
            else Text(code ?: "Creando…", style = T.code.copy(fontSize = if (code != null) 32.sp else 18.sp, letterSpacing = 2.sp))
        }
        Gap()
        Row(horizontalArrangement = rowArrangement) {
            MainButton("Compartir", enabled = code != null, icon = I.share, modifier = Modifier.weight(1f)) {
                context.startActivity(android.content.Intent.createChooser(android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(android.content.Intent.EXTRA_TEXT, "Hagamos racha en Isiteki. Mi código: $code"), null))
            }
            Chip("Copiar", enabled = code != null, icon = I.copy, modifier = Modifier.weight(1f).height(56.dp)) { if (code != null) copyText(context, code, store) }
        }
        Text("Cuando lo acepte, la racha empieza a contar desde el día siguiente.", Modifier.fillMaxWidth().padding(top = 16.dp),
            style = T.second, textAlign = TextAlign.Center)
        Quiet("Cerrar", C.soft, Modifier.fillMaxWidth(), onClick = onClose)
    }
}

@Composable
fun CodeSheet(store: Store, onClose: () -> Unit) {
    var text by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(300); runCatching { focus.requestFocus() } }
    Sheet("Tengo un código", "Escribe el código que te pasó tu compañero.", onClose) {
        BasicTextField(
            value = text, onValueChange = { text = it.uppercase().take(16) }, singleLine = true,
            textStyle = T.code.copy(fontSize = 26.sp, textAlign = TextAlign.Center, letterSpacing = 2.sp),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            modifier = Modifier.fillMaxWidth().focusRequester(focus).clip(RoundedCornerShape(18.dp))
                .border(2.dp, C.ink, RoundedCornerShape(18.dp)).padding(vertical = 18.dp, horizontal = 16.dp),
        )
        Gap(12.dp)
        MainButton("Aceptar", enabled = text.isNotBlank(), icon = I.check) { store.acceptInvite(text.trim()); onClose() }
        Text("Desde mañana, la racha sube cuando los dos confirman.", Modifier.fillMaxWidth().padding(top = 16.dp),
            style = T.second, textAlign = TextAlign.Center)
        Quiet("Cerrar", C.soft, Modifier.fillMaxWidth(), onClick = onClose)
    }
}

/** With whom the streak is, what they see, and the way out. */
@Composable
fun PartnerSheet(store: Store, onClose: () -> Unit, onLeave: () -> Unit) {
    val s = store.streak ?: return
    val name = s.str("partner_name") ?: ""
    val n = s.optInt("streak")
    Sheet("Racha con $name", if (n == 1) "1 día juntos" else "$n días juntos", onClose) {
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(C.bg).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(name, 48.dp, letters = 2); GapW(12.dp)
            Column {
                Text(name, style = T.row)
                Text("Solo ves si confirmó y a qué hora. Nunca sus tareas.", style = T.second)
            }
        }
        Gap(12.dp)
        EdgeButton("Salir de la racha", C.danger, onClick = onLeave)
        Text("Se pierde la racha de ${if (n == 1) "1 día" else "$n días"} para los dos. Antes te pregunta.", Modifier.fillMaxWidth().padding(top = 12.dp),
            style = T.second, textAlign = TextAlign.Center)
        Quiet("Cerrar", C.soft, Modifier.fillMaxWidth(), onClick = onClose)
    }
}

/** Without a partner: the two ways to have one. */
@Composable
fun NoPartnerSheet(onClose: () -> Unit, onInvite: () -> Unit, onCode: () -> Unit) {
    Sheet("Racha", "Todavía sin compañero. Con uno, la racha sube cuando los dos confirman.", onClose) {
        MainButton("Invitar a alguien", icon = I.userPlus, onClick = onInvite)
        Gap(8.dp)
        EdgeButton("Tengo un código", icon = I.ticket, onClick = onCode)
        Quiet("Cerrar", C.soft, Modifier.fillMaxWidth(), onClick = onClose)
    }
}
