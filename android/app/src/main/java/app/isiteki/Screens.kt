@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package app.isiteki

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** A screen that scrolls, with the side margin. The capture field and the tabs stay fixed below. */
@Composable
fun Screen(content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 4.dp, bottom = 24.dp), content = content)

/** Title, and under it the time (or "Sin hora") and the area. Touching it, or holding it, opens the actions. */
@Composable
fun TaskText(store: Store, task: Task, modifier: Modifier = Modifier, extra: String? = null, onClick: () -> Unit) {
    val area = store.areaOf(task)
    Column(modifier.tap(onClick).padding(vertical = 10.dp)) {
        Text(task.title, style = T.row, maxLines = 3, overflow = TextOverflow.Ellipsis)
        Row {
            // In a list, only when it starts; the whole stretch is for "Lo primero".
            if (task.priority < 4) { PriorityMark(task.priority); Text(" · ", style = T.small) }
            Text(extra ?: listOfNotNull(task.startTime?.let { clock(it) }, task.durationMin?.let { durationText(it) }).joinToString(" · ").ifEmpty { "Sin hora" }, style = T.small)
            if (extra == null && task.rings) { GapW(4.dp); Icon(I.alarm, C.soft, 16.dp, Modifier.named("Con alarma")) }
            if (area != null) Text(" · ${area.name}", style = T.small, color = tone(area.color).text)
        }
    }
}

private fun plural(n: Int, one: String, many: String) = if (n == 1) "1 $one" else "$n $many"

/** Opened without connection and without a kept copy: say it instead of a blank page. */
@Composable
private fun NothingYet(store: Store) {
    if (store.offline && !store.loading)
        Text("Se verá al volver la conexión. Lo que anotes se guarda en este teléfono.", Modifier.fillMaxWidth().padding(24.dp), style = T.second, textAlign = TextAlign.Center)
}

// ------------------------------------------------------------------ Hoy

@Composable
fun TodayScreen(store: Store, onStreak: () -> Unit, onProfile: () -> Unit, onDay: (String) -> Unit) {
    val view = store.todayView
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    var sheet by remember { mutableStateOf<Task?>(null) }
    var showMore by remember { mutableStateOf(false) }
    fun done(t: Task) {
        if (store.offline) { store.notice = "Necesitas conexión para marcarla como hecha."; return }
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        store.complete(t)
    }

    Column(Modifier.fillMaxSize()) {
        // A copy of another day is never shown under the word "Hoy".
        Header(if (store.oldCopyDay != null) "Última copia" else "Hoy", view?.day?.let { headerDate(it) }) {
            Row(Modifier.height(48.dp).clip(RoundedCornerShape(24.dp)).background(C.streakBg).clickable(onClick = onStreak).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(I.flame, C.streakInk, 22.dp)
                GapW(6.dp)
                Text("${store.streak?.optInt("streak") ?: 0}", style = T.row.copy(fontSize = 18.sp), color = C.streakInk)
            }
            GapW()
            Avatar(store.name, 48.dp, modifier = Modifier.clip(CircleShape).named("Perfil").clickable(onClick = onProfile))
        }
        if (view == null) { NothingYet(store); return@Column }
        Screen {
            val chosen = view.tasks.filter { it.position != null }.sortedBy { it.position }
            val pending = chosen.filter { !it.done }
            val noted = view.tasks.filter { it.position == null && !it.done }
            val doneTasks = view.tasks.filter { it.done }

            // What is folded under one line: the noted ones and the done ones of today.
            @Composable
            fun Folded(label: String) {
                Unfold(if (showMore) "Ocultar" else label, showMore) { showMore = !showMore }
                if (showMore) Card {
                    (noted + doneTasks).forEachIndexed { i, task ->
                        key(task.id) {
                            if (i > 0) Divider()
                            Row(Modifier.padding(start = 16.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                TaskText(store, task, Modifier.weight(1f), extra = if (task.done) "Hecha" else null) { if (!task.done) sheet = task }
                                if (task.done) Quiet("Deshacer") { store.complete(task, false) }
                                else AreaBadge(store.areaOf(task), 40.dp)
                            }
                        }
                    }
                }
            }

            when {
                !view.confirmed -> {
                    Card(big = true) {
                        Column(Modifier.padding(20.dp)) {
                            Text("Elige por dónde empezar", style = T.first)
                            Gap(8.dp)
                            Text(when (noted.size) {
                                0 -> "No tienes tareas anotadas para hoy."
                                1 -> "Tienes 1 tarea anotada para hoy. Confirma con cuál empiezas."
                                else -> "Tienes ${noted.size} tareas anotadas para hoy. Confirma con cuál empiezas."
                            }, style = T.second.copy(fontSize = 16.sp, lineHeight = 22.sp))
                            Gap(16.dp)
                            MainButton("Planificar hoy") { onDay(store.today) }
                        }
                    }
                    if (noted.isNotEmpty()) {
                        Label("Anotadas para hoy")
                        // Without boxes: here nothing is chosen.
                        Card { noted.forEachIndexed { i, t ->
                            key(t.id) {
                                if (i > 0) Divider()
                                Row(Modifier.padding(start = 16.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    TaskText(store, t, Modifier.weight(1f)) { sheet = t }
                                    AreaBadge(store.areaOf(t), 40.dp)
                                }
                            }
                        } }
                    }
                }
                pending.isEmpty() && view.status == "listo" -> {
                    Card(big = true, color = C.doneBg) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.size(60.dp).clip(CircleShape).background(C.done), contentAlignment = Alignment.Center) { Icon(I.check, Color.White, 32.dp) }
                            Gap(16.dp)
                            Text("Listo por hoy", style = T.first, color = C.doneInk)
                            Gap(8.dp)
                            Text("Terminaste lo que elegiste. Lo demás puede esperar.", style = T.second.copy(fontSize = 16.sp, lineHeight = 22.sp),
                                color = C.doneInk, textAlign = TextAlign.Center)
                        }
                    }
                    val parts = listOfNotNull(
                        if (doneTasks.isNotEmpty()) plural(doneTasks.size, "hecha", "hechas") else null,
                        if (noted.isNotEmpty()) plural(noted.size, "anotada", "anotadas") else null,
                    )
                    if (parts.isNotEmpty()) { Gap(4.dp); Folded("Ver " + parts.joinToString(" y ")) }
                }
                pending.isEmpty() && view.rest -> {
                    Card(big = true) {
                        Column(Modifier.padding(20.dp)) {
                            Text("Hoy descansas", style = T.first)
                            Gap(8.dp)
                            Text("Así lo confirmaste. Lo anotado puede esperar.", style = T.second.copy(fontSize = 16.sp, lineHeight = 22.sp))
                        }
                    }
                    if (noted.isNotEmpty() || doneTasks.isNotEmpty()) {
                        Gap(4.dp)
                        Folded("Ver " + listOfNotNull(
                            if (doneTasks.isNotEmpty()) plural(doneTasks.size, "hecha", "hechas") else null,
                            if (noted.isNotEmpty()) plural(noted.size, "anotada", "anotadas") else null).joinToString(" y "))
                    }
                }
                pending.isEmpty() -> {
                    Card(big = true) {
                        Column(Modifier.padding(20.dp)) {
                            Text("Hoy sin plan", style = T.first)
                            Gap(8.dp)
                            Text("Lo que habías elegido ya no está en el plan.", style = T.second.copy(fontSize = 16.sp, lineHeight = 22.sp))
                            Gap(16.dp)
                            MainButton("Planificar hoy") { onDay(store.today) }
                        }
                    }
                    if (noted.isNotEmpty() || doneTasks.isNotEmpty()) {
                        Gap(4.dp)
                        Folded("Ver " + listOfNotNull(
                            if (doneTasks.isNotEmpty()) plural(doneTasks.size, "hecha", "hechas") else null,
                            if (noted.isNotEmpty()) plural(noted.size, "anotada", "anotadas") else null).joinToString(" y "))
                    }
                }
                else -> {
                    val first = pending.first()
                    val area = store.areaOf(first)
                    val t = tone(area?.color)
                    Card(big = true) {
                        Column(Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AreaBadge(area, 48.dp)
                                GapW(12.dp)
                                Column(Modifier.weight(1f)) {
                                    Text("Lo primero", style = T.row.copy(fontSize = 17.sp), color = if (area != null) t.text else C.ink)
                                    Text(area?.name ?: "Sin área", style = T.second)
                                }
                                if (first.priority < 4) { PriorityMark(first.priority); GapW(8.dp) }
                                if (first.rings) { Icon(I.alarm, C.soft, 18.dp, Modifier.named("Con alarma")); GapW(4.dp) }
                                Text(first.whenText(), style = T.second)
                            }
                            Gap(16.dp)
                            Text(first.title, Modifier.fillMaxWidth().tap { sheet = first }, style = T.first)
                            Gap(16.dp)
                            key(first.id) {
                                MainButton("Hecha", enabled = !store.offline, color = t.strong, icon = I.check,
                                    whyOff = { store.notice = "Necesitas conexión para marcarla como hecha." }) { done(first) }
                            }
                        }
                    }
                    if (pending.size > 1) {
                        Gap()
                        Card { pending.drop(1).forEachIndexed { i, task ->
                            key(task.id) {
                                if (i > 0) Divider()
                                val a = store.areaOf(task)
                                Row(Modifier.padding(start = 6.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(tone(a?.color).strong, !store.offline, "Marcar como hecha: ${task.title}") { done(task) }
                                    GapW(4.dp)
                                    TaskText(store, task, Modifier.weight(1f)) { sheet = task }
                                    AreaBadge(a, 40.dp)
                                }
                            }
                        } }
                    }
                    if (noted.isNotEmpty() || doneTasks.isNotEmpty()) {
                        Gap(4.dp)
                        Folded(if (noted.isNotEmpty()) "${noted.size} más anotada${if (noted.size > 1) "s" else ""} para hoy"
                               else "Ver " + plural(doneTasks.size, "hecha", "hechas"))
                    }
                }
            }

            Gap(12.dp)
            if (store.oldCopyDay != null) {
                // These data are of another day: their "mañana" is not tomorrow. Nothing is said about it.
            } else if (store.tomorrowConfirmed) {
                Row(Modifier.fillMaxWidth().clickable { onDay(store.tomorrow) }.padding(horizontal = 4.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(I.check, C.done); GapW(12.dp)
                    Text("Mañana listo", Modifier.weight(1f), style = T.row, color = C.doneInk)
                    Icon(I.next, C.soft, 20.dp)
                }
            } else {
                val partnerDone = store.streak?.optJSONObject("partner")?.optBoolean("tomorrow_confirmed") == true
                // Yellow from the hour of the planning alarm, or once the partner confirmed.
                val alarmAt = java.time.LocalTime.of(PlanAlarm.hour(context), PlanAlarm.minute(context))
                // Looked at again by itself: the hour may arrive with this screen open.
                val clock by produceState(java.time.LocalTime.now()) { while (true) { value = java.time.LocalTime.now(); delay(30_000) } }
                val night = !clock.isBefore(alarmAt) || partnerDone
                val ink = if (night) C.streakInk else C.ink
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(if (night) C.streakBg else Color.Transparent)
                    .clickable { onDay(store.tomorrow) }.padding(horizontal = if (night) 16.dp else 4.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(I.sunrise, ink); GapW(12.dp)
                    Column(Modifier.weight(1f)) {
                        Text("Planificar mañana", style = T.row, color = ink)
                        if (night) Text(
                            (if (partnerDone) "${store.streak?.optString("partner_name")} ya confirmó. " else "") + "Tienes hasta las 11:59 pm",
                            style = T.second, color = C.streakInk)
                    }
                    Icon(I.next, if (night) C.streakInk else C.soft, 20.dp)
                }
            }
        }
    }
    sheet?.let { TaskSheet(store, it) { sheet = null } }
}

// ---------------------------------------------------------------- Inbox

@Composable
fun InboxScreen(store: Store, onLater: () -> Unit) {
    var fixing by remember { mutableStateOf<Rejected?>(null) }
    var sheet by remember { mutableStateOf<Task?>(null) }
    var areaFor by remember { mutableStateOf<Task?>(null) }
    var whenFor by remember { mutableStateOf<Task?>(null) }
    var replaceFor by remember { mutableStateOf<Task?>(null) }
    var showDeleted by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Header("Inbox", when {
            store.today.isEmpty() -> null   // nothing was ever loaded: not the same as nothing to decide
            store.rejected.isNotEmpty() -> plural(store.rejected.size, "anotación sin guardar", "anotaciones sin guardar")
            store.inbox.isEmpty() -> "Nada pendiente de decidir"
            else -> "${store.inbox.size} por decidir"
        })
        Screen {
            // What the service did not accept stays here until it is corrected or discarded.
            store.rejected.forEach { r ->
                Card(color = C.dangerBg) {
                    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp)) {
                        Text("No se guardó", style = T.small, color = C.dangerInk)
                        Text(r.title, style = T.row, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Text(r.reason, style = T.second, color = C.dangerInk)
                    }
                    Row(Modifier.padding(horizontal = 8.dp).padding(bottom = 4.dp)) {
                        Quiet("Corregir") { fixing = r }
                        Quiet("Descartar", C.danger) { store.dropRejected(r) }
                    }
                }
                Gap()
            }
            store.inbox.forEach { task ->
                key(task.id) {
                    val area = store.areaOf(task)
                    Card {
                        Row(Modifier.padding(start = 12.dp, top = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            // Touching the icon changes the area: one touch.
                            Box(Modifier.size(48.dp).named("Área: ${area?.name ?: "sin área"}. Cambiar").clickable { areaFor = task }, contentAlignment = Alignment.Center) { AreaBadge(area, 44.dp) }
                            GapW(8.dp)
                            Column(Modifier.weight(1f).tap { sheet = task }) {
                                Text(task.title, style = T.row, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                Row {
                                    if (task.priority < 4) { PriorityMark(task.priority); Text(" · ", style = T.small) }
                                    if (task.durationMin != null) Text(durationText(task.durationMin) + " · ", style = T.small)
                                    Text(area?.name ?: "Sin área", style = T.small, color = tone(area?.color).text)
                                }
                            }
                            Box(Modifier.size(48.dp).named("Más opciones").clickable { sheet = task }, contentAlignment = Alignment.Center) { Icon(I.dots, C.ink) }
                        }
                        Row(Modifier.padding(12.dp), horizontalArrangement = rowArrangement) {
                            Chip("Hoy", modifier = Modifier.weight(1f), pad = 4.dp) {
                                val full = store.todayView?.let { v -> v.confirmed && v.tasks.count { it.position != null && !it.done } >= 3 } == true
                                if (full) replaceFor = task else store.toToday(task)
                            }
                            Chip("Mañana", modifier = Modifier.weight(1f), pad = 4.dp) { store.move(task, "day", store.tomorrow) }
                            Chip("Otro día", modifier = Modifier.weight(1f), pad = 4.dp) { whenFor = task }
                        }
                    }
                    Gap()
                }
            }
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onLater).padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(I.later, C.ink); GapW(12.dp)
                Text("Para después", style = T.row)
                Text(" · ${store.later.size} sin fecha", Modifier.weight(1f), style = T.second)
                Icon(I.next, C.soft, 20.dp)
            }
            Quiet("Ver eliminadas", C.soft) { showDeleted = true }
        }
    }
    sheet?.let { TaskSheet(store, it) { sheet = null } }
    areaFor?.let { AreaSheet(store, it) { areaFor = null } }
    whenFor?.let { WhenSheet(store, it, startAtTime = false) { whenFor = null } }
    replaceFor?.let { ReplaceSheet(store, it) { replaceFor = null } }
    if (showDeleted) DeletedSheet(store) { showDeleted = false }
    fixing?.let { r -> RenameSheet(r.title, "Corregir", onClose = { fixing = null }) { if (store.fixRejected(r, it)) fixing = null } }
}

@Composable
fun LaterScreen(store: Store, onBack: () -> Unit) {
    var whenFor by remember { mutableStateOf<Task?>(null) }
    var sheet by remember { mutableStateOf<Task?>(null) }
    Column(Modifier.fillMaxSize()) {
        Header("Para después", if (store.later.isEmpty()) "Nada guardado para después" else "${store.later.size} sin fecha", onBack)
        Screen {
            store.later.forEach { task ->
                key(task.id) {
                    val area = store.areaOf(task)
                    Card {
                        Row(Modifier.padding(start = 12.dp, top = 12.dp, end = 12.dp).tap { sheet = task }, verticalAlignment = Alignment.CenterVertically) {
                            AreaBadge(area, 44.dp); GapW(12.dp)
                            Column(Modifier.weight(1f)) {
                                Text(task.title, style = T.row, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                Text(area?.name ?: "Sin área", style = T.small, color = tone(area?.color).text)
                            }
                        }
                        Row(Modifier.padding(12.dp), horizontalArrangement = rowArrangement) {
                            Chip("Al Inbox", modifier = Modifier.weight(1f)) { store.move(task, "inbox") }
                            Chip("Poner fecha", modifier = Modifier.weight(1f)) { whenFor = task }
                        }
                    }
                    Gap()
                }
            }
        }
    }
    whenFor?.let { WhenSheet(store, it, startAtTime = false) { whenFor = null } }
    sheet?.let { TaskSheet(store, it) { sheet = null } }
}

// --------------------------------------------------------------- Un día

@Composable
fun DayScreen(store: Store, onBack: () -> Unit, onConfirmedTomorrow: () -> Unit) {
    val view = store.openDay
    if (view == null) {
        Column {
            Header("", onBack = onBack)
            // Days other than today are not in the kept copy: say so instead of a blank page.
            if (store.offline && !store.loading)
                Text("Este día se abre al volver la conexión.", Modifier.fillMaxWidth().padding(24.dp), style = T.second, textAlign = TextAlign.Center)
        }
        return
    }
    val isToday = view.day == store.today
    val isTomorrow = view.day == store.tomorrow
    val plannable = isToday || isTomorrow
    val word = if (isToday) "hoy" else "mañana"
    var sheet by remember { mutableStateOf<Task?>(null) }
    var timeFor by remember { mutableStateOf<Task?>(null) }
    var askRest by remember { mutableStateOf(false) }
    var showAll by remember { mutableStateOf(false) }

    // Everything that could be chosen, without repeats. The order is the service's.
    val pool = (view.tasks.filter { !it.done } + view.candidates).distinctBy { it.id }
    // Until confirming, what is chosen is a draft kept here. Confirmed: the real plan.
    // Turning the phone does not lose it.
    var draft by rememberSaveable(view.day, view.confirmed) {
        mutableStateOf(view.tasks.filter { !it.done && it.place == "day" }.sortedBy { it.position ?: 9 }.take(3).map { it.id })
    }
    val chosen: List<Task> =
        if (view.confirmed || !plannable) view.tasks.filter { it.position != null && !it.done }.sortedBy { it.position }
        // In doubt, what is shown is what was sent, in its order. Not a draft rebuilt after turning the phone.
        else (if (store.pendingPlan?.day == view.day) store.pendingIds else draft).mapNotNull { id -> pool.firstOrNull { it.id == id } }
    val others = pool.filter { t -> chosen.none { it.id == t.id } }

    // The today this draft was made with. Confirming says so to the service,
    // so a draft from before midnight is never confirmed as if nothing changed.
    var seenToday by rememberSaveable(view.day, view.confirmed) { mutableStateOf(store.today) }
    val pending = store.pendingPlan?.takeIf { it.day == view.day }
    // While a confirmation is in doubt the draft is what was sent: it cannot change, and it looks so.
    val dim = pending != null
    fun locked(): Boolean { if (pending != null) store.notice = "Primero termina de confirmar."; return pending != null }

    fun choose(t: Task) { if (locked()) return; if (chosen.size >= 3) store.notice = "Tu plan ya tiene 3. Saca una primero." else if (view.confirmed) store.choose(t, view.day) else draft = chosen.map { it.id } + t.id }
    fun unchoose(t: Task) { if (locked()) return; if (view.confirmed) store.unchoose(t) else draft = draft - t.id }
    fun first(t: Task) { if (locked()) return; if (view.confirmed) store.choose(t, view.day, 1) else draft = listOf(t.id) + (draft - t.id) }
    // The day changed under the draft: say it once, and the next press is a decision made knowing it.
    fun dayChanged(): Boolean {
        if (seenToday == store.today) return false
        seenToday = store.today
        store.notice = "Ya es otro día. Revisa tu plan y confirma otra vez."
        return true
    }
    fun origin(t: Task) = when {
        t.place == "inbox" -> "Inbox"
        t.place == "later" -> "Para después"
        t.day == view.day -> t.whenText()
        t.day == store.today -> "Pendiente de hoy"
        t.day != null -> "Pendiente del ${dayName(t.day).substringBefore(' ')}"
        else -> ""
    }

    Column(Modifier.fillMaxSize()) {
        Header(dayName(view.day).replaceFirstChar { it.uppercase() }, if (isToday) "Hoy" else if (isTomorrow) "Mañana" else null, onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
            if (plannable) {
                Label(when {
                    view.rest -> "Día de descanso"
                    chosen.size == 3 -> "Tu plan está completo"
                    else -> "Tu plan · ${chosen.size} elegida${if (chosen.size == 1) "" else "s"}"
                }, Modifier.padding(top = 0.dp))
                if (chosen.isNotEmpty()) Card {
                    chosen.forEachIndexed { i, t ->
                        key(t.id) {
                            if (i > 0) Divider()
                            val area = store.areaOf(t)
                            Row(Modifier.padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp)) {
                                Box(Modifier.padding(top = if (i == 0) 22.dp else 2.dp)) { Number(i + 1) }
                                GapW(12.dp)
                                Column(Modifier.weight(1f)) {
                                    if (i == 0) Text("Lo primero", style = T.small, fontWeight = FontWeight.Bold, color = if (area != null) tone(area.color).text else C.ink)
                                    // "Sacar" sits with the title; the chips below have the whole width.
                                    Row {
                                        Column(Modifier.weight(1f).tap { if (!locked()) sheet = t }) {
                                            Text(t.title, style = T.row, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                            if (area != null) Text(area.name, style = T.small, color = tone(area.color).text)
                                            else if (t.day != view.day) Text(origin(t), style = T.small)
                                        }
                                        Quiet("Sacar", if (dim) C.hint.copy(alpha = 0.6f) else C.soft, Modifier.offset(y = (-10).dp)) { unchoose(t) }
                                    }
                                    Gap(8.dp)
                                    // On a narrow phone the second chip goes below instead of being cut.
                                    FlowRow(horizontalArrangement = rowArrangement, verticalArrangement = rowArrangement) {
                                        Chip(t.startTime?.let { clock(it) } ?: "Poner hora", icon = if (t.startTime != null) I.clock else I.clockPlus, enabled = !dim) {
                                            if (!locked()) timeFor = t
                                        }
                                        if (i > 0) Chip("Poner primera", enabled = !dim) { first(t) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (others.isNotEmpty()) {
                Label(if (plannable) "Otras tareas" else "Anotadas", if (plannable) Modifier else Modifier.padding(top = 0.dp))
                val full = plannable && chosen.size == 3
                val shown = if (showAll) others else if (full) emptyList() else others.take(3)
                if (shown.isNotEmpty()) Card {
                    shown.forEachIndexed { i, t ->
                        key(t.id) {
                            if (i > 0) Divider()
                            Row(Modifier.padding(start = 12.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                AreaBadge(store.areaOf(t), 40.dp); GapW(12.dp)
                                Column(Modifier.weight(1f).tap { if (!locked()) sheet = t }.padding(vertical = 12.dp)) {
                                    Text(t.title, style = T.row, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                    Text(origin(t), style = T.small)
                                }
                                if (plannable) { GapW(8.dp); Chip("Elegir", enabled = !dim) { choose(t) } }
                            }
                        }
                    }
                }
                if (!showAll && others.size > shown.size) {
                    Unfold(if (full) "Ver otras tareas" else "Ver ${others.size - shown.size} más", false) { showAll = true }
                }
            }
            if (!plannable && pool.isEmpty()) Text("Libre. Nada anotado para este día.", Modifier.padding(top = 16.dp, start = 4.dp), style = T.second)
            if (isTomorrow && !view.confirmed && pending == null) {
                Quiet("Mañana descanso", C.soft, Modifier.fillMaxWidth()) { askRest = true }
            }
            if (plannable && view.confirmed) {
                Gap(16.dp)
                Row(Modifier.padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(I.check, C.done); GapW()
                    Text(if (view.rest) "Descanso confirmado" else "${word.replaceFirstChar { it.uppercase() }} confirmado", style = T.row, color = C.doneInk)
                }
            }
        }

        // Below, fixed: the field writes straight into this day, and the button confirms it.
        var draft by androidx.compose.runtime.saveable.rememberSaveable(view.day) { mutableStateOf("") }
        QuickAdd(store, if (isToday) "Para hoy" else "Para el ${dayName(view.day).substringBefore(' ')}", view.day, draft, { draft = it }) {
            // Midnight passed with "Para hoy" on screen: it would go to yesterday. The text stays in the field.
            if (isToday && store.oldCopyDay != null) { store.checkDay(); store.notice = "Ya es otro día. Revisa dónde quieres anotarla."; false }
            else store.capture(it)
        }
        if (plannable && !view.confirmed) {
            Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp)) {
                val min = if (isToday) 1 else 2
                val after = { if (isTomorrow) onConfirmedTomorrow() else onBack() }
                if (pending != null && store.planSending) {
                    MainButton("Confirmando…", enabled = false) {}
                } else if (pending != null) {
                    // Sent without an answer, or never sent: say which, and never "confirmed".
                    val changed = store.planDayChanged
                    Warning(when {
                        pending.sent -> "No pudimos comprobar la confirmación."
                        store.offline -> "Sin conexión. Tu plan todavía no se confirmó."
                        changed && isToday -> "Ya pasó el plazo de la racha. Puedes organizar hoy."
                        changed -> "Ya es otro día. Tu plan no se confirmó."
                        else -> "Tu plan todavía no se confirmó."
                    }, if (store.offline) I.wifiOff else I.clock)
                    Gap(8.dp)
                    if (!pending.sent && store.offline) MainButton("Esperando conexión", enabled = false) {}
                    else if (pending.sent) MainButton("Comprobar", enabled = !store.loading) { store.checkPlan() }
                    else MainButton(if (changed && isToday) "Confirmar hoy" else "Reintentar", enabled = !store.loading) { store.retryPlan() }
                } else {
                    if (isToday) Text("Confirmar hoy no cambia la racha.", Modifier.fillMaxWidth().padding(bottom = 8.dp), style = T.second, textAlign = TextAlign.Center)
                    MainButton(
                        if (chosen.size >= min) "Confirmar $word" else if (isToday) "Elige una para confirmar" else "Elige 2 para confirmar",
                        enabled = chosen.size >= min && !store.loading, icon = if (chosen.size >= min) I.check else null,
                    ) { if (!dayChanged()) store.plan(view.day, chosen.map { it.id }, seenToday, done = after) }
                }
            }
        }
    }
    sheet?.let { TaskSheet(store, it) { if (!locked()) sheet = null } }
    timeFor?.let { WhenSheet(store, it, startAtTime = true, forDay = view.day) { timeFor = null } }
    if (askRest) Confirm("¿Mañana descansas?", "Cuenta para la racha. Tus tareas anotadas se quedan donde están.", "Confirmar descanso", onClose = { askRest = false }) {
        if (!dayChanged()) store.plan(view.day, emptyList(), seenToday, rest = true) { onConfirmedTomorrow() }
    }
}

// ---------------------------------------------------------------- Racha

/** "Última actualización, 9:42 pm": said whenever what is shown may be old. */
fun lastUpdate(store: Store): String? =
    if ((store.offline || store.fromCopy || store.oldCopyDay != null) && store.savedAt > 0)
        "Última actualización, " + java.time.Instant.ofEpochMilli(store.savedAt).atZone(java.time.ZoneId.systemDefault()).toLocalTime()
            .let { clockAt(it.hour * 60 + it.minute) }
    else null

@Composable
fun StreakScreen(store: Store, onPlan: () -> Unit) {
    val s = store.streak
    var inviting by remember { mutableStateOf(false) }
    var withCode by remember { mutableStateOf(false) }
    val has = s?.optBoolean("has_partner") == true
    val partnerName = s?.str("partner_name") ?: ""
    Column(Modifier.fillMaxSize()) {
        Header("Racha", lastUpdate(store) ?: if (s == null) null else if (has) "Tú y $partnerName" else "Todavía sin compañero")
        if (s == null) { NothingYet(store); return@Column }
        val n = s.optInt("streak")
        val me = s.getJSONObject("me")
        val partner = s.optJSONObject("partner")
        val meDone = me.optBoolean("tomorrow_confirmed")
        val partnerDone = partner?.optBoolean("tomorrow_confirmed") == true
        val old = store.oldCopyDay != null   // data of another day: its "mañana" is not tomorrow
        val bothDone = !old && meDone && (!has || partnerDone)
        Screen {
            Card(big = true, color = C.streakBg) {
                Column(Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(I.flame, C.streakInk, 56.dp)
                        GapW(10.dp)
                        Text("$n", style = T.big)
                        GapW(14.dp)
                        Column {
                            Text((if (n == 1) "día" else "días") + (if (has) " juntos" else " planificando"), style = T.inner, color = C.streakInk)
                            if (!store.tomorrow.isEmpty() && !old) Text((if (bothDone) "Mañana listo · " else "Para mañana · ") + dayName(store.tomorrow),
                                style = T.row.copy(fontSize = 15.sp), color = C.streakInk)
                        }
                    }
                    // When it is done, it only says so: no rule, no deadline.
                    if (!bothDone) {
                        Gap(12.dp)
                        Text(if (has) "Sube cuando los dos confirman el plan de mañana." else "Con un compañero, sube cuando los dos confirman.",
                            style = T.second.copy(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold), color = C.streakInk)
                    }
                }
            }
            if (store.streakStale) {
                Gap(8.dp)
                Text("Plan confirmado. Falta actualizar la racha.", Modifier.padding(start = 4.dp), style = T.second)
            }
            Gap()
            if (has && !old) {
                PersonCard(store.name, "Tú", 1, when {
                    me.optBoolean("tomorrow_rest") -> "Mañana descanso"
                    meDone -> me.str("tomorrow_confirmed_at")?.let { "Confirmaste a las $it" } ?: "Confirmaste tu plan"
                    else -> "Pendiente · tienes hasta las 11:59 pm"
                }, meDone)
                Gap(8.dp)
                PersonCard(partnerName, partnerName, 2,
                    if (partnerDone) partner?.str("tomorrow_confirmed_at")?.let { "Confirmó a las $it" } ?: "Confirmó" else "Pendiente", partnerDone)
                Gap()
                if (old) Unit
                else if (!meDone) MainButton("Planificar mañana", icon = I.sunrise, onClick = onPlan)
                else if (!partnerDone) Text("Tu plan está listo. Falta $partnerName.", Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    style = T.second.copy(fontSize = 16.sp), textAlign = TextAlign.Center)
            } else if (!has) {
                MainButton("Invitar a alguien", icon = I.userPlus) { inviting = true }
                Gap(8.dp)
                EdgeButton("Tengo un código", icon = I.ticket, edge = false) { withCode = true }
            }

            val days = s.optJSONArray("days").objects().filter { it.getString("status") != "pendiente" }
            if (days.isNotEmpty()) {
                Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.Bottom) {
                    Box(Modifier.weight(1f)) { Label("Días planificados") }
                    if (has) Text("Confirmado la noche antes", Modifier.padding(bottom = 8.dp, end = 4.dp), style = T.small)
                }
                Card {
                    days.forEachIndexed { i, d ->
                        if (i > 0) Divider()
                        val reset = d.getString("status") == "reiniciada"
                        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(shortDay(d.getString("day")), Modifier.width(80.dp), style = T.row)
                            Text(if (reset) "Se reinició: faltó un plan"
                                 else listOfNotNull(d.str("me")?.let { "Tú $it" }, d.str("partner")?.let { "$partnerName $it" }).joinToString(" · ").ifEmpty { "Descanso" },
                                style = T.second.copy(fontSize = 15.sp), color = if (reset) C.danger else C.soft)
                        }
                    }
                }
            }
        }
    }
    if (inviting) InviteSheet(store) { inviting = false }
    if (withCode) CodeSheet(store) { withCode = false }
}

@Composable
private fun PersonCard(name: String, label: String, letters: Int, text: String, done: Boolean) {
    Card {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(name, 44.dp, letters); GapW(14.dp)
            Column(Modifier.weight(1f)) {
                Text(label, style = T.row)
                Text(text, style = T.second, color = C.soft)   // the mark on the right says the state
            }
            StateMark(done)
        }
    }
}

// --------------------------------------------------------------- Perfil

@Composable
fun ProfileScreen(store: Store, onBack: () -> Unit, onConnect: () -> Unit) {
    val context = LocalContext.current
    val s = store.streak
    val has = s?.optBoolean("has_partner") == true
    var rename by remember { mutableStateOf(false) }
    var partnerSheet by remember { mutableStateOf(false) }
    var askLeave by remember { mutableStateOf(false) }
    var inviting by remember { mutableStateOf(false) }
    var withCode by remember { mutableStateOf(false) }
    var alarmAt by remember { mutableStateOf(PlanAlarm.hour(context) to PlanAlarm.minute(context)) }
    Column(Modifier.fillMaxSize()) {
        Header("Perfil", onBack = onBack)
        Screen {
            Card {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Avatar(store.name, 56.dp); GapW(14.dp)
                    Column(Modifier.weight(1f)) {
                        Text(store.name, style = T.row.copy(fontSize = 18.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(store.api.email, style = T.second, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Box(Modifier.size(48.dp).clip(CircleShape).background(C.bg).named("Cambiar tu nombre").clickable { rename = true }, contentAlignment = Alignment.Center) {
                        Icon(I.pencil, C.ink, 22.dp)
                    }
                }
            }
            Gap()
            Card {
                SettingRow(I.link, "Conectar con Claude", onClick = onConnect)
                Divider()
                SettingRow(I.users, "Racha con", if (has) s?.str("partner_name") else "Sin compañero") { partnerSheet = true }
            }
            Gap()
            Card {
                SettingRow(I.alarm, "Alarma para planificar", clockAt(alarmAt.first * 60 + alarmAt.second)) {
                    android.app.TimePickerDialog(context, { _, h, m -> PlanAlarm.setTime(context, h, m); alarmAt = h to m },
                        alarmAt.first, alarmAt.second, false).show()
                }
                val problem = PlanAlarm.problem(context)
                if (problem != null) {
                    Text(problem.text + " Toca para arreglarlo.", Modifier.fillMaxWidth().clickable { runCatching { context.startActivity(problem.fix) } }
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp), style = T.second, color = C.danger)
                } else {
                    Text("Suena solo si mañana no está confirmado.", Modifier.padding(start = 66.dp, end = 16.dp, bottom = 14.dp), style = T.small)
                }
            }
            Gap()
            Card { SettingRow(I.logout, "Cerrar sesión", color = C.danger) { store.signOut() } }
        }
    }
    if (rename) RenameSheet(store.name, "Tu nombre", { rename = false }) { store.saveName(it); rename = false }
    if (partnerSheet) {
        if (has) PartnerSheet(store, onClose = { partnerSheet = false }) { partnerSheet = false; askLeave = true }
        else NoPartnerSheet(onClose = { partnerSheet = false }, onInvite = { partnerSheet = false; inviting = true }, onCode = { partnerSheet = false; withCode = true })
    }
    if (inviting) InviteSheet(store) { inviting = false }
    if (withCode) CodeSheet(store) { withCode = false }
    if (askLeave) Confirm("¿Salir de la racha?", "Se pierde la racha de ${plural(s?.optInt("streak") ?: 0, "día", "días")} para los dos.", "Salir de la racha",
        danger = true, onClose = { askLeave = false }) { store.leaveDuo() }
}

/** The address of the connector and the key, seen once. */
@Composable
fun ConnectScreen(store: Store, onBack: () -> Unit) {
    val context = LocalContext.current
    var askKey by remember { mutableStateOf(false) }
    // The key is seen once: leaving this screen forgets it. Turning the phone is not leaving.
    DisposableEffect(Unit) { onDispose { if ((context as? android.app.Activity)?.isChangingConfigurations != true) store.connectorKey = null } }
    val key = store.connectorKey
    Column(Modifier.fillMaxSize()) {
        Header("Conectar con Claude", "Para que Claude maneje tus tareas", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Text("En Claude, agrega un conector propio con esta dirección y tu clave.", Modifier.padding(start = 4.dp, end = 4.dp, top = 12.dp), style = T.second.copy(fontSize = 16.sp, lineHeight = 22.sp))
            Label("Dirección", color = C.ink)
            CopyCard(store.api.connectorUrl) { copyText(context, store.api.connectorUrl, store) }
            Label("Tu clave", color = C.ink)
            if (key != null) {
                CopyCard(if (key.length > 20) key.take(12) + "…" + key.takeLast(4) else key, code = true) { copyText(context, key, store) }
                Gap()
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(C.streakBg).padding(16.dp)) {
                    Icon(I.key, C.streakInk, 24.dp); GapW(12.dp)
                    Text("Solo se ve ahora. Guárdala en Claude. Si la pierdes, crea otra.", style = T.row.copy(fontWeight = FontWeight.SemiBold), color = C.streakInk)
                }
            } else {
                Card { Text("Por seguridad, la clave se ve una sola vez, al crearla.", Modifier.padding(16.dp), style = T.second) }
            }
        }
        Column(Modifier.padding(16.dp)) {
            if (key != null) {
                MainButton("Listo", icon = I.check, onClick = onBack)
                Quiet("Crear otra clave", C.danger, Modifier.fillMaxWidth()) { askKey = true }
                Text("Crear otra anula esta. Claude dejará de entrar hasta que pegues la nueva.", Modifier.fillMaxWidth(), style = T.second, textAlign = TextAlign.Center)
            } else {
                MainButton("Crear mi clave", icon = I.key, enabled = !store.loading) { askKey = true }
            }
        }
    }
    if (askKey) Confirm(if (key != null) "Crear otra clave" else "Crear mi clave", "Si ya tenías una clave, deja de funcionar. Claude dejará de entrar hasta que pegues la nueva.",
        "Crear clave", onClose = { askKey = false }) { store.createKey() }
}

@Composable
private fun CopyCard(text: String, code: Boolean = false, onCopy: () -> Unit) {
    Card {
        Row(Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text, Modifier.weight(1f), style = if (code) T.code.copy(fontSize = 16.sp) else T.row.copy(fontWeight = FontWeight.SemiBold))
            GapW(8.dp)
            Chip("Copiar", icon = I.copy, onClick = onCopy)
        }
    }
}

@Suppress("unused") private val keepArrangement = Arrangement.Top
