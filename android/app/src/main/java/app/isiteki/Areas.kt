@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package app.isiteki

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The service takes these six and no others. The names are for whoever listens to the screen. */
private val COLORS = listOf("blue" to "Azul", "orange" to "Naranja", "green" to "Verde", "purple" to "Morado", "pink" to "Rosado", "teal" to "Turquesa")
private val ICONS = listOf("briefcase" to "Maletín", "rocket" to "Cohete", "coin" to "Moneda", "heart" to "Corazón", "home" to "Casa", "book" to "Libro")
const val MOST_AREAS = 6

/** Why this name cannot be used, or null. Said here so the sheet does not close to find out. */
fun areaNameProblem(name: String, areas: List<Area>, id: String?): String? = when {
    name.isBlank() -> "Ponle un nombre."
    areas.any { it.id != id && it.name.trim().equals(name.trim(), ignoreCase = true) } -> "Ya tienes un área con ese nombre."
    else -> null
}

/** The person's areas: touch one to change it. */
@Composable
fun AreasSheet(store: Store, onClose: () -> Unit) {
    var editing by remember { mutableStateOf<Area?>(null) }
    var new by remember { mutableStateOf(false) }
    if (new || editing != null) { AreaSheet(store, editing) { new = false; editing = null }; return }
    Sheet("Áreas", "Toca una para cambiarla.", onClose = onClose) {
        store.areas.forEach { a ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClickLabel = "Editar") { editing = a }.heightIn(min = 60.dp).padding(horizontal = 4.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(tone(a.color).soft), contentAlignment = Alignment.Center) { Icon(I.area(a.icon), tone(a.color).text, 24.dp) }
                GapW(14.dp)
                Text(a.name, Modifier.weight(1f), style = T.row, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Icon(I.pencil, C.soft, 20.dp)
            }
        }
        Gap()
        if (store.areas.size < MOST_AREAS) EdgeButton("Nueva área", icon = I.plus) { new = true }
        else Text("Son 6 como máximo. Cambia o elimina una para crear otra.", style = T.second)
    }
}

/** One area: its name, its color and its icon. `area` null: a new one, which begins with a color not used yet. */
@Composable
private fun AreaSheet(store: Store, area: Area?, onClose: () -> Unit) {
    var name by remember { mutableStateOf(area?.name ?: "") }
    var color by remember { mutableStateOf(area?.color ?: COLORS.map { it.first }.let { all -> all.firstOrNull { c -> store.areas.none { it.color == c } } ?: all[0] }) }
    var icon by remember { mutableStateOf(area?.icon ?: ICONS.map { it.first }.let { all -> all.firstOrNull { i -> store.areas.none { it.icon == i } } ?: all[0] }) }
    var why by remember { mutableStateOf<String?>(null) }
    var asking by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    fun done(problem: String?) { saving = false; if (problem == null) onClose() else why = problem }   // what was written stays if it could not be
    if (asking && area != null) {
        val n = store.tasks.count { !it.done && it.areaId == area.id }
        Confirm("¿Eliminar \"${area.name}\"?", (if (n == 0) "Ninguna tarea pendiente la usa." else if (n == 1) "1 tarea pendiente queda sin área." else "$n tareas pendientes quedan sin área.") + " No se borra ninguna tarea.",
            "Eliminar área", danger = true, onClose = { asking = false }) { asking = false; saving = true; store.deleteArea(area, ::done) }
        return
    }
    Sheet(if (area == null) "Nueva área" else "Editar área", onClose = onClose) {
        BasicTextField(name, { name = it.replace('\n', ' ').take(30); why = null }, singleLine = true, textStyle = T.row.copy(fontSize = 18.sp),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(C.bg).padding(16.dp).named("Nombre del área"),
            decorationBox = { field -> Box { if (name.isEmpty()) Text("Nombre", style = T.row.copy(fontSize = 18.sp), color = C.hint); field() } })
        why?.let { Gap(8.dp); Text(it, style = T.second, color = C.danger) }
        Label("Color")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            COLORS.forEach { (c, label) ->
                val on = c == color
                Box(Modifier.size(48.dp).clip(CircleShape).selectable(on, role = Role.RadioButton) { color = c }.named(label).then(if (on) Modifier.border(3.dp, C.ink, CircleShape) else Modifier), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(38.dp).clip(CircleShape).background(tone(c).strong), contentAlignment = Alignment.Center) { if (on) Icon(I.check, Color.White, 22.dp) }
                }
            }
        }
        Label("Ícono")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ICONS.forEach { (i, label) ->
                val on = i == icon
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(if (on) tone(color).soft else C.bg).then(if (on) Modifier.border(2.5.dp, tone(color).strong, RoundedCornerShape(14.dp)) else Modifier)
                    .selectable(on, role = Role.RadioButton) { icon = i }.named(label), contentAlignment = Alignment.Center) { Icon(I.area(i), if (on) tone(color).text else C.ink, 24.dp) }
            }
        }
        Gap(20.dp)
        MainButton(if (saving) "Guardando…" else "Guardar", enabled = !saving, icon = I.check) {
            why = areaNameProblem(name, store.areas, area?.id)
            if (why == null) { saving = true; store.saveArea(area?.id, name.trim(), color, icon, ::done) }
        }
        if (area != null) Quiet("Eliminar área", C.danger, Modifier.fillMaxWidth()) { if (!saving) asking = true }
    }
}
