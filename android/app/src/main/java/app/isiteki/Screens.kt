package app.isiteki

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun Screen(content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 80.dp), content = content)

/** Title, and under it the time (or "Sin hora") and the area. Touching it opens the actions. */
@Composable
fun TaskText(store: Store, task: Task, modifier: Modifier = Modifier, extra: String? = null, onClick: () -> Unit) {
    val area = store.areaOf(task)
    Column(modifier.clickable(onClick = onClick).padding(vertical = 10.dp)) {
        Text(task.title, style = T.row, maxLines = 3, overflow = TextOverflow.Ellipsis)
        Row {
            Text(extra ?: task.whenText(), style = T.small)
            if (area != null) Text(" · ${area.name}", style = T.small, color = tone(area.color).text)
        }
    }
}

// ------------------------------------------------------------------ Hoy

@Composable
fun TodayScreen(store: Store, onStreak: () -> Unit, onProfile: () -> Unit, onDay: (String) -> Unit) {
    val view = store.todayView
    val haptic = LocalHapticFeedback.current
    var sheet by remember { mutableStateOf<Task?>(null) }
    var showMore by remember { mutableStateOf(false) }
    fun done(t: Task) { haptic.performHapticFeedback(HapticFeedbackType.LongPress); store.complete(t) }

    Column(Modifier.fillMaxSize()) {
        // A copy of another day is never shown under the word "Hoy".
        Header(if (store.oldCopyDay != null) "Última copia" else "Hoy", view?.name?.replaceFirstChar { it.uppercase() }) {
            Row(Modifier.clip(RoundedCornerShape(16.dp)).background(C.streakBg).clickable(onClick = onStreak).padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(I.flame, C.streakInk, 20.dp)
                Text(" ${store.streak?.optInt("streak") ?: 0}", style = T.row, color = C.streakInk)
            }
            GapW()
            Box(Modifier.size(44.dp).clip(CircleShape).background(C.card).clickable(onClick = onProfile), contentAlignment = Alignment.Center) {
                Text(store.name.take(1).uppercase(), style = T.row)
            }
        }
        if (view == null) return@Column
        Screen {
            val chosen = view.tasks.filter { it.position != null }.sortedBy { it.position }
            val pending = chosen.filter { !it.done }
            val noted = view.tasks.filter { it.position == null && !it.done }
            val doneCount = view.tasks.count { it.done }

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
                            }, style = T.second)
                            Gap(16.dp)
                            MainButton("Planificar hoy") { onDay(store.today) }
                        }
                    }
                    if (noted.isNotEmpty()) {
                        Gap()
                        Card { noted.forEachIndexed { i, t ->
                            if (i > 0) Divider()
                            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                                TaskText(store, t, Modifier.weight(1f)) { sheet = t }
                                AreaBadge(store.areaOf(t), 36.dp)
                            }
                        } }
                    }
                }
                pending.isEmpty() && view.status == "listo" -> Card(big = true, color = C.doneBg) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Listo por hoy", style = T.first, color = C.doneInk)
                        Gap(8.dp)
                        Text("Terminaste lo que elegiste. Lo demás puede esperar.", style = T.second, color = C.doneInk)
                    }
                }
                pending.isEmpty() -> Card(big = true) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Hoy sin plan", style = T.first)
                        Gap(16.dp)
                        MainButton("Planificar hoy") { onDay(store.today) }
                    }
                }
                else -> {
                    val first = pending.first()
                    val area = store.areaOf(first)
                    val t = tone(area?.color)
                    Card(big = true) {
                        Column(Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AreaBadge(area)
                                GapW(12.dp)
                                Column(Modifier.weight(1f)) {
                                    Text("Lo primero", style = T.second, fontWeight = FontWeight.Bold)
                                    if (area != null) Text(area.name, style = T.small, color = t.text)
                                }
                                Text(first.whenText(), style = T.small)
                            }
                            Gap()
                            Text(first.title, Modifier.fillMaxWidth().clickable { sheet = first }, style = T.first)
                            Gap(16.dp)
                            MainButton("Hecha", enabled = !store.offline, color = t.strong) { done(first) }
                        }
                    }
                    if (pending.size > 1) {
                        Gap()
                        Card { pending.drop(1).forEachIndexed { i, task ->
                            if (i > 0) Divider()
                            val a = store.areaOf(task)
                            Row(Modifier.padding(start = 4.dp, end = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(tone(a?.color).strong, !store.offline) { done(task) }
                                TaskText(store, task, Modifier.weight(1f)) { sheet = task }
                                AreaBadge(a, 36.dp)
                            }
                        } }
                    }
                }
            }

            if (view.confirmed && (noted.isNotEmpty() || doneCount > 0)) {
                val label = listOfNotNull(
                    if (doneCount > 0) "$doneCount hecha${if (doneCount > 1) "s" else ""}" else null,
                    if (noted.isNotEmpty()) "${noted.size} anotada${if (noted.size > 1) "s" else ""}" else null,
                ).joinToString(" y ")
                Quiet(if (showMore) "Ocultar" else "Ver $label") { showMore = !showMore }
                if (showMore) Card {
                    (noted + view.tasks.filter { it.done }).forEachIndexed { i, task ->
                        if (i > 0) Divider()
                        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            TaskText(store, task, Modifier.weight(1f), extra = if (task.done) "Hecha" else null) { if (!task.done) sheet = task }
                            if (task.done) Quiet("Deshacer") { store.complete(task, false) }
                            else AreaBadge(store.areaOf(task), 36.dp)
                        }
                    }
                }
            }

            Gap(16.dp)
            if (store.oldCopyDay != null) {
                // These data are of another day: their "mañana" is not tomorrow. Nothing is said about it.
            } else if (store.tomorrowConfirmed) {
                Row(Modifier.fillMaxWidth().clickable { onDay(store.tomorrow) }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(I.check, C.done); GapW(12.dp)
                    Text("Mañana listo", Modifier.weight(1f), style = T.row, color = C.doneInk)
                    Icon(I.next, C.soft)
                }
            } else {
                val partnerDone = store.streak?.optJSONObject("partner")?.optBoolean("tomorrow_confirmed") == true
                val night = java.time.LocalTime.now().hour >= 21 || partnerDone
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(if (night) C.streakBg else Color.Transparent)
                    .clickable { onDay(store.tomorrow) }.padding(horizontal = if (night) 16.dp else 0.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(I.sunrise, if (night) C.streakInk else C.ink); GapW(12.dp)
                    Column(Modifier.weight(1f)) {
                        Text("Planificar mañana", style = T.row, color = if (night) C.streakInk else C.ink)
                        if (night) Text(
                            (if (partnerDone) "${store.streak?.optString("partner_name")} ya confirmó. " else "") + "Tienes hasta las 11:59 pm",
                            style = T.small, color = C.streakInk)
                    }
                    Icon(I.next, if (night) C.streakInk else C.soft)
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
    var whenFor by remember { mutableStateOf<Task?>(null) }
    var replaceFor by remember { mutableStateOf<Task?>(null) }
    Column(Modifier.fillMaxSize()) {
        Header("Inbox", if (store.inbox.isEmpty()) "Nada pendiente de decidir" else "${store.inbox.size} por decidir")
        Screen {
            // What the service did not accept stays here until it is corrected or discarded.
            store.rejected.forEach { r ->
                Card(color = Color(0xFFFDE7E4)) {
                    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
                        Text("No se guardó", style = T.small, color = C.danger)
                        Text(r.title, style = T.row, maxLines = 3, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                        Text(r.reason, style = T.second)
                    }
                    Row(Modifier.padding(horizontal = 8.dp).padding(bottom = 4.dp)) {
                        Quiet("Corregir") { fixing = r }
                        Quiet("Descartar", C.danger) { store.dropRejected(r) }
                    }
                }
                Gap(8.dp)
            }
            store.inbox.forEach { task ->
                Card {
                    Row(Modifier.padding(start = 16.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        AreaBadge(store.areaOf(task), 36.dp)
                        GapW(12.dp)
                        Text(task.title, Modifier.weight(1f).clickable { sheet = task }.padding(vertical = 8.dp), style = T.row)
                        Box(Modifier.size(48.dp).clickable { sheet = task }, contentAlignment = Alignment.Center) { Icon(I.dots, C.soft) }
                    }
                    Row(Modifier.padding(horizontal = 8.dp).padding(bottom = 4.dp)) {
                        Quiet("Hoy") {
                            val full = store.todayView?.let { v -> v.confirmed && v.tasks.count { it.position != null && !it.done } >= 3 } == true
                            if (full) replaceFor = task else store.toToday(task)
                        }
                        Quiet("Mañana") { store.move(task, "day", store.tomorrow) }
                        Quiet("Otro día") { whenFor = task }
                    }
                }
                Gap(8.dp)
            }
            Gap(8.dp)
            Card {
                Row(Modifier.fillMaxWidth().clickable(onClick = onLater).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Para después", Modifier.weight(1f), style = T.row)
                    Text("${store.later.size} sin fecha", style = T.second)
                    GapW(); Icon(I.next, C.soft)
                }
            }
        }
    }
    sheet?.let { TaskSheet(store, it) { sheet = null } }
    whenFor?.let { WhenSheet(store, it, startAtTime = false) { whenFor = null } }
    replaceFor?.let { ReplaceSheet(store, it) { replaceFor = null } }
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
                Card {
                    Text(task.title, Modifier.fillMaxWidth().clickable { sheet = task }.padding(start = 16.dp, end = 16.dp, top = 14.dp), style = T.row)
                    Row(Modifier.padding(horizontal = 8.dp)) {
                        Quiet("Al Inbox") { store.move(task, "inbox") }
                        Quiet("Poner fecha") { whenFor = task }
                    }
                }
                Gap(8.dp)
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
    if (view == null) { Header("", onBack = onBack); return }
    val isToday = view.day == store.today
    val isTomorrow = view.day == store.tomorrow
    val plannable = isToday || isTomorrow
    val word = if (isToday) "hoy" else "mañana"
    var sheet by remember { mutableStateOf<Task?>(null) }
    var askRest by remember { mutableStateOf(false) }
    var showAll by remember { mutableStateOf(false) }

    // Everything that could be chosen, without repeats. The order is the service's.
    val pool = (view.tasks.filter { !it.done } + view.candidates).distinctBy { it.id }
    // Until confirming, what is chosen is a draft kept here. Confirmed: the real plan.
    var draft by remember(view.day, view.confirmed) {
        mutableStateOf(view.tasks.filter { !it.done && it.place == "day" }.sortedBy { it.position ?: 9 }.take(3).map { it.id })
    }
    val chosen: List<Task> =
        if (view.confirmed || !plannable) view.tasks.filter { it.position != null && !it.done }.sortedBy { it.position }
        // In doubt, what is shown is what was sent, in its order. Not a draft rebuilt after turning the phone.
        else (if (store.pendingPlan?.day == view.day) store.pendingIds else draft).mapNotNull { id -> pool.firstOrNull { it.id == id } }
    val others = pool.filter { t -> chosen.none { it.id == t.id } }

    // The today this draft was made with. Confirming says so to the service,
    // so a draft from before midnight is never confirmed as if nothing changed.
    var seenToday by remember(view.day, view.confirmed) { mutableStateOf(store.today) }
    val pending = store.pendingPlan?.takeIf { it.day == view.day }
    // While a confirmation is in doubt the draft is what was sent: it cannot change.
    fun locked(): Boolean { if (pending != null) store.notice = "Primero termina de confirmar."; return pending != null }

    fun choose(t: Task) { if (locked()) return; if (view.confirmed) store.choose(t, view.day) else if (draft.size < 3) draft = draft + t.id else store.notice = "Tu plan ya tiene 3. Saca una primero." }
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
        Screen {
            if (plannable) {
                Label(when {
                    view.rest -> "Día de descanso"
                    chosen.size == 3 -> "Tu plan está completo"
                    else -> "Tu plan · ${chosen.size} elegida${if (chosen.size == 1) "" else "s"}"
                })
                if (isToday && !view.confirmed) Text("Confirmar hoy no cambia la racha.", Modifier.padding(start = 4.dp, bottom = 8.dp), style = T.second)
                if (chosen.isNotEmpty()) Card {
                    chosen.forEachIndexed { i, t ->
                        if (i > 0) Divider()
                        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(if (i == 0) "Lo primero" else "${i + 1}", Modifier.weight(1f), style = T.small, fontWeight = FontWeight.Bold)
                                Quiet("Sacar") { unchoose(t) }
                            }
                            TaskText(store, t, extra = if (t.day == view.day) null else origin(t)) { if (!locked()) sheet = t }
                            if (i > 0) Chip("Poner primera") { first(t) }
                        }
                    }
                }
            }
            if (others.isNotEmpty()) {
                Label(if (plannable) "Otras tareas" else "Anotadas")
                val full = plannable && chosen.size == 3
                val shown = if (showAll) others else if (full) emptyList() else others.take(3)
                if (shown.isNotEmpty()) Card {
                    shown.forEachIndexed { i, t ->
                        if (i > 0) Divider()
                        Row(Modifier.padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            TaskText(store, t, Modifier.weight(1f), extra = origin(t)) { if (!locked()) sheet = t }
                            if (plannable) Chip("Elegir") { choose(t) }
                        }
                    }
                }
                if (!showAll && others.size > shown.size) {
                    Quiet(if (full) "Ver otras tareas" else "Ver ${others.size - shown.size} más") { showAll = true }
                }
            }
            if (!plannable && pool.isEmpty()) Text("Nada anotado para este día.", Modifier.padding(top = 16.dp), style = T.second)

            if (plannable && !view.confirmed) {
                Gap(20.dp)
                val min = if (isToday) 1 else 2
                val after = { if (isTomorrow) onConfirmedTomorrow() else onBack() }
                if (pending != null && store.planSending) {
                    MainButton("Confirmando…", enabled = false) {}
                } else if (pending != null) {
                    // Sent without an answer, or never sent: say which, and never "confirmed".
                    val changed = store.planDayChanged
                    Text(if (pending.sent) "No pudimos comprobar la confirmación." else if (store.offline) "Sin conexión. Tu plan todavía no se confirmó." else if (changed) "Ya es otro día. Tu plan no se confirmó." else "Tu plan todavía no se confirmó.",
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFFFDE7E4)).padding(14.dp),
                        style = T.second, color = C.danger)
                    Gap(8.dp)
                    if (!pending.sent && store.offline) MainButton("Esperando conexión", enabled = false) {}
                    else if (pending.sent) MainButton("Comprobar", enabled = !store.loading) { store.checkPlan() }
                    else MainButton(if (changed && isToday) "Confirmar hoy" else "Reintentar", enabled = !store.loading) { store.retryPlan() }
                } else {
                    MainButton(
                        if (chosen.size >= min) "Confirmar $word" else if (isToday) "Elige una para confirmar" else "Elige 2 para confirmar",
                        enabled = chosen.size >= min && !store.loading,
                    ) { if (!dayChanged()) store.plan(view.day, chosen.map { it.id }, seenToday, done = after) }
                    if (isTomorrow) Quiet("Mañana descanso", modifier = Modifier.fillMaxWidth()) { askRest = true }
                }
            }
            if (plannable && view.confirmed) {
                Gap(16.dp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(I.check, C.done); GapW()
                    Text(if (view.rest) "Descanso confirmado" else "${word.replaceFirstChar { it.uppercase() }} confirmado", style = T.row, color = C.doneInk)
                }
            }
        }
    }
    sheet?.let { TaskSheet(store, it) { if (!locked()) sheet = null } }
    if (askRest) Confirm("¿Mañana descansas?", "Cuenta para la racha. Tus tareas anotadas se quedan donde están.", "Confirmar descanso", onClose = { askRest = false }) {
        if (!dayChanged()) store.plan(view.day, emptyList(), seenToday, rest = true) { onConfirmedTomorrow() }
    }
}

// ---------------------------------------------------------------- Racha

@Composable
fun StreakScreen(store: Store, onPlan: () -> Unit) {
    val s = store.streak
    Column(Modifier.fillMaxSize()) {
        // Without connection the streak may be old: say from when it is.
        Header("Racha", if ((store.offline || store.fromCopy || store.oldCopyDay != null) && store.savedAt > 0) "Última actualización, " + clock(
            java.time.Instant.ofEpochMilli(store.savedAt).atZone(java.time.ZoneId.systemDefault()).toLocalTime().let { "%02d:%02d".format(it.hour, it.minute) }) else null)
        if (s == null) return@Column
        val n = s.optInt("streak")
        val has = s.optBoolean("has_partner")
        val me = s.getJSONObject("me")
        val partner = s.optJSONObject("partner")
        val partnerName = s.str("partner_name") ?: ""
        val meDone = me.optBoolean("tomorrow_confirmed")
        val bothDone = meDone && (!has || partner?.optBoolean("tomorrow_confirmed") == true)
        Screen {
            Card(big = true, color = C.streakBg) {
                Column(Modifier.padding(24.dp)) {
                    Text("$n", fontSize = androidx.compose.ui.unit.TextUnit(68f, androidx.compose.ui.unit.TextUnitType.Sp), fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, color = C.streakInk)
                    Text((if (n == 1) "día" else "días") + (if (has) " juntos" else " planificando"), style = T.row, color = C.streakInk)
                    Gap(8.dp)
                    Text(if (bothDone) "Mañana listo · ${dayName(store.tomorrow)}"
                         else if (has) "Sube cuando los dos confirman el plan de mañana."
                         else "Sube cada noche que confirmas el plan de mañana.", style = T.second, color = C.streakInk)
                }
            }
            Label("Para mañana")
            Card {
                StreakRow("Tú", if (me.optBoolean("tomorrow_rest")) "Mañana descanso"
                    else if (meDone) "Confirmaste a las ${me.optString("tomorrow_confirmed_at")}" else "Pendiente · tienes hasta las 11:59 pm", meDone)
                if (has && partner != null) {
                    Divider()
                    val pd = partner.optBoolean("tomorrow_confirmed")
                    StreakRow(partnerName, if (pd) "Confirmó a las ${partner.optString("tomorrow_confirmed_at")}" else "Pendiente", pd)
                }
            }
            Gap()
            if (!meDone) MainButton("Planificar mañana", onClick = onPlan)
            else if (has && !bothDone) Text("Tu plan está listo. Falta $partnerName.", style = T.second)
            if (!has) { Gap(); Text("Todavía no tienes compañero. Invita a alguien desde tu perfil.", style = T.second) }

            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.Bottom) {
                Box(Modifier.weight(1f)) { Label("Días planificados") }
                Text("Confirmado la noche antes", Modifier.padding(bottom = 8.dp), style = T.small)
            }
            Card {
                s.optJSONArray("days").objects().forEachIndexed { i, d ->
                    if (i > 0) Divider()
                    val status = d.getString("status")
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(d.getString("name").replaceFirstChar { it.uppercase() }, Modifier.weight(1f), style = T.row)
                        Text(when (status) {
                            "reiniciada" -> "Se reinició: faltó un plan"
                            "pendiente" -> "Pendiente"
                            else -> listOfNotNull(d.str("me")?.let { "Tú $it" }, d.str("partner")?.let { "$partnerName $it" }).joinToString(" · ")
                        }, style = T.small, color = if (status == "reiniciada") C.danger else C.soft)
                    }
                }
            }
        }
    }
}

@Composable
private fun StreakRow(who: String, text: String, done: Boolean) {
    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(who, style = T.row)
            Text(text, style = T.small, color = if (done) C.doneInk else C.soft)
        }
        if (done) Icon(I.check, C.done)
    }
}

// --------------------------------------------------------------- Perfil

@Composable
fun ProfileScreen(store: Store, onBack: () -> Unit) {
    val context = LocalContext.current
    val s = store.streak
    val has = s?.optBoolean("has_partner") == true
    var rename by remember { mutableStateOf(false) }
    var askLeave by remember { mutableStateOf(false) }
    var askCode by remember { mutableStateOf(false) }
    var askKey by remember { mutableStateOf(false) }
    fun copy(text: String) {
        // Marked as sensitive, so the system does not show it in the clipboard preview.
        val clip = ClipData.newPlainText("Isiteki", text)
        clip.description.extras = android.os.PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE", true) }
        (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(clip)
        store.notice = "Copiado."
    }

    // The key is seen once: leaving this screen forgets it.
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { store.connectorKey = null } }
    Column(Modifier.fillMaxSize()) {
        Header("Perfil", onBack = onBack)
        Screen {
            Card {
                Row(Modifier.fillMaxWidth().clickable { rename = true }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(store.name, style = T.row)
                        Text(store.api.email, style = T.second)
                    }
                    Text("Cambiar nombre", style = T.small)
                }
            }
            Label("Racha con")
            Card {
                Column(Modifier.padding(16.dp)) {
                    if (has) {
                        Text(s?.optString("partner_name") ?: "", style = T.row)
                        Quiet("Salir de la racha", C.danger) { askLeave = true }
                    } else {
                        Text("Sin compañero", style = T.row)
                        Gap()
                        val code = store.inviteCode
                        if (code == null) {
                            Row(horizontalArrangement = rowArrangement) {
                                Chip("Invitar") { store.invite() }
                                Chip("Tengo un código") { askCode = true }
                            }
                        } else {
                            Text(code, style = T.first)
                            Text("Vale 7 días y sirve una sola vez.", style = T.second)
                            Gap(8.dp)
                            Chip("Compartir código") {
                                context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain")
                                    .putExtra(Intent.EXTRA_TEXT, "Hagamos racha en Isiteki. Mi código: $code"), null))
                            }
                        }
                    }
                }
            }
            Label("Conectar con Claude")
            Card {
                Column(Modifier.padding(16.dp)) {
                    Text(store.api.connectorUrl, style = T.second)
                    Gap(8.dp)
                    val key = store.connectorKey
                    if (key == null) {
                        Chip("Crear mi clave") { askKey = true }
                    } else {
                        Text(key, style = T.small)
                        Text("Solo se ve esta vez. Cópiala ahora.", style = T.second, color = C.danger)
                        Gap(8.dp)
                        Chip("Copiar") { copy(key) }
                    }
                }
            }
            Label("Alarma para planificar")
            Card {
                var alarmAt by remember { mutableStateOf(PlanAlarm.hour(context) to PlanAlarm.minute(context)) }
                Row(Modifier.fillMaxWidth().clickable {
                    android.app.TimePickerDialog(context, { _, h, m -> PlanAlarm.setTime(context, h, m); alarmAt = h to m },
                        alarmAt.first, alarmAt.second, false).show()
                }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(clock("%02d:%02d".format(alarmAt.first, alarmAt.second)), style = T.row)
                        Text("Suena solo si mañana no está confirmado.", style = T.second)
                    }
                    Text("Cambiar", style = T.small)
                }
                PlanAlarm.problem(context)?.let { p ->
                    Text(p.text + " Toca para arreglarlo.", Modifier.fillMaxWidth().clickable { runCatching { context.startActivity(p.fix) } }
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp), style = T.second, color = C.danger)
                }
            }
            Gap(24.dp)
            Quiet("Cerrar sesión", C.danger, Modifier.fillMaxWidth()) { store.signOut() }
        }
    }
    if (rename) RenameSheet(store.name, "Tu nombre", { rename = false }) { store.saveName(it); rename = false }
    if (askCode) RenameSheet("", "Código de invitación", { askCode = false }) { store.acceptInvite(it); askCode = false }
    if (askLeave) Confirm("¿Salir de la racha?", "Se pierde la racha de ${s?.optInt("streak") ?: 0} días.", "Salir de la racha", danger = true, onClose = { askLeave = false }) { store.leaveDuo() }
    if (askKey) Confirm("Crear mi clave", "Si ya tenías una clave, deja de funcionar.", "Crear clave", onClose = { askKey = false }) { store.createKey() }
}

@Suppress("unused") private val keepLocalDate = LocalDate.MIN
