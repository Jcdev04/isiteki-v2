@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package app.isiteki

import android.app.TimePickerDialog
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

// The habits on screen (spec 23). What each one means and how it is counted is in HabitRules.kt.

/** The ones the areas do not have. Tabler, as strokes. */
private val PATHS = mapOf(
    "moon" to "M12 3c.132 0 .263 0 .393 0a7.5 7.5 0 0 0 7.92 12.446a9 9 0 1 1 -8.313 -12.454z",
    "focus" to "M4 8v-2a2 2 0 0 1 2 -2h2M4 16v2a2 2 0 0 0 2 2h2M16 4h2a2 2 0 0 1 2 2v2M16 20h2a2 2 0 0 0 2 -2v-2M12 12m-2 0a2 2 0 1 0 4 0a2 2 0 1 0 -4 0",
    "wallet" to "M17 8v-3a1 1 0 0 0 -1 -1h-10a2 2 0 0 0 0 4h12a1 1 0 0 1 1 1v3M19 16v3a1 1 0 0 1 -1 1h-12a2 2 0 0 1 -2 -2v-12M20 12v4h-4a2 2 0 0 1 0 -4h4",
    "calendar" to I.calendar, "pencil" to I.pencil, "sun" to I.sun,
    "mic" to "M9 5a3 3 0 0 1 6 0v5a3 3 0 0 1 -6 0zM5 10a7 7 0 0 0 14 0M8 21h8M12 17v4",
    "water" to "M7.502 19.423c2.602 2.105 6.395 2.105 8.996 0c2.602 -2.105 3.262 -5.708 1.566 -8.546l-4.89 -7.26c-.42 -.625 -1.287 -.803 -1.936 -.397a1.376 1.376 0 0 0 -.41 .397l-4.893 7.26c-1.695 2.838 -1.035 6.441 1.567 8.546z",
    "run" to "M13 4m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0M4 17l5 1l.75 -1.5M15 21v-4l-4 -3l1 -6M7 12v-3l5 -1l3 3l3 1",
    "calm" to "M12 4m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0M4 20h4l1.5 -3M17 20l-1 -5h-5l1 -7M4 10l4 -1l4 -1l4 1.5l4 1.5",
    "pill" to "M4.5 12.5l8 -8a4.94 4.94 0 0 1 7 7l-8 8a4.94 4.94 0 0 1 -7 -7M8.5 8.5l7 7",
    "teeth" to "M12 5.5c-1.074 -.586 -2.583 -1.5 -4 -1.5c-2.1 0 -4 1.247 -4 5c0 4.899 1.056 8.41 2.671 10.537c.573 .756 1.97 .521 2.567 -.236c.398 -.505 .819 -1.439 1.262 -2.801c.292 -.771 .892 -1.504 1.5 -1.5c.602 0 1.21 .737 1.5 1.5c.443 1.362 .864 2.295 1.262 2.8c.597 .759 2 .993 2.567 .237c1.615 -2.127 2.671 -5.637 2.671 -10.537c0 -3.74 -1.908 -5 -4 -5c-1.423 0 -2.92 .911 -4 1.5z",
    "food" to "M4 3v6a3 3 0 0 0 6 0v-6M7 3v18M17 21v-8M17 13c-2 0 -3 -2 -3 -5s1 -5 3 -5s3 2 3 5s-1 5 -3 5",
    "plant" to "M7 15h10v4a2 2 0 0 1 -2 2h-6a2 2 0 0 1 -2 -2zM12 9a6 6 0 0 0 -6 -6h-3v2a6 6 0 0 0 6 6h3M12 11a6 6 0 0 1 6 -6h3v1a6 6 0 0 1 -6 6h-3M12 15v-6",
    "language" to "M4 5h7M9 3v2c0 4.418 -2.239 8 -5 8M5 9c0 2.144 2.952 3.908 6.7 4M12 20l4 -9l4 9M19.1 18h-6.2",
    "ban" to "M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0M5.7 5.7l12.6 12.6",
)
private val KNOWN = HABIT_ICONS.map { it.key }.toSet()

/** The drawing of a habit: a line, or an emoji. One of a newer app: a star. */
@Composable
private fun Glyph(icon: String, color: Color, size: Dp, faded: Boolean = false) {
    if (isEmoji(icon)) Text(icon, fontSize = with(LocalDensity.current) { (size * 0.9f).toSp() }, color = Color.Black.copy(alpha = if (faded) 0.45f else 1f), maxLines = 1)
    else Icon(PATHS[icon] ?: I.area(if (icon in KNOWN) icon else "star"), color, size)
}

private val QUIET = Color(0xFFE6E9F0)   // not marked: there, and asking for nothing
private val BLUE = tone("blue")

private fun said(d: Did?) = when (d) { Did.Full -> "Completo"; Did.Half -> "Una parte"; null -> "Sin marcar" }

/** Gray, half filled, or whole with its color. The mark goes beside it too: it is never said with color alone. */
@Composable
private fun Circle(h: Habit, size: Dp = 42.dp) {
    val t = tone(h.color)
    val full by animateFloatAsState(if (h.did == Did.Full) 1f else 0f, tween(220), label = "full")
    val beat = remember { Animatable(1f) }
    var was by remember { mutableStateOf(h.did) }
    // Only when it is made whole in front of the person. With the animations of the phone off, it does not move.
    LaunchedEffect(h.did) { val before = was; was = h.did; if (h.did == Did.Full && before != Did.Full) { beat.animateTo(1.16f, tween(140)); beat.animateTo(1f, tween(200)) } }
    Box(Modifier.size(size + 6.dp, size + 2.dp)) {
        Box(Modifier.align(Alignment.TopCenter).size(size).scale(beat.value).clip(CircleShape).drawBehind {
            drawRect(lerp(QUIET, t.strong, full))
            if (h.did == Did.Half) drawRect(lerp(t.soft, t.strong, 0.22f), Offset(0f, this.size.height / 2), Size(this.size.width, this.size.height / 2))
        }, contentAlignment = Alignment.Center) { Glyph(h.icon, if (h.did == Did.Half) t.text else lerp(C.hint, Color.White, full), size * 0.52f, faded = h.did == null) }
        if (h.did != null) Box(Modifier.align(Alignment.BottomEnd).size(19.dp).clip(CircleShape).background(Color.White).padding(2.dp).clip(CircleShape).background(t.strong), contentAlignment = Alignment.Center) {
            Icon(if (h.did == Did.Full) I.check else "M6 12h12", Color.White, 12.dp)
        }
    }
}

/** All in one line: what fits, and how many are left. They never change places when marked. */
@Composable
fun HabitRow(habits: List<Habit>, onOne: (Habit) -> Unit, onMore: () -> Unit) = BoxWithConstraints(Modifier.fillMaxWidth()) {
    val places = (maxWidth / (47.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.8f))).toInt().coerceIn(2, 7)
    val shown = circlesShown(habits.size, places)
    @Composable fun Place(name: String, label: String, onClick: () -> Unit, drawing: @Composable () -> Unit) =
        Column(Modifier.clip(RoundedCornerShape(14.dp)).named(name).clickable(role = Role.Button, onClick = onClick).fillMaxWidth().heightIn(min = 66.dp).padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            drawing()
            Gap(3.dp)
            Text(label, style = T.small.copy(fontSize = 11.5.sp, lineHeight = 15.sp, letterSpacing = (-0.2).sp), color = C.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    Row(Modifier.fillMaxWidth()) {
        habits.take(shown).forEach { h -> key(h.id) { Box(Modifier.weight(1f)) { Place("${h.name}. ${said(h.did)}", h.name, { onOne(h) }) { Circle(h) } } } }
        val rest = habits.size - shown
        if (rest > 0) Box(Modifier.weight(1f)) { Place("Ver $rest más", "Más", onMore) { Box(Modifier.size(48.dp, 44.dp), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(BLUE.soft), contentAlignment = Alignment.Center) { Text("+$rest", style = T.row.copy(fontSize = with(LocalDensity.current) { 16.dp.toSp() }), color = BLUE.text, maxLines = 1, softWrap = false) }
        } } }
        val free = places - shown - (if (rest > 0) 1 else 0)
        if (free > 0) Spacer(Modifier.weight(free.toFloat()))   // few of them stay together, and do not spread over the line
    }
}

/** What is open over the screen: one habit to mark, or a whole day. Marked from the day, it comes back to the day. */
class Opened {
    /** Which one, and of what day: if midnight passes with it open, it is still of its day. */
    var one by mutableStateOf<Pair<String, String>?>(null)
    var day by mutableStateOf<String?>(null)
}

@Composable
fun HabitSheets(store: Store, open: Opened, onPlan: () -> Unit) {
    val today = store.clockToday
    val day = open.day ?: today.toString()
    fun touch(h: Habit) { if (h.plan) { open.day = null; onPlan() } else open.one = h.id to day }
    val (id, its) = open.one ?: (null to day)
    val one = if (id == null) null else store.habitsOf(its)?.firstOrNull { it.id == id }
    LaunchedEffect(id, its) { if (id != null && one == null) store.lookHabits(its) }
    if (one != null) MarkSheet(one, if (its == today.toString()) null else dayTitle(its, today), onClose = { open.one = null }) { store.mark(one.id, its, it) }
    else if (open.day != null) DaySheet(store, day, { open.day = it }, ::touch) { open.day = null }
}

/** The card at the end of Hoy. */
@Composable
fun HabitsCard(store: Store, onAll: () -> Unit, onPlan: () -> Unit) {
    val open = remember { Opened() }
    Card {
        Row(Modifier.fillMaxWidth().clickable(onClickLabel = "Ver tus hábitos", onClick = onAll).heightIn(min = 48.dp).padding(start = 16.dp, end = 14.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Hábitos", Modifier.weight(1f), style = T.row.copy(fontSize = 17.sp))
            Icon(I.next, C.soft, 20.dp)
        }
        Box(Modifier.padding(start = 10.dp, end = 10.dp, bottom = 8.dp)) { HabitRow(store.habitsToday, { if (it.plan) onPlan() else open.one = it.id to store.clockToday.toString() }) { open.day = store.clockToday.toString() } }
    }
    HabitSheets(store, open, onPlan)
}

/** How one went. Touching an answer keeps it and closes: two touches in all. */
@Composable
private fun MarkSheet(h: Habit, whenText: String?, onClose: () -> Unit, onMark: (Did?) -> Boolean) {
    val haptic = LocalHapticFeedback.current
    Sheet(h.name, listOfNotNull(whenText, h.goal).joinToString(" · "), onClose = onClose) {
        listOf(Did.Full to h.goal, Did.Half to h.minimum.ifEmpty { "Hiciste algo, aunque no todo" }, null to "Todavía no").forEach { (d, text) ->
            val on = h.did == d
            val shape = RoundedCornerShape(18.dp)
            Row(Modifier.fillMaxWidth().heightIn(min = 68.dp).clip(shape).background(if (on && d != null) tone(h.color).soft else C.bg).then(if (on) Modifier.border(2.dp, if (d == null) C.hint else tone(h.color).strong, shape) else Modifier)
                .selectable(on, role = Role.RadioButton) { if (d == Did.Full && !on) haptic.performHapticFeedback(HapticFeedbackType.Confirm); if (on || onMark(d)) onClose() }.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Circle(h.copy(did = d)); GapW()
                Column(Modifier.weight(1f)) {
                    Text(if (d == Did.Half && h.minimum.isEmpty()) "Hice una parte" else said(d), style = T.row)
                    Text(text, style = T.second, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Gap(8.dp)
        }
    }
}

private fun dayTitle(day: String, today: LocalDate) = when (day) { today.toString() -> "Hoy"; today.minusDays(1).toString() -> "Ayer"; else -> longDate(day).replaceFirstChar { it.uppercase() } }

private fun countText(d: HabitDay) = "${d.full} de ${d.of} " + (if (d.of == 1) "completo" else "completos") + (if (d.half > 0) " · ${d.half} " + (if (d.half == 1) "parcial" else "parciales") else "")

/** One day, habit by habit, as it was asked then. The days that are over are only looked at; yesterday, until noon, not yet. */
@Composable
private fun DaySheet(store: Store, day: String, onDay: (String) -> Unit, onOne: (Habit) -> Unit, onClose: () -> Unit) {
    val today = store.clockToday
    val list = store.habitsOf(day)
    val may = canMark(day, today, store.minute)
    val date = LocalDate.parse(day)
    LaunchedEffect(day, store.offline) { if (day != today.toString()) store.lookHabits(day) }
    Sheet(null, onClose = onClose) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(dayTitle(day, today), style = T.inner)
                Text(if (list == null) "" else if (list.isEmpty()) "Día de descanso" else list.counted(day).let { "${percent(it.share)} % · " + countText(it) }, style = T.second)
            }
            Arrow(I.back, "El día anterior", store.habits?.firstDay?.let { day > it } == true) { onDay(date.minusDays(1).toString()) }
            Arrow(I.next, "El día siguiente", day < today.toString()) { onDay(date.plusDays(1).toString()) }
        }
        Gap()
        if (list == null) Text(if (store.offline) "Sin conexión. Ese día se verá al volver." else "Buscando ese día…", Modifier.padding(vertical = 20.dp), style = T.second)
        else if (list.isEmpty()) Text("No tocaba ningún hábito.", Modifier.padding(vertical = 20.dp), style = T.second)
        else list.forEach { h -> key(h.id) {
            val touch = may && (!h.plan || day == today.toString())
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).then(if (touch) Modifier.clickable { onOne(h) } else Modifier).heightIn(min = 62.dp).padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Circle(h); GapW()
                Column(Modifier.weight(1f)) {
                    Text(h.name, style = T.row, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(h.goal, style = T.small, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                GapW()
                Text(said(h.did), style = T.small, color = if (h.did == null) C.hint else tone(h.color).text)
                if (touch) Icon(I.next, C.hint, 18.dp)
            }
        } }
        if (may && day != today.toString() && !list.isNullOrEmpty()) { Gap(4.dp); Text("Lo de ayer se puede marcar hasta el mediodía.", style = T.small) }
    }
}

@Composable
private fun Arrow(icon: String, name: String, on: Boolean, onClick: () -> Unit) =
    Box(Modifier.size(48.dp).clip(CircleShape).named(name).clickable(enabled = on, onClick = onClick), contentAlignment = Alignment.Center) { Icon(icon, if (on) C.ink else C.line) }

// -------------------------------------------------------------- the tab

@Composable
fun HabitsScreen(store: Store, asked: String?, onAsked: () -> Unit, onManage: () -> Unit, onPlan: () -> Unit) {
    val habits = store.habits
    val open = remember { Opened() }
    // Its notice was touched: that one, and of the day it was of while it can be marked.
    LaunchedEffect(asked, habits == null) {
        if (asked != null && habits != null) { open.day = null; open.one = asked.substringBefore(' ') to asked.substringAfter(' ').takeIf { canMark(it, store.clockToday, store.minute) }.let { it ?: store.clockToday.toString() }; onAsked() }
    }
    var form by remember { mutableStateOf<HabitSetup?>(null) }
    var making by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Header("Hábitos", if (store.today.isEmpty()) null else headerDate(store.clockToday.toString())) {
            if (habits != null) Box(Modifier.size(48.dp).clip(CircleShape).background(C.ink).named("Crear un hábito").clickable { form = null; making = true }, contentAlignment = Alignment.Center) { Icon(I.plus, Color.White) }
        }
        if (habits == null) {
            if (store.offline || store.loading || store.today.isEmpty()) NothingYet(store) else Text("Todavía no se pueden ver: falta actualizar el servicio.", Modifier.padding(24.dp), style = T.second)
            return@Column
        }
        Screen {
            if (habits.all.isEmpty()) {
                Empty(R.drawable.teki_libre, "Empieza con uno", "Algo pequeño que quieras repetir. Toca una idea y ajústala, o crea el tuyo con +.")
                Gap()
                Ideas(habits) { form = it; making = true }
            } else {
                TodayCard(store, open, onPlan)
                Gap()
                ConstancyCard(store, habits) { open.day = it }
                Gap()
                Card { SettingRow(I.sliders, "Mis hábitos", habits.all.count { it.active }.let { if (it == 1) "1 activo" else "$it activos" }, onClick = onManage) }
            }
        }
    }
    HabitSheets(store, open, onPlan)
    if (making) HabitSheet(store, null, form) { making = false }
}

@Composable
private fun TodayCard(store: Store, open: Opened, onPlan: () -> Unit) = Card(big = true) {
    val list = store.habitsToday
    val d = list.counted("")
    if (list.isEmpty()) Column(Modifier.padding(20.dp)) { Text("Día de descanso", style = T.row.copy(fontSize = 18.sp)); Text("Hoy no toca ningún hábito.", style = T.second) }
    else {
        // With big letters the words go under the ring, and not in a narrow column.
        FlowRow(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            val share by animateFloatAsState(d.share, tween(350), label = "share")
            val big = LocalDensity.current.fontScale.coerceIn(1f, 1.5f)
            Box(Modifier.size(72.dp * big).named("${percent(d.share)} por ciento").drawBehind {
                val w = 8.dp.toPx()
                val at = Offset(w / 2, w / 2); val s = Size(size.width - w, size.height - w)
                drawArc(BLUE.soft, 0f, 360f, false, at, s, style = Stroke(w))
                if (share > 0f) drawArc(BLUE.strong, -90f, 360f * share, false, at, s, style = Stroke(w, cap = StrokeCap.Round))
            }, contentAlignment = Alignment.Center) { Text("${percent(d.share)} %", style = T.row) }
            Column {
                Text(if (d.full == d.of) "Todo por hoy" else "Mi progreso de hoy", style = T.row.copy(fontSize = 18.sp, lineHeight = 24.sp))
                Text(countText(d), style = T.second)
            }
        }
        Box(Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp)) { HabitRow(list, { if (it.plan) onPlan() else open.one = it.id to store.clockToday.toString() }) { open.day = store.clockToday.toString() } }
    }
}

/** How it goes over the days: the average of the ones that are over, the line, and the way to any other date. */
@Composable
private fun ConstancyCard(store: Store, habits: Habits, onDetail: (String) -> Unit) = Card(big = true) {
    val today = store.clockToday
    var span by rememberSaveable { mutableStateOf(7) }
    var picked by rememberSaveable { mutableStateOf<String?>(null) }   // null: today, also once it is another day
    var choosing by remember { mutableStateOf(false) }
    val day = picked?.let { LocalDate.parse(it) } ?: today
    // A date that is not among the days drawn: they end there.
    val to = if (day > today.minusDays(span.toLong())) today else day
    LaunchedEffect(to, store.offline) { if (to != today) store.lookHabits(to.toString(), to.toString()) }
    val days = store.habitDays
    val drawn = days.drawn(to, span, today)
    val average = days.average(to, span, today)
    Column(Modifier.padding(16.dp)) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically) {
            Text("Constancia", style = T.row.copy(fontSize = 18.sp))
            Row(Modifier.clip(RoundedCornerShape(16.dp)).background(C.bg).padding(3.dp)) {
                listOf(7, 30).forEach { n -> Box(Modifier.heightIn(min = 42.dp).clip(RoundedCornerShape(13.dp)).background(if (span == n) C.card else C.bg).selectable(span == n, role = Role.RadioButton) { span = n }.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                    Text("$n días", style = T.small, fontWeight = FontWeight.Bold, color = if (span == n) C.ink else C.soft)
                } }
            }
        }
        if (drawn.isEmpty() && average == null) Text(if (to == today) "Tu gráfico aparecerá con los primeros registros." else if (store.offline) "Sin conexión. Esas fechas se verán al volver." else "Sin registros en esas fechas.", Modifier.padding(vertical = 24.dp), style = T.second)
        else {
            if (average != null) Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${average.first} %", style = T.screen); GapW(10.dp)
                Text(if (average.second == 1) "Promedio de 1 día ya cerrado" else "Promedio de ${average.second} días ya cerrados", Modifier.weight(1f), style = T.second)
            } else Text("El promedio sale mañana, con el primer día cerrado.", style = T.second)
            Gap(8.dp)
            Chart(drawn, to, span, day, today) { picked = it.takeIf { d -> d != today.toString() } }
        }
        Gap(4.dp)
        Box(Modifier.fillMaxWidth().height(1.dp).background(C.line))
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.named("Elegir fecha. Ahora: ${dayTitle(day.toString(), today)}").clickable { choosing = true }.heightIn(min = 48.dp).padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(I.calendar, BLUE.text, 22.dp); GapW()
                Text(dayLabel(day.toString(), today).let { if (day == today.minusDays(1)) "Ayer" else it }, style = T.second, fontWeight = FontWeight.Bold, color = BLUE.text)
            }
            if (picked != null) Quiet("Hoy", C.soft, Modifier.named("Volver a hoy")) { picked = null }
            val its = days.firstOrNull { it.day == day.toString() }?.takeIf { it.of > 0 }
            Row(Modifier.clickable { onDetail(day.toString()) }.heightIn(min = 48.dp).padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text((if (its != null) "${percent(its.share)} % · " else "") + "Detalle", style = T.second, fontWeight = FontWeight.Bold, color = BLUE.text)
                GapW(4.dp); Icon(I.next, BLUE.text, 18.dp)
            }
        }
    }
    if (choosing) DateSheet(habits.firstDay?.let { LocalDate.parse(it) } ?: today, day, today, { choosing = false }) { choosing = false; picked = it.takeIf { d -> d != today }?.toString() }
}

private val months3 = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")

/** From 0 to 100, always. Touching it goes to the nearest day that has something. */
@Composable
private fun Chart(days: List<HabitDay>, to: LocalDate, span: Int, picked: LocalDate, today: LocalDate, onPick: (String) -> Unit) {
    val measure = rememberTextMeasurer()
    val small = T.small.copy(fontSize = 11.sp, lineHeight = 14.sp, color = C.hint)
    val from = to.minusDays(span - 1L)
    val now = rememberUpdatedState(Triple(days, from, onPick))
    val tall = LocalDensity.current.fontScale.coerceIn(1f, 1.4f)
    Canvas(Modifier.fillMaxWidth().height(170.dp * tall)
        .named("Gráfico de $span días. " + days.takeLast(7).joinToString(". ") { "${dayTitle(it.day, today)}: ${percent(it.share)} por ciento" } + ". Para otra fecha usa el botón de calendario.")
        .pointerInput(span) {
            detectTapGestures { p ->
                val (list, first, pick) = now.value
                val left = 44.dp.toPx()
                val at = (p.x - left) / ((size.width - left - 10.dp.toPx()) / (span - 1))
                list.minByOrNull { kotlin.math.abs(LocalDate.parse(it.day).toEpochDay() - first.toEpochDay() - at) }?.let { pick(it.day) }
            }
        }) {
        val left = 44.dp.toPx(); val right = size.width - 10.dp.toPx()
        val top = 10.dp.toPx(); val bottom = size.height - 26.dp.toPx() * tall
        val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
        fun x(day: LocalDate) = left + (right - left) * (day.toEpochDay() - from.toEpochDay()) / (span - 1)
        fun y(share: Float) = bottom - (bottom - top) * share
        listOf(1f, 0.5f, 0f).forEach { s ->
            drawLine(C.line, Offset(left, y(s)), Offset(right, y(s)), 1.5.dp.toPx(), pathEffect = dash)
            val t = measure.measure("${percent(s)} %", small); drawText(t, topLeft = Offset(left - 8.dp.toPx() - t.size.width, y(s) - t.size.height / 2))
        }
        // Five dates at most, the last one always.
        val step = if (span == 7) (if (tall > 1.2f) 3 else 2) else 7
        (0 until span step step).map { to.minusDays(it.toLong()) }.forEach { d ->
            val t = measure.measure(if (d == today) "Hoy" else if (d.dayOfMonth <= step || d.minusDays(step.toLong()) < from) "${d.dayOfMonth} ${months3[d.monthValue - 1]}" else "${d.dayOfMonth}", small)
            drawText(t, topLeft = Offset((x(d) - t.size.width / 2).coerceAtMost(size.width - t.size.width), bottom + 8.dp.toPx()))
        }
        val points = days.map { Offset(x(LocalDate.parse(it.day)), y(it.share)) }
        if (points.size > 1) {
            val line = Path().apply { points.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) } }
            drawPath(Path().apply { addPath(line); lineTo(points.last().x, bottom); lineTo(points.first().x, bottom); close() }, Brush.verticalGradient(listOf(BLUE.strong.copy(alpha = 0.20f), Color.Transparent), top, bottom))
            drawPath(line, BLUE.strong, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        if (points.size < 12) points.forEach { drawCircle(BLUE.strong, 3.5.dp.toPx(), it) }
        days.indexOfFirst { it.day == picked.toString() }.takeIf { it >= 0 }?.let { i ->
            drawLine(BLUE.strong.copy(alpha = 0.5f), Offset(points[i].x, top), Offset(points[i].x, bottom), 1.5.dp.toPx(), pathEffect = dash)
            drawCircle(BLUE.strong.copy(alpha = 0.18f), 11.dp.toPx(), points[i]); drawCircle(BLUE.strong, 5.dp.toPx(), points[i])
        }
    }
}

/** A month at a time, from the first day there is to today. */
@Composable
private fun DateSheet(first: LocalDate, picked: LocalDate, today: LocalDate, onClose: () -> Unit, onPick: (LocalDate) -> Unit) = Sheet("Elegir fecha", onClose = onClose) {
    var month by remember { mutableStateOf(picked.withDayOfMonth(1)) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Arrow(I.back, "El mes anterior", month > first) { month = month.minusMonths(1) }
        Text(longDate(month.toString()).substringAfterLast(" ").replaceFirstChar { it.uppercase() } + " ${month.year}", Modifier.weight(1f), style = T.row.copy(fontSize = 18.sp), textAlign = TextAlign.Center)
        Arrow(I.next, "El mes siguiente", month.plusMonths(1) <= today) { month = month.plusMonths(1) }
    }
    Row { listOf("L", "M", "X", "J", "V", "S", "D").forEach { Text(it, Modifier.weight(1f).padding(vertical = 6.dp), style = T.small, textAlign = TextAlign.Center) } }
    val before = month.dayOfWeek.value - 1
    (0 until (before + month.lengthOfMonth() + 6) / 7).forEach { week ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            (0..6).forEach { i ->
                val n = week * 7 + i - before + 1
                val d = if (n in 1..month.lengthOfMonth()) month.withDayOfMonth(n) else null
                val may = d != null && d in first..today
                val on = d == picked
                Box(Modifier.weight(1f).heightIn(min = 48.dp).padding(vertical = 2.dp).clip(RoundedCornerShape(12.dp)).background(if (on) BLUE.strong else if (may) BLUE.soft.copy(alpha = 0.55f) else Color.Transparent)
                    .then(if (d != null && may) Modifier.named(longDate(d.toString())).selectable(on, role = Role.Button) { onPick(d) } else Modifier), contentAlignment = Alignment.Center) {
                    if (d != null) Text("$n", style = T.second, fontWeight = if (may) FontWeight.Bold else FontWeight.Medium, color = if (on) Color.White else if (may) BLUE.text else C.hint.copy(alpha = 0.6f))
                }
            }
        }
    }
    Gap()
    EdgeButton("Volver a hoy") { onPick(today) }
}

// --------------------------------------------------- mine, and the form

private fun idea(name: String, goal: String, minimum: String, color: String, icon: String, plan: Boolean = false) =
    HabitSetup(Habit("", name, icon, color, plan, goal, minimum), (1..7).toSet(), true, "none", null, null)
/** The ones Jesús wrote. None is made by itself. */
private val HABIT_IDEAS = listOf(
    idea("Sueño", "Dormir 7 horas", "Acostarme a mi hora", "purple", "moon"), idea("Foco", "25 minutos sin distraerme", "10 minutos", "blue", "focus"),
    idea("Leer", "Leer 20 minutos", "Una página", "green", "book"), idea("Moverme", "30 minutos de ejercicio", "Caminar 10 minutos", "orange", "dumbbell"),
    idea("Dinero", "Anotar y revisar mis gastos", "Anotar lo de hoy", "teal", "wallet"), idea("Plan", "Dejar listo mañana", "", "fuchsia", "calendar", plan = true),
)

@Composable
private fun Ideas(habits: Habits, onPick: (HabitSetup) -> Unit) {
    val ideas = HABIT_IDEAS.filter { i -> habits.all.none { it.habit.name.trim().equals(i.habit.name, ignoreCase = true) || i.habit.plan && it.habit.plan } }
    if (ideas.isEmpty()) return
    Label("Ideas para agregar")
    Card { ideas.forEachIndexed { n, i -> if (n > 0) Divider(); Line(i.habit, i.habit.goal, I.plus, "Agregar") { onPick(i) } } }
}

@Composable
private fun Line(h: Habit, text: String, icon: String, what: String, onClick: () -> Unit) =
    Row(Modifier.fillMaxWidth().clickable(onClickLabel = what, onClick = onClick).heightIn(min = 64.dp).padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(tone(h.color).soft), contentAlignment = Alignment.Center) { Glyph(h.icon, tone(h.color).text, 24.dp) }
        GapW(14.dp)
        Column(Modifier.weight(1f)) { Text(h.name, style = T.row, maxLines = 1, overflow = TextOverflow.Ellipsis); Text(text, style = T.small) }
        GapW(); Icon(icon, C.soft, 20.dp)
    }

@Composable
fun MyHabitsScreen(store: Store, onBack: () -> Unit) {
    val habits = store.habits
    var editing by remember { mutableStateOf<HabitSetup?>(null) }
    var idea by remember { mutableStateOf<HabitSetup?>(null) }
    var making by remember { mutableStateOf(false) }
    var old by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Header("Mis hábitos", "Toca uno para cambiarlo", onBack) {
            Box(Modifier.size(48.dp).clip(CircleShape).background(C.ink).named("Crear un hábito").clickable { idea = null; making = true }, contentAlignment = Alignment.Center) { Icon(I.plus, Color.White) }
        }
        Screen {
            if (habits == null) return@Screen
            val (mine, gone) = habits.all.partition { it.active }
            if (mine.isNotEmpty()) Card { mine.forEachIndexed { n, s -> key(s.habit.id) {
                if (n > 0) Divider()
                Line(s.habit, daysText(s.days) + (if (s.remind != "none" && s.remindAt != null) " · ${clock(s.remindAt)}" else "") + (if (s.starts != null) " · desde mañana" else ""), I.pencil, "Editar") { editing = s }
            } } }
            if (gone.isNotEmpty()) {
                Unfold(if (old) "Ocultar archivados" else if (gone.size == 1) "Ver 1 archivado" else "Ver ${gone.size} archivados", old) { old = !old }
                if (old) Card { gone.forEachIndexed { n, s -> key(s.habit.id) { if (n > 0) Divider(); Line(s.habit, "Archivado. Toca para recuperarlo", I.undo, "Recuperar") { editing = s } } } }
            }
            Ideas(habits) { idea = it; making = true }
        }
    }
    editing?.let { HabitSheet(store, it, null) { editing = null } }
    if (making) HabitSheet(store, null, idea) { making = false }
}

@Composable
private fun Field(value: String, name: String, hint: String, most: Int, modifier: Modifier = Modifier, onChange: (String) -> Unit) =
    BasicTextField(value, { onChange(it.replace('\n', ' ').take(most)) }, singleLine = true, textStyle = T.row, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(C.bg).padding(16.dp).named(name),
        decorationBox = { field -> Box { if (value.isEmpty()) Text(hint, style = T.row.copy(fontWeight = FontWeight.Medium), color = C.hint, maxLines = 1, overflow = TextOverflow.Ellipsis); field() } })

/** One habit, whole. `setup` null: a new one, as the `idea` says or empty. Archived: the same, and its button brings it back. */
@Composable
fun HabitSheet(store: Store, setup: HabitSetup?, idea: HabitSetup?, onClose: () -> Unit) {
    val context = LocalContext.current
    val from = setup ?: idea
    val used = store.habits?.all.orEmpty().map { it.habit.color }
    var name by remember { mutableStateOf(from?.habit?.name ?: "") }
    var icon by remember { mutableStateOf(from?.habit?.icon ?: "star") }
    var color by remember { mutableStateOf(from?.habit?.color ?: COLORS.map { it.first }.let { all -> all.firstOrNull { it !in used } ?: all[0] }) }
    var goal by remember { mutableStateOf(from?.habit?.goal ?: "") }
    var minimum by remember { mutableStateOf(from?.habit?.minimum ?: "") }
    var days by remember { mutableStateOf(from?.days ?: (1..7).toSet()) }
    var remind by remember { mutableStateOf(from?.remind ?: "none") }
    var at by remember { mutableStateOf(from?.remindAt ?: "20:00") }
    var drawing by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var why by remember { mutableStateOf<String?>(null) }
    var asking by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    val plan = from?.habit?.plan == true
    val archived = setup?.active == false
    fun send(args: JSONObject) { saving = true; store.saveHabit(args) { problem -> saving = false; if (problem == null) onClose() else why = problem } }
    fun save() {
        why = when { name.isBlank() -> "Ponle un nombre."; goal.isBlank() -> "Escribe cuándo está completo."; days.isEmpty() -> "Elige al menos un día."; else -> null }
        if (why != null) return
        send(JSONObject().put("name", name.trim()).put("icon", icon).put("color", color).put("goal", goal.trim()).put("minimum", minimum.trim()).put("days", JSONArray(days.sorted())).put("remind", if (plan) "none" else remind).apply {
            if (setup != null) put("id", setup.habit.id) else if (plan) put("kind", "plan")
            if (!plan && remind != "none") put("remind_at", at)
            if (archived) put("archived", false)
        })
    }
    if (asking && setup != null) {
        Confirm("¿Archivar \"${setup.habit.name}\"?", "Deja de aparecer, y no avisa más. Lo que ya marcaste se conserva, y puedes recuperarlo cuando quieras.", "Archivar", onClose = { asking = false }) { asking = false; send(JSONObject().put("id", setup.habit.id).put("archived", true)) }
        return
    }
    // What it asks for changes from tomorrow if today is already marked: said before, not after.
    val marked = setup != null && store.habitsToday.any { it.id == setup.habit.id && it.did != null }
    Sheet(if (setup == null) "Nuevo hábito" else if (archived) "Recuperar hábito" else "Editar hábito", if (marked) "Hoy ya está marcado: la meta y los días cambian desde mañana." else if (setup != null) "Vale desde hoy. Los días anteriores no cambian." else null, onClose = onClose, footer = {
        why?.let { Text(it, style = T.second, color = C.danger); Gap(8.dp) }
        MainButton(if (saving) "Guardando…" else if (setup == null) "Crear hábito" else if (archived) "Recuperar" else "Guardar", enabled = !saving, icon = if (archived) I.undo else I.check) { save() }
        if (setup != null && !archived) Quiet("Archivar", C.soft, Modifier.fillMaxWidth()) { if (!saving) asking = true }
    }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.clip(RoundedCornerShape(16.dp)).background(tone(color).soft).named("Cambiar el ícono").clickable { drawing = !drawing }.heightIn(min = 54.dp).padding(start = 12.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Glyph(icon, tone(color).text, 26.dp); GapW(4.dp); Icon(if (drawing) I.up else I.down, tone(color).text, 18.dp)
            }
            GapW()
            Field(name, "Nombre del hábito", "Nombre. Ej.: Cantar", 20, Modifier.weight(1f)) { name = it; why = null }
        }
        if (drawing) {
            Gap(8.dp)
            Field(search, "Buscar un ícono, o escribir un emoji", "Busca, o pon un emoji", 40) { search = it; emojiIn(it)?.let { e -> icon = e } }
            Gap(8.dp)
            val emoji = emojiIn(search)
            val found = if (emoji != null) emptyList() else iconsFor(search)
            if (emoji == null && found.isEmpty()) Text("No hay uno así. Prueba otra palabra, o un emoji de tu teclado.", style = T.second)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                found.forEach { i ->
                    val on = i.key == icon
                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(if (on) tone(color).soft else C.bg).then(if (on) Modifier.border(2.5.dp, tone(color).strong, RoundedCornerShape(14.dp)) else Modifier)
                        .selectable(on, role = Role.RadioButton) { icon = i.key }.named(i.label), contentAlignment = Alignment.Center) { Glyph(i.key, if (on) tone(color).text else C.ink, 24.dp) }
                }
            }
            Label("Color")
            ColorRow(color) { color = it }
        }
        Label("¿Cuándo está completo?")
        Field(goal, "Cuándo está completo", "Ej.: Practicar 15 minutos", 80) { goal = it; why = null }
        if (plan) { Gap(8.dp); Text("Este se marca solo, cuando dejas listo tu día de mañana o dices que descansas.", style = T.second) }
        else {
            Label("Versión mínima · Opcional")
            Field(minimum, "Versión mínima, opcional", "Ej.: Cantar una estrofa", 80) { minimum = it }
        }
        Label("Días · ${if (days.isEmpty()) "elige al menos uno" else daysText(days)}")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("L" to "Lunes", "M" to "Martes", "X" to "Miércoles", "J" to "Jueves", "V" to "Viernes", "S" to "Sábado", "D" to "Domingo").forEachIndexed { i, (letter, day) ->
                val on = i + 1 in days
                Box(Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(14.dp)).background(if (on) C.ink else C.bg).named(day).toggleable(on, role = Role.Checkbox) { days = if (on) days - (i + 1) else days + (i + 1); why = null }, contentAlignment = Alignment.Center) {
                    Text(letter, style = T.second, fontWeight = FontWeight.Bold, color = if (on) Color.White else C.soft)
                }
            }
        }
        if (!plan) {
            Label("Aviso")
            FlowRow(horizontalArrangement = rowArrangement, verticalArrangement = rowArrangement) {
                listOf("none" to "Sin aviso", "soft" to "Suave", "alarm" to "Alarma").forEach { (r, text) -> Chip(text, remind == r) { remind = r } }
                if (remind != "none") Chip("A las ${clock(at)}", icon = I.clock) { TimePickerDialog(context, { _, h, m -> at = "%02d:%02d".format(h, m) }, minutes(at) / 60, minutes(at) % 60, false).show() }
            }
            if (remind != "none") { Gap(8.dp); Text((if (remind == "alarm") "Suena como la de tus tareas, 45 segundos." else "Una notificación, una sola vez.") + " Si ya está completo, no avisa.", style = T.second) }
        }
        Gap()
    }
}
