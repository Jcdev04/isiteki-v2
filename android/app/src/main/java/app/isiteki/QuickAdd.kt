@file:OptIn(ExperimentalLayoutApi::class)

package app.isiteki

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import java.time.LocalDate

/** What the person chose with the buttons. It wins over what the text says. Null: not touched. */
data class Picked(val day: String? = null, val noDay: Boolean = false, val time: Int? = null, val duration: Int? = null, val priority: Int? = null, val areaId: String? = null)

/**
 * One written line and the buttons, together. `standing` is the date the
 * screen gives by itself (today in Hoy). An hour without a date is for today,
 * or for tomorrow if it already passed.
 */
fun compose(q: Quick, picked: Picked, standing: String?, today: LocalDate, nowMinutes: Int): NewTask {
    val time = picked.time ?: q.time
    val said = if (picked.noDay) null else picked.day ?: q.day?.toString()
    val coming = time?.let { (if (it > nowMinutes) today else today.plusDays(1)).toString() }
    val day = said ?: when {
        coming != null && (picked.noDay || standing == null || standing == today.toString()) -> coming
        picked.noDay -> null
        else -> standing
    }
    // A stretch never goes past midnight: then only the hour is kept.
    val duration = (picked.duration ?: q.duration)?.takeIf { time == null || time + it <= 24 * 60 }
        ?: time?.let { minOf(60, (24 * 60 - it) / 15 * 15) }?.takeIf { it in 15..59 }
    return NewTask(q.title, day, time?.let { "%02d:%02d".format(it / 60, it % 60) }, duration, picked.priority ?: q.priority ?: 4, picked.areaId ?: q.areaId)
}

/**
 * Where tasks are written. The text may say it all ("Comprar regalo mañana
 * 3pm p1"), or the buttons may. Enter saves, and the keyboard stays for the
 * next one. Several lines are several tasks.
 */
@Composable
fun QuickAdd(store: Store, hint: String, standing: String?, text: String, onText: (String) -> Unit, onSend: (List<NewTask>) -> Boolean) {
    var picked by remember(standing) { mutableStateOf(Picked()) }
    var off by remember { mutableStateOf(setOf<String>()) }
    var choosing by remember { mutableStateOf<Mark?>(null) }
    var focused by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val writing = focused || text.isNotEmpty()
    // Closing the keyboard ends the writing: the buttons go, unless something is written. Choosing a date or an hour closes it too, and is not that.
    val keyboard = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    var wasOpen by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val keyboardControl = LocalSoftwareKeyboardController.current
    LaunchedEffect(keyboard) { if (wasOpen && !keyboard && choosing == null) focusManager.clearFocus(); wasOpen = keyboard }
    val context = LocalContext.current

    val today = store.clockToday
    val areas = store.areas.map { it.id to it.name }
    val lines = quickLines(text)
    val read = remember(text, off, today, areas) { lines.map { parseQuick(it, today, areas, off) } }
    val tasks = read.map { compose(it, picked, standing, today, store.minutesNow()) }
    val one = tasks.singleOrNull()
    // Before anything is written the buttons already show what would be saved.
    val shown = one ?: compose(Quick(""), picked, standing, today, store.minutesNow())

    fun clear() { onText(""); picked = Picked(); off = emptySet(); choosing = null }
    fun send() {
        when {
            tasks.isEmpty() -> return
            tasks.size > 30 -> store.notice = "Son ${tasks.size} tareas. Pega hasta 30 a la vez."
            tasks.any { it.title.length > 200 } -> store.notice = "Una tarea lleva hasta 200 letras. Acórtala o pártela en líneas."
            onSend(tasks) -> clear()   // the field is emptied only when the phone really saved it
        }
    }
    /** Takes away what a button shows: back to text if it came from there. */
    fun remove(kind: Mark) {
        val said = read.flatMap { it.found }.filter { it.kind == kind }.map { it.key }
        off = off + said
        picked = when (kind) {
            Mark.Day -> picked.copy(day = null, noDay = said.isEmpty())
            Mark.Time -> picked.copy(time = null)
            Mark.Duration -> picked.copy(duration = null)
            Mark.Priority -> picked.copy(priority = null)
            Mark.Area -> picked.copy(areaId = null)
        }
        choosing = null
    }

    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clip(RoundedCornerShape(26.dp)).background(C.card)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(start = 18.dp, end = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).padding(vertical = 12.dp)) {
                if (text.isEmpty()) Text(hint, style = T.row, color = C.hint, fontWeight = FontWeight.Medium, maxLines = 1)
                BasicTextField(
                    value = text,
                    onValueChange = { new ->
                        // Enter on a keyboard that writes it instead of sending: it sends too. A pasted list keeps its lines.
                        val enter = new.length == text.length + 1 && new.count { it == '\n' } == text.count { it == '\n' } + 1
                        if (enter) send() else onText(new.take(6500))
                    },
                    textStyle = T.row.copy(fontWeight = FontWeight.Medium), maxLines = 5,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { send() }),
                    visualTransformation = Highlight(if (lines.size == 1) read.single().found.map { it.start to it.end } else emptyList(), text.indexOfFirst { !it.isWhitespace() }),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus).named(hint)
                        .onFocusChanged { focused = it.isFocused },
                )
            }
            Box(Modifier.size(48.dp).clip(CircleShape).named("Guardar").clickable { if (text.isBlank()) focus.requestFocus() else send() }, contentAlignment = Alignment.Center) {
                Box(Modifier.size(36.dp).clip(CircleShape).background(C.ink), contentAlignment = Alignment.Center) {
                    Icon(if (text.isBlank()) I.plus else I.arrowUp, Color.White, 20.dp)
                }
            }
        }
        if (writing) {
            if (tasks.size > 1) Text("Son ${tasks.size} tareas, una por línea.", Modifier.padding(start = 18.dp, bottom = 4.dp), style = T.second)
            val all = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp)   // all in sight: nothing hidden to a side
            when (choosing) {
                null -> FlowRow(all, horizontalArrangement = rowArrangement, verticalArrangement = rowArrangement) {
                    fun name(day: String) = when (day) { today.toString() -> "Hoy"; today.plusDays(1).toString() -> "Mañana"; else -> headerDate(day) }
                    Mark.entries.forEach { kind ->
                        val value = when (kind) {
                            Mark.Day -> shown.day?.let { name(it) }
                            Mark.Time -> shown.startTime?.let { clock(it) }
                            Mark.Duration -> shown.durationMin?.let { durationText(it) }
                            Mark.Priority -> shown.priority.takeIf { it < 4 }?.let { "P$it" }
                            Mark.Area -> store.areas.firstOrNull { it.id == shown.areaId }?.name
                        }
                        val (icon, label) = when (kind) {
                            Mark.Day -> I.calendar to "Fecha"
                            Mark.Time -> I.clock to "Hora"
                            Mark.Duration -> I.hourglass to "Duración"
                            Mark.Priority -> I.flag to "Prioridad"
                            Mark.Area -> I.tag to "Área"
                        }
                        val ink = when {
                            kind == Mark.Priority && value != null -> priorityColor(shown.priority)
                            kind == Mark.Area && value != null -> tone(store.areas.firstOrNull { it.id == shown.areaId }?.color).text
                            else -> C.ink
                        }
                        // The date of an hour is not taken away by itself: first the hour.
                        val removable = value != null && !(kind == Mark.Day && shown.startTime != null && picked.day == null && read.none { q -> q.day != null })
                        QuickButton(icon, value ?: label, value != null, ink, if (removable) ({ remove(kind) }) else null) { choosing = kind }
                    }
                }
                else -> FlowRow(all, horizontalArrangement = rowArrangement, verticalArrangement = rowArrangement) {
                    fun pick(p: Picked) { picked = p; choosing = null; focus.requestFocus(); keyboardControl?.show() }
                    QuickButton(I.back, "", false, C.ink, null, "Volver") { choosing = null }
                    when (choosing) {
                        Mark.Day -> {
                            (0L..6L).forEach { n ->
                                val d = today.plusDays(n).toString()
                                Option(when (n) { 0L -> "Hoy"; 1L -> "Mañana"; else -> shortDay(d) }, shown.day == d) { pick(picked.copy(day = d, noDay = false)) }
                            }
                            Option("Otra fecha", false) {
                                val base = shown.day?.let { LocalDate.parse(it) } ?: today
                                DatePickerDialog(context, { _, y, m, d -> pick(picked.copy(day = LocalDate.of(y, m + 1, d).toString(), noDay = false)) }, base.year, base.monthValue - 1, base.dayOfMonth)
                                    .apply { datePicker.minDate = System.currentTimeMillis() - 1000 }.show()
                            }
                        }
                        Mark.Time -> {
                            Option("Elegir hora", false) {
                                val at = shown.startTime?.let { minutes(it) } ?: ((store.minutesNow() / 60 + 1) % 24 * 60)
                                TimePickerDialog(context, { _, h, m -> pick(picked.copy(time = h * 60 + m)) }, at / 60, at % 60, false).show()
                            }
                            listOf(8, 9, 10, 12, 15, 18, 20).forEach { h -> Option(clockAt(h * 60), shown.startTime == "%02d:00".format(h)) { pick(picked.copy(time = h * 60)) } }
                        }
                        Mark.Duration -> listOf(15, 30, 45, 60, 90, 120, 180, 240).forEach { m -> Option(durationText(m), shown.durationMin == m) { pick(picked.copy(duration = m)) } }
                        Mark.Priority -> (1..4).forEach { p -> Option(if (p == 4) "P4 · Normal" else "P$p", shown.priority == p, priorityColor(p)) { pick(picked.copy(priority = p)) } }
                        Mark.Area -> store.areas.forEach { a -> Option(a.name, shown.areaId == a.id, tone(a.color).text) { pick(picked.copy(areaId = a.id)) } }
                        null -> {}
                    }
                }
            }
        }
    }
}

/** One of the five buttons: what it is, or what it says now, with its × to take it away. */
@Composable
private fun QuickButton(icon: String, text: String, on: Boolean, ink: Color, onRemove: (() -> Unit)?, name: String = text, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(Modifier.defaultMinSize(minHeight = 44.dp).clip(shape).background(if (on) C.bg else C.card).border(1.5.dp, if (on) C.bg else C.line, shape),
        verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.named(name).clickable(onClick = onClick).defaultMinSize(minHeight = 44.dp).padding(start = 10.dp, end = if (onRemove == null) 12.dp else 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, if (on) ink else C.soft, 20.dp)
            if (text.isNotEmpty()) { GapW(6.dp); Text(text, style = T.second, fontWeight = FontWeight.Bold, color = if (on) ink else C.soft, maxLines = 1) }
        }
        if (onRemove != null) Box(Modifier.size(width = 36.dp, height = 44.dp).named("Quitar $text").clickable(onClick = onRemove), contentAlignment = Alignment.Center) { Icon(I.close, C.soft, 16.dp) }
    }
}

@Composable
private fun Option(text: String, selected: Boolean, ink: Color = C.ink, onClick: () -> Unit) {
    Box(Modifier.defaultMinSize(minHeight = 44.dp).clip(RoundedCornerShape(14.dp)).background(if (selected) C.ink else C.bg).clickable(onClick = onClick).padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center) {
        Text(text, style = T.second, fontWeight = FontWeight.Bold, color = if (selected) Color.White else ink, maxLines = 1)
    }
}

/** Marks what was recognized. The letters do not change, so every position is the same. */
private class Highlight(private val spots: List<Pair<Int, Int>>, private val shift: Int) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val out = AnnotatedString.Builder(text)
        spots.forEach { (s, e) ->
            val from = s + shift
            val to = e + shift
            if (from in 0..text.length && to in from..text.length) out.addStyle(SpanStyle(background = C.streakBg, color = C.streakInk), from, to)
        }
        return TransformedText(out.toAnnotatedString(), OffsetMapping.Identity)
    }
}
