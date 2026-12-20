@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package app.isiteki

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun Sheet(title: String, sub: String? = null, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(onDismissRequest = onClose, containerColor = C.card, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).navigationBarsPadding().padding(bottom = 16.dp)) {
            Text(title, style = T.inner)
            if (sub != null) Text(sub, style = T.second, maxLines = 2)
            Gap(16.dp)
            content()
        }
    }
}

@Composable
fun SheetRow(text: String, color: Color = C.ink, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp).clickable(onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = T.row, color = color)
    }
}

private val es = Locale.forLanguageTag("es")

/** "sábado 26" for any date. */
fun dayName(day: String): String {
    val d = LocalDate.parse(day)
    return "${d.dayOfWeek.getDisplayName(TextStyle.FULL, es)} ${d.dayOfMonth}"
}

/** What can be done with one task. The same sheet in Hoy, in a day and in the Inbox. */
@Composable
fun TaskSheet(store: Store, task: Task, onClose: () -> Unit) {
    var step by remember { mutableStateOf("menu") }
    when (step) {
        "when" -> WhenSheet(store, task, startAtTime = false, onClose = onClose)
        "time" -> WhenSheet(store, task, startAtTime = true, onClose = onClose)
        "rename" -> RenameSheet(task.title, "Cambiar texto", onClose) { store.rename(task, it); onClose() }
        "area" -> Sheet("Cambiar área", task.title, onClose) {
            store.areas.forEach { a ->
                Row(Modifier.fillMaxWidth().clickable { store.setArea(task, a.id); onClose() }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    AreaBadge(a); GapW(12.dp); Text(a.name, style = T.row, color = tone(a.color).text)
                }
            }
            SheetRow("Sin área") { store.setArea(task, null); onClose() }
        }
        else -> Sheet(task.title, onClose = onClose) {
            if (task.place == "day") {
                SheetRow(if (task.startTime != null) "Cambiar hora" else "Poner hora") { step = "time" }
                if (task.startTime != null) SheetRow("Quitar hora") { store.move(task, "day", task.day, time = ""); onClose() }
                SheetRow("Otro día") { step = "when" }
                SheetRow("Al Inbox") { store.move(task, "inbox"); onClose() }
            } else {
                SheetRow("Poner fecha") { step = "when" }
                if (task.place == "inbox") SheetRow("Para después, sin fecha") { store.move(task, "later"); onClose() }
                else SheetRow("Al Inbox") { store.move(task, "inbox"); onClose() }
            }
            SheetRow("Cambiar texto") { step = "rename" }
            SheetRow("Cambiar área") { step = "area" }
            SheetRow("Eliminar", C.danger) { store.delete(task); onClose() }
        }
    }
}

@Composable
fun RenameSheet(initial: String, title: String, onClose: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    val focus = remember { androidx.compose.ui.focus.FocusRequester() }
    androidx.compose.runtime.LaunchedEffect(Unit) { kotlinx.coroutines.delay(300); runCatching { focus.requestFocus() } }
    Sheet(title, onClose = onClose) {
        BasicTextField(
            value = text, onValueChange = { text = it }, textStyle = T.row,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth().focusRequester(focus).clip(RoundedCornerShape(14.dp)).background(C.bg).padding(16.dp),
        )
        Gap(16.dp)
        MainButton("Guardar", enabled = text.isNotBlank()) { onSave(text.trim()) }
    }
}

/** One sheet to decide day and time. Day first; time only if asked. */
@Composable
fun WhenSheet(store: Store, task: Task, startAtTime: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    var day by remember { mutableStateOf(task.day ?: if (startAtTime) store.today else null) }
    var showTime by remember { mutableStateOf(startAtTime) }
    var time by remember { mutableStateOf(task.startTime) }
    var duration by remember { mutableStateOf(task.durationMin ?: 60) }

    fun pickTime() {
        val (h, m) = (time ?: "09:00").split(":").map { it.toInt() }
        TimePickerDialog(context, { _, hh, mm -> time = "%02d:%02d".format(hh, mm) }, h, m, false).show()
    }

    Sheet("¿Cuándo?", task.title, onClose) {
        if (!showTime || day == null) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                store.nextDays.forEachIndexed { i, (d, name) ->
                    val label = when (i) { 0 -> "Hoy ${name.substringAfterLast(' ')}"; 1 -> "Mañana ${name.substringAfterLast(' ')}"; else -> name.replaceFirstChar { it.uppercase() } }
                    Chip(label, selected = day == d) { day = d }
                }
                Chip("Otra fecha", selected = day != null && store.nextDays.none { it.first == day }) {
                    val base = LocalDate.parse(day ?: store.today)
                    DatePickerDialog(context, { _, y, mo, dd -> day = LocalDate.of(y, mo + 1, dd).toString() }, base.year, base.monthValue - 1, base.dayOfMonth)
                        .apply { datePicker.minDate = System.currentTimeMillis() - 1000 }.show()
                }
            }
            Gap()
            Chip("Poner hora · Opcional", modifier = Modifier.fillMaxWidth()) { showTime = true; if (day != null && time == null) pickTime() }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(dayName(day!!).replaceFirstChar { it.uppercase() }, Modifier.weight(1f), style = T.row)
                Quiet("Cambiar") { showTime = false }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Hora", Modifier.weight(1f), style = T.second)
                if (time != null) Quiet("Quitar hora") { time = null }
            }
            Chip(time?.let { clock(it) } ?: "Elegir hora", selected = time != null) { pickTime() }
            if (time != null) {
                Gap()
                Text("Duración", style = T.second)
                Gap(8.dp)
                Row(horizontalArrangement = rowArrangement) {
                    listOf(30 to "30 min", 60 to "1 hora", 90 to "1 h 30", 120 to "2 horas").forEach { (min, label) ->
                        Chip(label, selected = duration == min) { duration = min }
                    }
                }
            }
        }
        Gap(16.dp)
        val d = day
        MainButton(
            if (d == null) "Elige un día" else "Guardar para el ${dayName(d)}" + (if (showTime && time != null) ", ${clock(time!!)}" else ""),
            enabled = d != null,
        ) {
            val newTime = if (!showTime) null else time ?: ""
            store.move(task, "day", d, time = newTime, durationMin = duration)
            onClose()
        }
        if (task.place != "later") {
            Quiet("Para después, sin fecha", modifier = Modifier.fillMaxWidth()) { store.move(task, "later"); onClose() }
        }
    }
}

/** The plan is full: which one leaves so this one enters. */
@Composable
fun ReplaceSheet(store: Store, incoming: Task, onClose: () -> Unit) {
    Sheet("¿Qué tarea reemplazas?", "Entra \"${incoming.title}\".", onClose) {
        store.todayView?.tasks.orEmpty().filter { it.position != null && !it.done }.forEach { t ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(t.title, Modifier.weight(1f), style = T.row)
                Chip("Sacar") { store.replace(t, incoming); onClose() }
            }
        }
        Gap(8.dp)
        Text("La que saques seguirá anotada para hoy.", style = T.second)
        Gap()
        Chip("Solo anotar para hoy", modifier = Modifier.fillMaxWidth()) { store.move(incoming, "day", store.today); onClose() }
    }
}

@Composable
fun Confirm(title: String, text: String, yes: String, danger: Boolean = false, onClose: () -> Unit, onYes: () -> Unit) {
    Sheet(title, onClose = onClose) {
        Text(text, style = T.second)
        Gap(16.dp)
        MainButton(yes, color = if (danger) C.danger else C.ink) { onYes(); onClose() }
        Quiet("Volver", modifier = Modifier.fillMaxWidth(), onClick = onClose)
    }
}

@Composable
fun Label(text: String) = Text(text, Modifier.padding(start = 4.dp, top = 16.dp, bottom = 8.dp), style = T.second, fontWeight = FontWeight.Bold)
