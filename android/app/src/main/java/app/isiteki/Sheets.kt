@file:OptIn(ExperimentalMaterial3Api::class)

package app.isiteki

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
/** `footer`: what stays in sight under a list that may be long. */
fun Sheet(title: String?, sub: String? = null, onClose: () -> Unit, footer: (@Composable ColumnScope.() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    // Always open whole: on a wide screen lying down, half a sheet hid the save button.
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onClose, sheetState = state, containerColor = C.card, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Column(Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp).then(if (footer == null) Modifier.navigationBarsPadding() else Modifier).padding(bottom = 16.dp)) {
            if (title != null) {
                Text(title, style = T.inner, maxLines = 3, overflow = TextOverflow.Ellipsis)
                if (sub != null) { Gap(4.dp); Text(sub, style = T.second, maxLines = 3, overflow = TextOverflow.Ellipsis) }
                Gap(16.dp)
            }
            content()
        }
        if (footer != null) Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 8.dp), content = footer)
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

/**
 * One task, whole: the same line and the same buttons as when it was written,
 * and one single "Guardar". What the title already said is only text; what is
 * written now is read ("mañana 3pm"). `wrong`: it is one the service did not
 * accept, to be corrected whole and sent again.
 */
@Composable
fun TaskSheet(store: Store, task: Task, wrong: Rejected? = null, onClose: () -> Unit) {
    val today = store.clockToday
    val areas = store.areas.map { it.id to it.name }
    var text by remember { mutableStateOf(task.title) }
    // Without a date, the first question is which day.
    val w = remember { Writing(allOff(task.title, today, areas), if (task.day == null) Mark.Day else null) }
    var rings by remember { mutableStateOf(task.rings || task.startTime == null) }
    val line = text.replace('\n', ' ')
    val read = remember(line, w.off, today, areas) { parseQuick(line, today, areas, w.off) }
    val new = compose(read, w.picked, null, today, store.minutesNow(), from = task)
    Sheet(null, onClose = onClose) {
        if (wrong != null) { Warning(wrong.reason); Gap() }
        BasicTextField(
            value = text, onValueChange = { text = it.take(260) }, textStyle = T.row.copy(fontSize = 18.sp, lineHeight = 24.sp),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            visualTransformation = Highlight(read.found.map { it.start to it.end }, 0),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(C.bg).padding(16.dp).named("Texto de la tarea"),
        )
        Gap()
        TaskButtons(store, w, listOf(read), new, editing = task.id)
        val time = new.startTime
        if (time != null) {
            Gap()
            // One touch anywhere on the line.
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(if (rings) C.streakBg else C.bg)
                .toggleable(value = rings, role = androidx.compose.ui.semantics.Role.Switch) { rings = it }
                .defaultMinSize(minHeight = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(I.alarm, if (rings) C.streakInk else C.ink, 22.dp); GapW(12.dp)
                Column(Modifier.weight(1f)) {
                    Text("Sonar a las ${clock(time)}", style = T.row, color = if (rings) C.streakInk else C.ink)
                    if (rings && new.day == store.today && minutes(time) <= store.minutesNow()) Text("Esa hora ya pasó: hoy no sonará.", style = T.second, color = C.streakInk)
                }
                GapW(12.dp)
                androidx.compose.material3.Switch(checked = rings, onCheckedChange = null, colors = androidx.compose.material3.SwitchDefaults.colors(
                    checkedTrackColor = C.ink, checkedThumbColor = Color.White, uncheckedTrackColor = C.line, uncheckedThumbColor = C.soft, uncheckedBorderColor = C.soft))
            }
        }
        Gap(20.dp)
        MainButton("Guardar", enabled = new.title.isNotBlank() && new.title.length <= 200, icon = I.check,
            whyOff = { store.notice = if (new.title.isBlank()) "La tarea necesita un texto." else "Una tarea lleva hasta 200 letras." }) {
            if (wrong == null) { store.edit(task, new, rings); onClose() } else if (store.fixRejected(wrong, new, rings)) onClose()
        }
        if (wrong != null) Quiet("Descartar", C.danger, Modifier.fillMaxWidth()) { store.dropRejected(wrong); onClose() }
        else Row {
            val context = LocalContext.current
            if (Focusing.now?.taskId != task.id) Quiet("Enfocarme", C.ink, Modifier.weight(1f)) { Focusing.start(context, task.id, task.title); onClose(); Focusing.open() }
            Quiet("Eliminar", C.danger, Modifier.weight(1f)) { store.delete(task); onClose() }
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

/** "1 hora", "2 h 30". */
fun durationText(min: Int): String = when {
    min < 60 -> "$min min"
    min == 60 -> "1 hora"
    min % 60 == 0 -> "${min / 60} horas"
    else -> "${min / 60} h ${min % 60}"
}

/** The three dots of a task, or the task held down: the usual, in one more touch. */
@Composable
fun HoldSheet(store: Store, task: Task, onClose: () -> Unit) {
    val context = LocalContext.current
    var timed by remember { mutableStateOf(false) }
    if (timed) { TimerSheet(task, onClose); return }
    Sheet(task.title, onClose = onClose) {
        val today = store.clockToday
        SettingRow(I.play, "Enfocarme") { onClose(); Focusing.start(context, task.id, task.title); Focusing.open() }
        SettingRow(I.hourglass, "Cuenta regresiva", durationText(Focusing.timerFor(context, task.title, task.durationMin))) { timed = true }
        listOf(I.sun to today.toString(), I.sunrise to today.plusDays(1).toString()).filter { it.second != task.day }.forEach { (icon, day) ->
            SettingRow(icon, "Pasar a ${dayLabel(day, today).lowercase()}") { store.toDay(listOf(task), day); onClose() }
        }
        if (task.day != null) SettingRow(I.inbox, "Dejar sin fecha") { store.toDay(listOf(task), null); onClose() }
        SettingRow(I.trash, "Eliminar", color = C.danger) { store.delete(task); onClose() }
    }
}

/** The person's own words. They come out only when about to give in. */
@Composable
fun AntivisionSheet(store: Store, onClose: () -> Unit) {
    var text by remember { mutableStateOf(store.antivision) }
    Sheet("Tu antivisión", "¿Cómo será tu vida en 5 años si todo sigue igual? Escríbelo tú. Solo lo verás cuando estés por rendirte.", onClose = onClose) {
        BasicTextField(text, { text = it.take(240) }, textStyle = T.row.copy(fontSize = 18.sp, lineHeight = 26.sp), minLines = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(C.bg).padding(16.dp).named("Tu antivisión"))
        Gap(16.dp)
        MainButton("Guardar", icon = I.check) { if (text.trim() != store.antivision) store.saveAntivision(text.trim()); onClose() }
    }
}

/** How long, and how it talks. */
@Composable
fun FocusSheet(onClose: () -> Unit) {
    val context = LocalContext.current
    var lengths by remember { mutableStateOf(Focusing.lengths(context)) }
    var voice by remember { mutableStateOf(Phrases.voice(context)) }
    Sheet("Enfoque", "Trabajo y descanso, en minutos.", onClose = onClose) {
        Row(horizontalArrangement = rowArrangement) { listOf(25 to 5, 50 to 10, 15 to 3).forEach { l -> Chip("${l.first} / ${l.second}", selected = l == lengths) { Focusing.setLengths(context, l.first, l.second); lengths = l } } }
        Gap(20.dp)
        Text("Cómo te habla cuando dudas", style = T.second); Gap(8.dp)
        Row(horizontalArrangement = rowArrangement) { Voice.entries.forEach { v -> Chip(v.label, selected = v == voice) { Phrases.choose(context, v); voice = v } } }
        Phrases.pick(Moment.Stop, voice, 1)?.let { Gap(); Text(it, style = T.row, color = C.streakInk) }
        Gap(20.dp)
        var desk by remember { mutableStateOf(Focusing.desk(context)) }
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(C.bg)
            .toggleable(value = desk, role = androidx.compose.ui.semantics.Role.Switch) { desk = it; Focusing.setDesk(context, it) }
            .defaultMinSize(minHeight = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Modo mesa en este aparato", style = T.row)
                Text("El enfoque en grande. La tarea se ve también con la pantalla bloqueada.", style = T.second)
            }
            GapW(12.dp)
            androidx.compose.material3.Switch(checked = desk, onCheckedChange = null, colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedTrackColor = C.ink, checkedThumbColor = Color.White, uncheckedTrackColor = C.line, uncheckedThumbColor = C.soft, uncheckedBorderColor = C.soft))
        }
        Gap(20.dp)
        MainButton("Listo", icon = I.check, onClick = onClose)
    }
}

/** The soft notices of the streak: on or off, and their hours. */
@Composable
fun NudgeSheet(onClose: () -> Unit) {
    val context = LocalContext.current
    var on by remember { mutableStateOf(Nudges.on(context)) }
    var times by remember { mutableStateOf(Nudge.entries.associateWith { Nudges.minute(context, it) }) }
    Sheet("Avisos de la racha", "Suaves y solo si falta algo. Si ya está todo listo, no llega ninguno.", onClose = onClose) {
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(C.bg)
            .toggleable(value = on, role = androidx.compose.ui.semantics.Role.Switch) { on = it; Nudges.turn(context, it) }
            .defaultMinSize(minHeight = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Avisarme", Modifier.weight(1f), style = T.row)
            androidx.compose.material3.Switch(checked = on, onCheckedChange = null, colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedTrackColor = C.ink, checkedThumbColor = Color.White, uncheckedTrackColor = C.line, uncheckedThumbColor = C.soft, uncheckedBorderColor = C.soft))
        }
        if (on) {
            Gap()
            Nudge.entries.forEach { n ->
                val at = times.getValue(n)
                SettingRow(if (n == Nudge.Partner) I.users else I.bell, n.label, clockAt(at)) {
                    android.app.TimePickerDialog(context, { _, h, m -> Nudges.setTime(context, n, h * 60 + m); times = times + (n to h * 60 + m) }, at / 60, at % 60, false).show()
                }
            }
            Gap(8.dp)
            Text("Desde la hora de tu alarma para planificar, avisa la alarma.", style = T.small)
        }
    }
}

/** The system's own shortcut: only the person can turn it on, in the settings of the phone. */
@Composable
fun ButtonsSheet(onClose: () -> Unit) {
    val context = LocalContext.current
    Sheet("Anotar con los botones", "Mantén presionados los dos botones de volumen y anota encima de cualquier app.", onClose = onClose) {
        listOf("En Accesibilidad, entra a \"Anotar en Isiteki\".", "Activa su atajo y elige las teclas de volumen.", "Vuelve y pruébalo: los dos botones a la vez.").forEachIndexed { i, step ->
            Text("${i + 1}. $step", Modifier.padding(vertical = 6.dp), style = T.row)
        }
        Gap(8.dp)
        Text("Isiteki no lee tus teclas ni tu pantalla.", style = T.second)
        Gap(20.dp)
        MainButton("Abrir Accesibilidad", icon = I.next) { runCatching { context.startActivity(android.content.Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) }; onClose() }
        // YouTube and others shrink into a small window when something opens on top. Without that permission the video goes on in its place.
        Quiet("¿El video se encoge? Quítale la ventana flotante", C.soft, Modifier.fillMaxWidth()) { runCatching { context.startActivity(android.content.Intent("android.settings.PICTURE_IN_PICTURE_SETTINGS").addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) }; onClose() }
    }
}

/** Each touch sounds and stays chosen. */
@Composable
fun TonesSheet(onClose: () -> Unit) {
    val context = LocalContext.current
    var chosen by remember { mutableStateOf(Tones.chosen(context)) }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { Tones.stop() } }
    Sheet("Sonido de los avisos", "Toca uno para oírlo. Usa el volumen de llamada.", onClose = onClose) {
        Ringtone.entries.forEach { t ->
            Row(Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp).clickable { chosen = t; Tones.choose(context, t); Tones.play(context, t) }.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(I.bell, if (t == chosen) C.ink else C.soft); GapW(14.dp)
                Text(t.label, Modifier.weight(1f), style = T.row)
                if (t == chosen) Icon(I.check, C.done, modifier = Modifier.named("Elegido"))
            }
        }
        Gap()
        MainButton("Listo", icon = I.check, onClick = onClose)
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
