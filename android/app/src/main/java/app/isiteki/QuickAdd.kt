@file:OptIn(ExperimentalLayoutApi::class)

package app.isiteki

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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

/** What the person chose with the buttons. It wins over what the text says. `gone`: taken away with its ×. */
data class Picked(val day: String? = null, val time: Int? = null, val duration: Int? = null, val priority: Int? = null, val areaId: String? = null, val gone: Set<Mark> = emptySet())

/**
 * One written line and the buttons, together. `standing` is the date the
 * screen gives by itself (today in Hoy). An hour without a date is for today,
 * or for tomorrow if it already passed. `from` is the task being edited: what
 * nobody touches stays as it was.
 */
fun compose(q: Quick, picked: Picked, standing: String?, today: LocalDate, nowMinutes: Int, from: Task? = null): NewTask {
    fun <V> now(kind: Mark, chosen: V?, said: V?, was: V?): V? = chosen ?: said ?: was.takeIf { kind !in picked.gone }
    val time = now(Mark.Time, picked.time, q.time, from?.startTime?.let { minutes(it) })
    val coming = time?.let { (if (it > nowMinutes) today else today.plusDays(1)).toString() }
    val bare = from != null || Mark.Day in picked.gone   // the screen gives no date
    val day = now(Mark.Day, picked.day, q.day?.toString(), from?.day) ?: when {
        coming != null && (bare || standing == null || standing == today.toString()) -> coming
        bare -> null
        else -> standing
    }
    // A stretch never goes past midnight: then only the hour is kept.
    val duration = now(Mark.Duration, picked.duration, q.duration, from?.durationMin)?.takeIf { time == null || time + it <= 24 * 60 }
        ?: time?.let { minOf(60, (24 * 60 - it) / 15 * 15) }?.takeIf { it in 15..59 }
    return NewTask(q.title, day, time?.let { "%02d:%02d".format(it / 60, it % 60) }, duration,
        now(Mark.Priority, picked.priority, q.priority, from?.priority) ?: 4, now(Mark.Area, picked.areaId, q.areaId, from?.areaId))
}

/** What is being written, besides the text: the buttons, and what was turned back into text. */
class Writing(off: Set<String> = emptySet(), choosing: Mark? = null) {
    var picked by mutableStateOf(Picked())
    var off by mutableStateOf(off)
    var choosing by mutableStateOf(choosing)
    /** The day that came only with the hour chosen ("Ahora"): it goes away with it. */
    private var dayOfHour: String? = null
    fun clear() { picked = Picked(); off = emptySet(); choosing = null; dayOfHour = null }

    /** `day`: the one this hour brings, or null if it brings none. */
    fun withHour(time: Int, day: String?): Picked {
        val own = ownDay()   // chosen by hand before: it stays when the hour goes
        return picked.copy(time = time, day = day ?: own).also { dayOfHour = day.takeIf { it != own } }
    }
    fun withDay(day: String) { picked = picked.copy(day = day); dayOfHour = null }
    private fun ownDay() = picked.day.takeIf { it == null || it != dayOfHour }

    /** Takes away what a button shows: back to text if it came from there. */
    fun remove(kind: Mark, read: List<Quick>) {
        val said = read.flatMap { it.found }.filter { it.kind == kind }.map { it.key }
        off = off + said
        val gone = if (said.isEmpty()) picked.gone + kind else picked.gone
        picked = when (kind) {
            Mark.Day -> picked.copy(day = null, gone = gone).also { dayOfHour = null }
            Mark.Time -> picked.copy(time = null, day = ownDay(), gone = gone).also { dayOfHour = null }
            Mark.Duration -> picked.copy(duration = null, gone = gone)
            Mark.Priority -> picked.copy(priority = null, gone = gone)
            Mark.Area -> picked.copy(areaId = null, gone = gone)
        }
        choosing = null
    }
}

/** Everything a text says, turned off: the title of a task that exists is only its title. */
fun allOff(text: String, today: LocalDate, areas: List<Pair<String, String>>): Set<String> {
    var off = emptySet<String>()
    while (true) off = parseQuick(text, today, areas, off).found.map { it.key }.toSet().ifEmpty { return off } + off
}

/**
 * Where tasks are written. The text may say it all ("Comprar regalo mañana
 * 3pm p1"), or the buttons may. Enter saves, and the keyboard stays for the
 * next one. Several lines are several tasks. `plain`: only the text, as it is,
 * without date nor buttons.
 */
private const val LONGEST = 9000   // 30 lines of 200 letters, with their dates and areas

@Composable
fun QuickAdd(store: Store, hint: String, standing: String?, text: String, onText: (String) -> Unit, atOnce: Boolean = false, plain: Boolean = false, onSend: (List<NewTask>) -> Boolean) {
    val w = remember(standing) { Writing() }
    var focused by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    fun atEnd(s: String) = androidx.compose.ui.text.input.TextFieldValue(s, androidx.compose.ui.text.TextRange(s.length))
    var field by remember { mutableStateOf(atEnd(text)) }
    val writing = focused || text.isNotEmpty()
    // Closing the keyboard ends the writing: the buttons go, unless something is written. Choosing a date or an hour closes it too, and is not that.
    val keyboard = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    var wasOpen by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val keyboardControl = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) { if (atOnce) { focus.requestFocus(); keyboardControl?.show() } }
    LaunchedEffect(keyboard) { if (wasOpen && !keyboard && w.choosing == null) focusManager.clearFocus(); wasOpen = keyboard }
    androidx.activity.compose.BackHandler(focused && !keyboard && !atOnce) { focusManager.clearFocus() }   // a floating keyboard takes no room: back closes the writing too

    val today = store.clockToday
    val areas = store.areas.map { it.id to it.name }
    val lines = quickLines(text)
    val read = remember(text, w.off, today, areas, plain) { lines.map { if (plain) Quick(it) else parseQuick(it, today, areas, w.off) } }
    // Written before midnight and saved after: the day of the screen is never one that passed.
    fun composed(today: LocalDate) = read.map { if (plain) NewTask(it.title) else compose(it, w.picked, standing?.let { d -> maxOf(d, today.toString()) }, today, store.minutesNow()) }
    val tasks = composed(today)
    val one = tasks.singleOrNull()
    // Before anything is written the buttons already show what would be saved.
    val shown = one ?: compose(Quick(""), w.picked, standing, today, store.minutesNow())

    fun clear() { onText(""); w.clear() }
    // Enter may come twice before the field is seen empty: the same words are saved once.
    val sent = remember { arrayOf<String?>(null) }
    androidx.compose.runtime.SideEffect { if (text != sent[0]) sent[0] = null }
    fun send() {
        if (sent[0] == text) return
        val tasks = composed(store.clockToday)   // by the hour it is now, not the one when it was written
        when {
            tasks.isEmpty() -> return
            tasks.size > 30 -> store.notice = "Son ${tasks.size} tareas. Pega hasta 30 a la vez."
            tasks.any { it.title.length > 200 } -> store.notice = "Una tarea lleva hasta 200 letras. Acórtala o pártela en líneas."
            onSend(tasks) -> { sent[0] = text; clear() }   // the field is emptied only when the phone really saved it
        }
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clip(RoundedCornerShape(26.dp)).background(C.card)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(start = 18.dp, end = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).padding(vertical = 12.dp)) {
                if (text.isEmpty()) Text(hint, style = T.row, color = C.hint, fontWeight = FontWeight.Medium, maxLines = 1)
                BasicTextField(
                    value = if (field.text == text) field else atEnd(text),   // text that came from elsewhere: go on writing after it
                    onValueChange = { value ->
                        val new = value.text
                        // Enter on a keyboard that writes it instead of sending: it sends too. A pasted list keeps its lines.
                        val enter = new.length == text.length + 1 && new.count { it == '\n' } == text.count { it == '\n' } + 1
                        if (enter) send()
                        else if (new.length > LONGEST) store.notice = "Es demasiado texto de una vez. Pégalo por partes."   // never cut in silence
                        else { field = value; onText(new) }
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
            if (plain) Text("Va a tu Inbox. Para ponerle fecha, desbloquea.", Modifier.padding(start = 18.dp, end = 18.dp, bottom = 14.dp), style = T.second)
            else TaskButtons(store, w, read, shown, Modifier.padding(start = 12.dp, end = 12.dp, bottom = 8.dp), line = true) { focus.requestFocus(); keyboardControl?.show() }
        }
    }
}

/** Fecha · Hora · Duración · Prioridad · Área: the same five where a task is written and where it is edited. `line`: in one row that slides, so what was written before stays in sight. */
@Composable
fun TaskButtons(store: Store, w: Writing, read: List<Quick>, shown: NewTask, modifier: Modifier = Modifier, editing: String? = null, line: Boolean = false, onPicked: () -> Unit = {}) {
    val context = LocalContext.current
    val today = store.clockToday
    var areas by remember { mutableStateOf(false) }
    if (areas) AreasSheet(store) { areas = false }
    // The one chosen for this task may have just been deleted: saving with it would be refused.
    androidx.compose.runtime.LaunchedEffect(store.areas) { if (store.savedAt > 0 && w.picked.areaId != null && store.areaById(w.picked.areaId) == null) w.picked = w.picked.copy(areaId = null) }
    fun pick(p: Picked) { w.picked = p; w.choosing = null; onPicked() }
    val slide = rememberScrollState()
    val choices = androidx.compose.runtime.key(w.choosing) { rememberScrollState() }   // each list of options from its beginning; the five, where they were left
    val buttons: @Composable () -> Unit = {
        if (w.choosing != null) QuickButton(I.back, "", false, C.ink, null, "Volver") { w.choosing = null }
        when (w.choosing) {
            null -> Mark.entries.forEach { kind ->
                val value = when (kind) {
                    Mark.Day -> shown.day?.let { dayLabel(it, today) }
                    Mark.Time -> shown.startTime?.let { clock(it) }
                    Mark.Duration -> shown.durationMin?.let { durationText(it) }
                    Mark.Priority -> shown.priority.takeIf { it < 4 }?.let { priorityName(it) }
                    Mark.Area -> store.areas.firstOrNull { it.id == shown.areaId }?.name
                }
                val (icon, label) = when (kind) {
                    Mark.Day -> I.calendar to "Fecha"
                    Mark.Time -> I.clock to "Hora"
                    Mark.Duration -> I.hourglass to "Duración"
                    Mark.Priority -> I.flag to "Prioridad"
                    Mark.Area -> (if (value != null) I.area(store.areaById(shown.areaId)?.icon) else I.tag) to "Área"
                }
                val ink = when {
                    kind == Mark.Area && value != null -> tone(store.areas.firstOrNull { it.id == shown.areaId }?.color).text
                    else -> C.ink
                }
                // The date of an hour is not taken away by itself: first the hour.
                val removable = value != null && !(kind == Mark.Day && shown.startTime != null && w.picked.day == null && read.none { q -> q.day != null })
                QuickButton(icon, value ?: label, value != null, ink, if (removable) ({ w.remove(kind, read) }) else null, name = if (kind == Mark.Priority && value != null) "Prioridad ${value.lowercase()}" else value ?: label, dot = shown.priority.takeIf { kind == Mark.Priority && value != null }) { w.choosing = kind }
            }
            Mark.Day -> {
                (0L..6L).forEach { n ->
                    val d = today.plusDays(n).toString()
                    Option(when (n) { 0L -> "Hoy"; 1L -> "Mañana"; else -> shortDay(d) }, shown.day == d) { w.withDay(d); w.choosing = null; onPicked() }
                }
                Option("Otra fecha", false) {
                    val base = shown.day?.let { LocalDate.parse(it) } ?: today
                    DatePickerDialog(context, { _, y, m, d -> w.withDay(LocalDate.of(y, m + 1, d).toString()); w.choosing = null; onPicked() }, base.year, base.monthValue - 1, base.dayOfMonth)
                        .apply { datePicker.minDate = System.currentTimeMillis() - 1000 }.show()
                }
                // An hour needs its day: both go.
                if (shown.day != null) Option("Sin fecha", false) { w.remove(Mark.Time, read); w.remove(Mark.Day, read); w.picked = w.picked.copy(gone = w.picked.gone + Mark.Time + Mark.Day); onPicked() }
            }
            Mark.Time -> {
                val now = store.minutesNow()
                // One of a day that passed gets an hour of today, or of tomorrow if it is too late for that.
                val past = shown.day != null && shown.day < today.toString()
                val day = if (shown.day == null || past) today.toString() else shown.day
                val forToday = day == today.toString()
                fun dayWith(m: Int, soon: Boolean = false) = if (soon || past && m > now) today.toString() else if (past) today.plusDays(1).toString() else null
                hourIdeas(if (forToday) now else null, store.tasks.taken(day, editing), shown.durationMin ?: 60).forEachIndexed { i, m ->
                    // "Ahora" is today even if it is saved a minute late.
                    val soon = forToday && i == 0
                    Option((if (soon) "Ahora · " else "") + clockAt(m), shown.startTime?.let { minutes(it) } == m && !past) { pick(w.withHour(m, dayWith(m, soon))) }
                }
                Option("Otra hora", false) {
                    val at = shown.startTime?.let { minutes(it) } ?: ((store.minutesNow() / 60 + 1) % 24 * 60)
                    TimePickerDialog(context, { _, h, m -> pick(w.withHour(h * 60 + m, dayWith(h * 60 + m))) }, at / 60, at % 60, false).show()
                }
            }
            Mark.Duration -> listOf(15, 30, 45, 60, 90, 120, 180, 240).forEach { m -> Option(durationText(m), shown.durationMin == m) { pick(w.picked.copy(duration = m)) } }
            Mark.Priority -> (1..4).forEach { n -> Option(priorityName(n), shown.priority == n, dot = n) { pick(w.picked.copy(priority = n)) } }
            Mark.Area -> {
                val each: @Composable (Area) -> Unit = { a -> Option(a.name, shown.areaId == a.id, tone(a.color).text, icon = a.icon) { pick(w.picked.copy(areaId = a.id)) } }
                // Many in one single line are far away: then two lines, that slide together.
                if (line && store.areas.size > 6) Column(verticalArrangement = rowArrangement) { store.areas.chunked((store.areas.size + 1) / 2).forEach { half -> Row(horizontalArrangement = rowArrangement) { half.forEach { each(it) } } } }
                else store.areas.forEach { each(it) }
                if (store.areas.isEmpty()) Option("Crear un área", false, C.soft) { areas = true }   // to change them: Perfil, one single place
            }
        }
    }
    if (line) Row(Modifier.fillMaxWidth().horizontalScroll(if (w.choosing == null) slide else choices).then(modifier), rowArrangement) { buttons() }
    else FlowRow(modifier.fillMaxWidth(), horizontalArrangement = rowArrangement, verticalArrangement = rowArrangement) { buttons() }   // all in sight
}

/** One of the five buttons: what it is, or what it says now, with its × to take it away. */
@Composable
private fun QuickButton(icon: String, text: String, on: Boolean, ink: Color, onRemove: (() -> Unit)?, name: String = text, dot: Int? = null, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(Modifier.defaultMinSize(minHeight = 48.dp).clip(shape).background(if (on) C.bg else C.card).border(1.5.dp, if (on) C.bg else C.line, shape),
        verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.named(name).clickable(onClick = onClick).defaultMinSize(minHeight = 48.dp).padding(start = 10.dp, end = if (onRemove == null) 12.dp else 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (dot != null) PriorityDot(dot) else Icon(icon, if (on) ink else C.soft, 20.dp)
            if (text.isNotEmpty()) { GapW(6.dp); Text(text, style = T.second, fontWeight = FontWeight.Bold, color = if (on) ink else C.soft, maxLines = 1) }
        }
        if (onRemove != null) Box(Modifier.size(width = 44.dp, height = 48.dp).named("Quitar $text").clickable(onClick = onRemove), contentAlignment = Alignment.Center) { Icon(I.close, C.soft, 16.dp) }
    }
}

@Composable
private fun Option(text: String, selected: Boolean, ink: Color = C.ink, dot: Int? = null, icon: String? = null, onClick: () -> Unit) {
    Box(Modifier.defaultMinSize(minHeight = 48.dp).clip(RoundedCornerShape(14.dp)).background(if (selected) C.ink else C.bg).clickable(onClick = onClick).padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (dot != null) { PriorityDot(dot); GapW() }
            if (icon != null) { AreaIcon(icon, if (selected) Color.White else ink, 20.dp); GapW(6.dp) }
            Text(text, style = T.second, fontWeight = FontWeight.Bold, color = if (selected) Color.White else ink, maxLines = 1)
        }
    }
}

/** Marks what was recognized. The letters do not change, so every position is the same. */
class Highlight(private val spots: List<Pair<Int, Int>>, private val shift: Int) : VisualTransformation {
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
