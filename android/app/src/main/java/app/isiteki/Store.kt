package app.isiteki

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject

/** A task as it was written, before the service knows it. */
data class NewTask(
    val title: String, val day: String? = null, val startTime: String? = null,
    val durationMin: Int? = null, val priority: Int = 4, val areaId: String? = null,
)

/** What one day looks like, as the service returns it. */
data class DayView(
    val day: String, val name: String, val confirmed: Boolean, val rest: Boolean,
    val status: String, val tasks: List<Task>, val candidates: List<Task>, val candidatesTotal: Int,
)

/** Everything the screens show. Loaded from the service; the app decides nothing. */
class Store(app: Application) : AndroidViewModel(app) {
    val api = Api.get(app)

    // Captures wait here until the service says "saved". One queue per
    // person, kept in the phone: it survives closing the app and signing out.
    // The rules of the queue are in CaptureQueue; this is only where it is kept.
    private val queuePrefs = app.getSharedPreferences("capture_queue", android.content.Context.MODE_PRIVATE)
    private val slot = object : Slot {
        override fun read(key: String) = queuePrefs.getString(key, null)
        override fun write(key: String, value: String): Boolean {
            val old = queuePrefs.getString(key, null)
            if (queuePrefs.edit().putString(key, value).commit()) return true
            // Not on the disk: then not in memory either, so nobody believes it was saved.
            queuePrefs.edit().apply { if (old == null) remove(key) else putString(key, old) }.apply()
            return false
        }
    }
    private var queue = CaptureQueue(slot, api.userId)
    private val sending = Mutex()
    var waiting by mutableStateOf(queue.waiting().size); private set
    /** Captures the service did not accept. They stay until the person corrects or discards them. */
    var rejected by mutableStateOf(queue.rejected()); private set
    private fun showQueue() { waiting = queue.waiting().size; rejected = queue.rejected() }
    private fun openQueue() { queue = CaptureQueue(slot, api.userId); showQueue() }

    // One reload at a time. Asked again meanwhile: one more when it ends,
    // never several at once.
    private var reloading = false
    private var reloadAgain = false
    // Whoever loads, loads alone and asks the service after getting its
    // turn: an older answer can never land on top of a newer one.
    private val loadTurn = Mutex()
    // Grows with every answer to a write. A read that began before is of
    // the world as it was: it is thrown away and asked again.
    private var writes = 0
    // The day it was, in the service's zone, when what is on screen was loaded.
    private var loadedOn by mutableStateOf("")
    private var clockLooks by mutableStateOf(0)
    /** True while what is on screen is the kept copy, not an answer from the service in this opening. */
    var fromCopy by mutableStateOf(false); private set

    // The last thing the service showed, kept to open at once and without
    // internet. It is only for reading: nothing is decided from it.
    private val copyPrefs = app.getSharedPreferences("last_copy", android.content.Context.MODE_PRIVATE)
    private var timezone = ""
    /** When the copy on screen was taken (phone clock, only to say "Última actualización"). */
    var savedAt by mutableStateOf(0L); private set

    var signedIn by mutableStateOf(api.signedIn); private set
    /** One sign-in at a time. Not `loading`: other actions also use that one. */
    var signingIn by mutableStateOf(false); private set
    var offline by mutableStateOf(false); private set
    var loading by mutableStateOf(false); private set
    /** One short line for the person: what just happened, or why it did not. */
    var notice: String?
        get() = said
        set(value) { said = value; undo = null }   // "Deshacer" belongs to its notice: a new one never keeps the old one's
    private var said by mutableStateOf<String?>(null)
    /** "Deshacer" for the last thing done, if it can be undone. Set after its notice. */
    var undo by mutableStateOf<(() -> Unit)?>(null)

    var today by mutableStateOf(""); private set
    var tomorrow by mutableStateOf(""); private set
    var nextDays by mutableStateOf(listOf<Pair<String, String>>()); private set
    var todayView by mutableStateOf<DayView?>(null); private set
    var tomorrowConfirmed by mutableStateOf(false); private set
    var inbox by mutableStateOf(listOf<Task>()); private set
    var later by mutableStateOf(listOf<Task>()); private set
    var areas by mutableStateOf(listOf<Area>()); private set
    var streak by mutableStateOf<JSONObject?>(null); private set
    var name by mutableStateOf(""); private set
    var openDay by mutableStateOf<DayView?>(null); private set
    /** The day the person asked to open. Without connection it stays empty until the connection returns. */
    private var wantedDay: String? = null
    val dayAsked: Boolean get() = wantedDay != null

    init {
        if (signedIn) {
            runCatching { copyPrefs.getString("copy_" + queue.owner, null)?.let { show(JSONObject(it), live = false) } }
            refresh()
        }
        // When the connection comes back, send what was waiting and reload.
        val cm = app.getSystemService(android.net.ConnectivityManager::class.java)
        cm?.registerDefaultNetworkCallback(object : android.net.ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) {
                if (!signedIn) return
                // A confirmation in doubt is settled first, by asking. It is never sent again by itself.
                if (pendingPlan != null) checkPlan() else if (offline || waiting > 0) refresh()
            }
        }, android.os.Handler(android.os.Looper.getMainLooper()))   // on the screens' own thread, like every other reload
    }

    private var offlineSeen = 0
    private fun wentOffline() { offline = true; offlineSeen++ }

    private fun run(showLoading: Boolean = false, block: suspend () -> Unit): Unit {
        viewModelScope.launch {
            if (showLoading) loading = true
            try {
                val before = offlineSeen
                block()
                if (offlineSeen == before) offline = false   // only a call that really got through clears it
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e   // signed out meanwhile: nothing of this answer is kept
            } catch (e: Offline) {
                wentOffline()
                notice = "Sin conexión. Eso necesita conexión."
            } catch (e: SignedOut) {
                signOut()   // the session ran out: the very same closing as leaving by hand
                notice = "Tu sesión se cerró. Entra otra vez: lo que anotaste sigue guardado."
            } catch (e: Exception) {
                android.util.Log.e("isiteki", "call failed: ${e.javaClass.simpleName}")
                notice = "Algo falló. Prueba otra vez."
            } finally {
                loading = false
            }
        }
    }

    // ------------------------------------------------------------ session

    fun signInWithPassword(email: String, password: String) = signIn("El correo o la contraseña no coinciden.") { api.signInWithPassword(email, password) }

    fun signInWithGoogle(idToken: String) = signIn("Esa cuenta no puede entrar.") { api.signInWithGoogle(idToken) }

    /** `refused`: what to say when the service answers that no. */
    private fun signIn(refused: String, how: suspend () -> Unit) {
        if (signingIn) return   // one sign-in at a time
        signingIn = true
        run(true) {
            try {
                try { how() } catch (e: Api.HttpError) {
                    if (e.status != 400) throw e
                    notice = refused
                    return@run
                }
                signedIn = true
                openQueue()
                load()
            } finally {
                signingIn = false
            }
        }
    }

    fun signOut() {
        // Whatever was still on its way belongs to this person: stop it, so a
        // late answer never lands on the next person's screen.
        viewModelScope.coroutineContext.cancelChildren()
        // The owner is the one noted at sign-in: when a session runs out its id is already gone from Api.
        if (queue.usable) copyPrefs.edit().remove("copy_" + queue.owner).commit()
        api.signOut()
        // After closing the session: an answer still on its way can no longer put them back.
        PlanAlarm.cancelAll(getApplication())   // no alarm for someone who is not here
        queue = CaptureQueue(slot, "")   // nobody signed in: no queue
        reloading = false; reloadAgain = false   // a reload cancelled before it began never clears this itself
        forget()
        signedIn = false
        loading = false
        signingIn = false
    }

    /** Nothing of one person may stay on screen for the next one. */
    private fun forget() {
        waiting = 0; rejected = emptyList(); pendingPlan = null; today = ""; tomorrow = ""; nextDays = emptyList(); todayView = null; openDay = null; wantedDay = null
        tomorrowConfirmed = false; inbox = emptyList(); deleted = null; later = emptyList(); areas = emptyList()
        streak = null; name = ""; savedAt = 0L; timezone = ""; fromCopy = false; loadedOn = ""; inviteCode = null; connectorKey = null; notice = null; undo = null; streakStale = false
    }

    // -------------------------------------------------------------- reads

    fun refresh() {
        clockLooks++
        if (reloading) { reloadAgain = true; return }
        reloading = true
        run {
            try {
                do { reloadAgain = false; load() } while (reloadAgain)
            } finally {
                reloading = false
            }
        }
    }

    private suspend fun load() = loadTurn.withLock {
        val owner = queue.owner
        while (true) {
            send()
            val before = writes
            // The moment is taken before asking. If the load crosses midnight, the
            // data comes out marked as of the day before and is loaded again: the safe side.
            val startedAt = java.time.Instant.now()
            val session = api.session
            val asked = android.os.SystemClock.elapsedRealtime()
            val alarms = api.call("alarms")
            // At once: if one of the readings below fails, the alarms are already up to date.
            // A service that does not know this reading yet says ok: false: the phone keeps what it had.
            if (alarms.optBoolean("ok")) TaskAlarm.sync(getApplication(), alarms.optJSONArray("items").tasks(), alarms.optString("timezone"), asked, session)
            val summary = api.call("summary")
            val copy = JSONObject().put("summary", summary)
                .put("day", api.call("day", JSONObject().put("day", summary.getString("today"))))
                .put("inbox", whole("inbox"))
                .put("later", whole("later"))
                .put("areas", api.call("areas"))
                .put("profile", api.call("profile"))
                .put("saved_at", System.currentTimeMillis())
                .put("loaded_on", dayAt(startedAt, summary.optString("timezone")))
            // The day on screen, or the one that could not open without connection.
            val open = wantedDay?.let { dayAnswers(it, summary.getString("today"), summary.getString("tomorrow")) }
            if (before != writes) continue   // something was written meanwhile: this is already old
            if (owner != queue.owner || session != api.session) return@withLock   // nobody else's data on this screen
            show(copy, live = true)
            open?.let { if (it.day == wantedDay) openDay = it }
            // Kept under the person it was loaded for, and never without one.
            if (owner.isNotEmpty() && owner == queue.owner) copyPrefs.edit().putString("copy_$owner", copy.toString()).apply()
            // The alarm keeps the last thing the service said, for when it cannot ask.
            PlanAlarm.remember(getApplication(), tomorrow, timezone, tomorrowConfirmed)
            if (streak?.optBoolean("has_partner") == true) inviteCode = null   // that code is used
            break
        }
    }

    /** Puts on screen what the service answered: just now, or the last time there was connection. */
    private fun show(copy: JSONObject, live: Boolean) {
        fromCopy = !live
        val summary = copy.getJSONObject("summary")
        today = summary.getString("today")
        tomorrow = summary.getString("tomorrow")
        timezone = summary.optString("timezone")
        nextDays = summary.getJSONArray("next_days").objects().map { it.getString("day") to it.getString("name") }
        tomorrowConfirmed = summary.getJSONObject("tomorrow_plan").getJSONObject("confirmation").getBoolean("confirmed")
        streak = summary.optJSONObject("streak")
        todayView = dayView(today, copy.getJSONObject("day"), null)
        inbox = copy.getJSONObject("inbox").optJSONArray("items").tasks()
        later = copy.getJSONObject("later").optJSONArray("items").tasks()
        areas = copy.getJSONObject("areas").optJSONArray("areas").objects().map {
            Area(it.getString("id"), it.getString("name"), it.getString("color"), it.getString("icon"), it.getBoolean("is_work"))
        }
        name = copy.getJSONObject("profile").getJSONObject("profile").getString("name")
        savedAt = copy.optLong("saved_at")
        loadedOn = copy.optString("loaded_on")
        if (live) streakStale = false
    }

    /**
     * Without connection, the copy on screen may be of another day. Then it
     * is never presented as today: this is the date it is of. Null: it is today's.
     */
    val oldCopyDay: String? get() {
        clockLooks   // read so the screens look again each time the app comes back
        // Always checked, with or without connection, copy or not: the app
        // may have stayed open since yesterday. What counts is whether the
        // day changed since these data were loaded. Both moments are read
        // from the same clock, so a phone with a wrong date is not locked out.
        if (today.isEmpty()) return null
        return if (dayNow(timezone) == loadedOn) null else today
    }

    /** Midnight passed with the app open: what is on screen is of yesterday now. */
    fun checkDay() { if (oldCopyDay != null && !loading) refresh() }

    private fun dayNow(zoneName: String) = dayAt(java.time.Instant.now(), zoneName)

    /** Minutes of the day now, by the service's zone: today's free hours start from here. */
    fun minutesNow(): Int {
        val zone = runCatching { java.time.ZoneId.of(timezone) }.getOrDefault(java.time.ZoneId.systemDefault())
        return java.time.ZonedDateTime.now(zone).let { it.hour * 60 + it.minute }
    }

    private fun dayAt(moment: java.time.Instant, zoneName: String): String {
        val zone = runCatching { java.time.ZoneId.of(zoneName) }.getOrDefault(java.time.ZoneId.systemDefault())
        return moment.atZone(zone).toLocalDate().toString()
    }

    private fun dayView(day: String, d: JSONObject, c: JSONObject?): DayView {
        val conf = d.getJSONObject("confirmation")
        return DayView(
            day = day, name = d.getString("name"), confirmed = conf.getBoolean("confirmed"), rest = conf.getBoolean("rest"),
            status = d.getString("status"), tasks = d.optJSONArray("tasks").tasks(),
            candidates = c?.optJSONArray("items").tasks(), candidatesTotal = c?.optInt("total") ?: 0,
        )
    }

    /** A list to the end: the service gives 50 at a time. */
    private suspend fun whole(op: String, args: JSONObject = JSONObject()): JSONObject =
        wholeList { cursor -> api.call(op, JSONObject(args.toString()).put("limit", 50).apply { if (cursor != null) put("cursor", cursor) }) }

    private suspend fun dayAnswers(day: String, today: String, tomorrow: String): DayView {
        val d = api.call("day", JSONObject().put("day", day))
        val c = if (day == today || day == tomorrow) whole("candidates", JSONObject().put("day", day)) else null
        return dayView(day, d, c)
    }

    private suspend fun loadDay(day: String, withCandidates: Boolean): DayView = dayAnswers(day, today, tomorrow)

    /**
     * With a copy of another day on screen, "mañana" on it is not tomorrow.
     * Reading and capturing go on; anything else waits for today's data.
     * True: the action must not go on.
     */
    private suspend fun waitForToday(): Boolean {
        if (oldCopyDay == null) return false
        load()   // without connection this throws, and the person is told
        notice = "Estabas viendo una copia de otro día. Ya está al día: repite lo que querías hacer."
        return true
    }

    fun open(day: String) {
        // Another day was on screen (the alarm opens tomorrow over "Planificar hoy"): it goes, never shown as the new one.
        if (openDay != null && openDay?.day != day) closeDay()
        wantedDay = day
        run(true) { loadTurn.withLock { loadDay(day, withCandidates = true).let { if (it.day == wantedDay) openDay = it } } }
    }
    fun closeDay() {
        // Leaving with a confirmation in doubt: say it. One still travelling says it itself when it fails (sendPlan).
        pendingPlan?.let { if (it.sent && !planSending) notice = "No sabemos si se confirmó el ${dayName(it.day)}. Ábrelo para revisarlo." }
        wantedDay = null; openDay = null; pendingPlan = null; planDone = {}
    }

    // ------------------------------------------------------------- writes

    /**
     * Sends one write. If the answer is lost, asks once more with the same
     * request id: the service answers what it did the first time, or does it now.
     */
    private suspend fun answered(op: String, args: JSONObject): JSONObject =
        try {
            api.call(op, args, write = true)   // puts the request id in `args`
        } catch (e: Offline) {
            if (!e.sent) throw e
            try { api.call(op, args, write = true) } catch (again: Offline) { throw Offline(again, sent = true) }
        }

    /** What to tell the person. "Abre Isiteki para que el teléfono se entere" is for Claude: here the alarm is already up to date. */
    private fun saying(r: JSONObject): String {
        // The service explains to Claude how to look for it. Here it went away while it was on screen.
        if (r.optString("code") == "NOT_FOUND") return "Eso ya no está: cambió en otro lado."
        if (r.optString("code") == "DATE_CHANGED") return "Ya es otro día. No se confirmó: revisa tu plan y confirma otra vez."
        return (if (r.optBoolean("ok")) warningsOf(r) else null) ?: r.optString("message")
    }

    /** What the service warns about, without what is only for Claude. Null: nothing. */
    private fun warningsOf(r: JSONObject): String? =
        r.optJSONArray("warnings")?.let { a -> (0 until a.length()).map { a.getString(it) } }.orEmpty()
            .filter { "Abre Isiteki" !in it.substringAfterLast("\"") }   // after the title, which may say anything
            .takeIf { it.isNotEmpty() }?.joinToString(" ")

    /** Sends one write. Says the service's own message, and reloads. Returns the answer. */
    private suspend fun write(op: String, args: JSONObject, say: Boolean = true): JSONObject {
        if (waitForToday()) return JSONObject().put("ok", false)
        val session = api.session
        val r = try {
            answered(op, args)
        } catch (e: Offline) {
            if (!e.sent) throw e   // it never left: nothing changed
            // It may be saved or not. Never say it was not: show what the service has as soon as it can be asked.
            writes++
            wentOffline()
            if (reloadAfterWrite()) {
                offline = false
                notice = "No llegó la respuesta. Ya ves lo último guardado: revisa si tu cambio quedó."
            } else notice = "No llegó la respuesta. Tu cambio puede haberse guardado: revísalo al volver la conexión."
            return JSONObject().put("ok", false)
        }
        writes++
        if (r.optBoolean("ok")) TaskAlarm.changed(getApplication(), r, timezone, session)
        if (say || !r.optBoolean("ok")) {
            notice = saying(r)
        }
        reloadAfterWrite()
        return r
    }

    /** The write already has its answer. If the reload after it fails, that is not the write failing. False: it could not reload. */
    private suspend fun reloadAfterWrite(): Boolean {
        try {
            load()
            return true
        } catch (e: Api.HttpError) {
            return false   // the write is done; only this reading failed. Never "Algo falló" for something that was saved.
        } catch (e: Offline) {
            wentOffline()
            // What is on screen and in the kept copy is from before this write: not to be shown again as if it were current
            // (Codex review 11). What is on screen now stays, with the offline notice.
            if (queue.usable) copyPrefs.edit().remove("copy_" + queue.owner).apply()
            return false
        }
    }

    private fun changes(vararg change: JSONObject) = JSONObject().put("changes", JSONArray(change.toList()))
    private fun change(action: String, id: String) = JSONObject().put("action", action).put("id", id)

    private fun captureArgs(item: JSONObject) =
        JSONObject().put("items", JSONArray().put(item)).put("request_id", java.util.UUID.randomUUID().toString())

    private fun NewTask.item() = JSONObject().put("title", title).apply {
        if (day != null) put("day", day)
        if (startTime != null) put("start_time", startTime)
        if (durationMin != null) put("duration_min", durationMin)
        if (priority != 4) put("priority", priority)
        if (areaId != null) put("area_id", areaId)
    }

    /**
     * Write it down first, send it after: a capture is never lost, even if
     * the app is closed meanwhile. False: the phone could not save it, and
     * the text must stay in the field.
     */
    fun capture(tasks: List<NewTask>): Boolean {
        val saved = queue.addAll(tasks.map { captureArgs(it.item()) })
        return queued(saved, tasks.map { it.day }.distinct().singleOrNull(), tasks.size, tasks.all { it.day == null })
    }

    /** Today by the real clock, in the person's zone: what "mañana" is measured from, even if the screen is of yesterday. */
    val clockToday: java.time.LocalDate get() = java.time.LocalDate.parse(dayNow(timezone))

    /** What the service had to say about what was just sent: two tasks that cross, an alarm that is too near. */
    private var captureSaid: String? = null

    private fun queued(saved: Boolean, day: String?, count: Int = 1, inbox: Boolean = day == null): Boolean {
        if (!saved) {
            notice = "No se pudo guardar en este teléfono. Tu texto sigue en el campo."
            return false
        }
        showQueue()
        val refused = rejected.size
        run {
            try {
                load()
                // Say where it went: from Hoy or Racha the Inbox is not on screen.
                val said = captureSaid
                captureSaid = null
                val what = if (count == 1) "Anotada" else "$count anotadas"
                if (rejected.size <= refused) notice = said ?: when {
                    inbox -> "$what en tu Inbox."
                    day == null -> "$what."
                    day == today -> "$what para hoy."
                    day == tomorrow -> "$what para mañana."
                    else -> "$what para el ${dayName(day)}."
                }
            } catch (e: Offline) {
                wentOffline()
                notice = when (waiting) {
                    0 -> "Anotada. Sin conexión para actualizar la pantalla."
                    1 -> "Guardada en este teléfono. Se enviará al volver la conexión."
                    else -> "$waiting anotaciones pendientes de enviar"
                }
            }
        }
        return true
    }

    /**
     * Sends what is waiting, oldest first, one sender at a time. Each one
     * leaves the queue only when the service answered about it. One the
     * service rejects is kept apart to be corrected, and the rest go on.
     */
    private suspend fun send() = sending.withLock {
        while (true) {
            val mine = queue
            if (!mine.usable || mine.owner != api.userId) break   // never send one person's captures as another
            val args = mine.waiting().firstOrNull() ?: break
            val id = args.getString("request_id")
            val r = try {
                api.call("capture", JSONObject(args.toString()), write = true)
            } catch (e: Api.HttpError) {
                if (!refusesCapture(e.status)) throw e
                // One the service cannot even read must not stop the rest: apart, to be corrected or discarded.
                JSONObject().put("ok", false).put("message", "El servicio no pudo guardarla. Corrígela o descártala.")
            }
            writes++
            val saved = if (r.optBoolean("ok")) mine.sent(id) else mine.reject(id, r.optString("message"))
            showQueue()
            if (r.optBoolean("ok")) warningsOf(r)?.let { captureSaid = it }
            if (!r.optBoolean("ok")) notice = "Una anotación no se guardó. Está en Inbox para corregirla."
            if (!saved) break   // the phone could not write: stop here, nothing was lost
        }
    }

    /** A rejected capture, written again. The new one enters and the old one leaves in one single write. */
    fun fixRejected(r: Rejected, title: String): Boolean =
        queued(queue.fix(r.id, captureArgs(JSONObject(r.item.toString()).put("title", title))), r.day)
    fun dropRejected(r: Rejected) { queue.drop(r.id); showQueue() }

    fun complete(task: Task, done: Boolean = true): Unit = run {
        val r = write("complete", JSONObject().put("id", task.id).put("done", done), say = !done)
        if (done && r.optBoolean("ok")) {
            notice = "\"${task.title}\" quedó hecha."
            undo = { complete(task, false) }
        }
    }

    /** Note a task on a day, or send it to the Inbox or to "Para después". `time`: null keeps it, "" removes it. */
    fun move(task: Task, place: String, day: String? = null, time: String? = null, durationMin: Int? = null, rings: Boolean? = null) = run {
        val c = change("mover", task.id).put("place", place)
        if (day != null) c.put("day", day)
        if (time != null) c.put("start_time", if (time.isEmpty()) JSONObject.NULL else time)
        if (time != null && time.isNotEmpty() && durationMin != null) c.put("duration_min", durationMin)
        // Hour and alarm in one request: both or none.
        // What the switch says is always sent: nothing depends on what the service does by itself.
        val alarm = if (!time.isNullOrEmpty() && rings != null) change("editar", task.id).put("rings", rings) else null
        val r = write("organize", if (alarm == null) changes(c) else changes(c, alarm))
        if (r.optBoolean("ok") && rings == true && !time.isNullOrEmpty()) sayRings(task.id, day ?: task.day, time)
    }

    /** Only what the phone really has set is promised. */
    private fun sayRings(id: String, day: String?, time: String) {
        if (day == null) return
        notice = if (day == today && minutes(time) <= minutesNow()) "Guardada. Esa hora ya pasó: hoy no sonará."
                 else if ((TaskAlarm.find(getApplication(), id)?.at ?: 0) > 0) "Sonará el ${dayName(day)} a las ${clock(time)}."
                 else "Guardada, pero su alarma no quedó puesta. Apágala y préndela otra vez."
    }

    /** The alarm of a task that already has its hour. */
    fun setRings(task: Task, on: Boolean) = run {
        val r = write("organize", changes(change("editar", task.id).put("rings", on)), say = false)
        if (r.optBoolean("ok")) { if (on) sayRings(task.id, task.day, task.startTime!!) else notice = "Ya no sonará. La hora sigue." }
    }

    fun areaOf(task: Task): Area? = areas.firstOrNull { it.id == task.areaId }

    /** From the Inbox to today: into the plan if there is room, noted if not. */
    fun toToday(task: Task) = run {
        val view = todayView
        val chosen = view?.tasks?.count { it.position != null } ?: 0
        if (view != null && view.confirmed && chosen < 3) {
            write("organize", changes(change("elegir", task.id).put("day", today)))
        } else {
            write("organize", changes(change("mover", task.id).put("place", "day").put("day", today)))
        }
    }

    fun choose(task: Task, day: String, position: Int? = null) = run {
        val c = change("elegir", task.id).put("day", day)
        if (position != null) c.put("position", position)
        write("organize", changes(c))
    }

    fun unchoose(task: Task) = run { write("organize", changes(change("sacar", task.id))) }

    fun replace(out: Task, incoming: Task): Unit = run {
        val r = write("organize", changes(change("reemplazar", out.id).put("new_id", incoming.id)), say = false)
        if (r.optBoolean("ok")) notice = "\"${incoming.title}\" está en tu plan."
        if (r.optBoolean("ok")) undo = {
            // Both go back in one request: the one that left returns to its place
            // in the plan, and the one that entered returns to where it came from.
            val back = change("mover", incoming.id).put("place", incoming.place)
            if (incoming.place == "day" && incoming.day != null) back.put("day", incoming.day)
            run { write("organize", changes(change("reemplazar", incoming.id).put("new_id", out.id), back)) }
        }
    }

    /**
     * The tasks of one day, as the service has them now: to choose an hour
     * that is free. Only a look: if it cannot be asked, null and nothing is
     * said (saving will say it, and the service is the one that refuses).
     */
    fun dayTasks(day: String, onResult: (List<Task>?) -> Unit) {
        viewModelScope.launch {
            val tasks = try {
                api.call("day", JSONObject().put("day", day)).optJSONArray("tasks").tasks()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            onResult(tasks)
        }
    }

    fun rename(task: Task, title: String) = run { write("organize", changes(change("editar", task.id).put("title", title))) }

    fun setArea(task: Task, areaId: String?) = run {
        write("organize", changes(change("editar", task.id).put("area_id", areaId ?: JSONObject.NULL)), say = false)
    }

    fun setPriority(task: Task, priority: Int) = run {
        write("organize", changes(change("editar", task.id).put("priority", priority)), say = false)
    }

    fun delete(task: Task): Unit = run {
        // The notice and its "Deshacer" come together, after the reload: never a "Deshacer" left for a later notice.
        val r = write("organize", changes(change("eliminar", task.id)), say = false)
        if (r.optBoolean("ok")) {
            notice = r.optString("message")
            undo = { recover(task) }
        }
    }

    fun recover(task: Task): Unit = run { write("organize", changes(change("recuperar", task.id))) }

    /** What was deleted and can still come back. Null: not asked yet, or it could not be asked (and that was said). */
    var deleted by mutableStateOf<List<Task>?>(null); private set
    fun loadDeleted() { deleted = null; run(true) { deleted = whole("deleted").optJSONArray("items").tasks() } }

    /** A confirmation that was sent, or could not be sent, and has no answer yet. */
    data class PendingPlan(val day: String, val args: JSONObject, val sent: Boolean) {
        val seenToday: String get() = args.getString("expected_today")
    }
    var pendingPlan by mutableStateOf<PendingPlan?>(null); private set

    /** True while the confirmation is travelling. */
    var planSending by mutableStateOf(false); private set
    // What the screen does when the service says yes. Kept here so it also
    // happens when the answer is found later, by itself, on reconnecting.
    private var planDone: () -> Unit = {}

    /**
     * Confirms a day. `seenToday` is the today the person had on screen
     * when they chose, not the one at the moment of pressing. `done` runs
     * only if the service said yes.
     */
    fun plan(day: String, ids: List<String>, seenToday: String, rest: Boolean = false, done: () -> Unit = {}) {
        if (pendingPlan != null) return
        if (oldCopyDay != null) { run(true) { waitForToday() }; return }
        // The date being planned, the today it was seen with and the request
        // id stay with the attempt: a retry is the same request, never a new one.
        val args = JSONObject().put("day", day).put("expected_today", seenToday)
            .put("task_ids", JSONArray(ids)).put("rest", rest)
            .put("request_id", java.util.UUID.randomUUID().toString())
        val p = PendingPlan(day, args, sent = false)
        pendingPlan = p        // from this very touch the choice is locked
        planDone = done
        run(true) { sendPlan(p) }
    }

    private suspend fun sendPlan(p: PendingPlan) {
        planSending = true
        val session = api.session
        val r = try {
            api.call("plan_day", JSONObject(p.args.toString()), write = true)
        } catch (e: Offline) {
            wentOffline()
            // Never say "confirmed" without the service's answer.
            if (pendingPlan === p) pendingPlan = p.copy(sent = p.sent || e.sent)
            // The person left that day meanwhile: a doubt kept there would block the next confirmation without a word.
            else notice = "No sabemos si se confirmó el ${dayName(p.day)}. Ábrelo para revisarlo."
            return
        } finally {
            planSending = false
        }
        // The service answered: the doubt is over, whatever happens to the reload after.
        writes++
        val here = pendingPlan === p   // still on that day, not already on another confirmation
        if (here) pendingPlan = null
        if (r.optBoolean("ok")) confirmedNow(p.day)
        if (r.optBoolean("ok")) TaskAlarm.changed(getApplication(), r, timezone, session)
        notice = saying(r)
        reloadAfterWrite()
        if (here && r.optBoolean("ok")) planDone()
    }

    /**
     * "Comprobar", and what happens by itself when the connection returns:
     * ask the service whether that day got confirmed. It only asks. If the
     * day is not confirmed, the person decides with "Reintentar".
     */
    fun checkPlan() = run(true) {
        val p = pendingPlan ?: return@run
        if (planSending) return@run
        val confirmed = try {
            api.call("day", JSONObject().put("day", p.day)).getJSONObject("confirmation").getBoolean("confirmed")
        } catch (e: Offline) {
            wentOffline()
            return@run
        }
        if (pendingPlan !== p) return@run
        pendingPlan = if (confirmed) null else p.copy(sent = false)   // now it is known whether it arrived
        if (confirmed) { writes++; confirmedNow(p.day) }
        reloadAfterWrite()
        if (confirmed) planDone()
    }

    /**
     * The service said this day is confirmed. The screen and the alarm know
     * it at once, also if the reload after fails: a good confirmation is
     * never shown as pending.
     */
    private fun confirmedNow(day: String) {
        if (day != tomorrow) return
        tomorrowConfirmed = true
        streakStale = true   // until the next load: the count and the days are from before
        PlanAlarm.remember(getApplication(), tomorrow, timezone, true)
        streak?.let { old ->
            val s = JSONObject(old.toString())
            s.optJSONObject("me")?.put("tomorrow_confirmed", true)
            streak = s
        }
    }

    /** The task ids of the confirmation in doubt, in the order they were sent. */
    val pendingIds: List<String> get() = pendingPlan?.args?.optJSONArray("task_ids")?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList()

    /** The day changed while the confirmation was in doubt. */
    val planDayChanged: Boolean get() = pendingPlan?.let { today.isNotEmpty() && it.seenToday != today } == true

    /**
     * "Reintentar": the same request again, with the same id. If midnight
     * passed and the day in doubt is now today ("Confirmar hoy"), it is a
     * new decision of the person, so it is a new request for today.
     */
    fun retryPlan() = run(true) {
        val p = pendingPlan ?: return@run
        if (planSending) return@run
        if (!planDayChanged) { sendPlan(p); return@run }
        if (p.day != today) {
            pendingPlan = null
            notice = "Ese día ya pasó. No se confirmó."
            reloadAfterWrite()
            return@run
        }
        val args = JSONObject(p.args.toString()).put("expected_today", today)
            .put("request_id", java.util.UUID.randomUUID().toString())
        val again = PendingPlan(p.day, args, sent = false)
        pendingPlan = again
        sendPlan(again)
    }

    /** Tomorrow got confirmed but the streak on screen is from before: Racha says so instead of contradicting itself. */
    var streakStale by mutableStateOf(false); private set

    // ------------------------------------------------------ partner, profile

    var inviteCode by mutableStateOf<String?>(null)
    var connectorKey by mutableStateOf<String?>(null)

    fun invite() = run(true) {
        val r = api.call("invite", write = true)
        if (r.optBoolean("ok")) inviteCode = r.getString("invite_code") else notice = r.optString("message")
    }

    fun acceptInvite(code: String) = run(true) {
        val r = api.call("accept_invite", JSONObject().put("code", code), write = true)
        writes++
        notice = r.optString("message")
        reloadAfterWrite()   // if only this fails, the partner is still accepted
    }

    fun leaveDuo() = run(true) { write("leave_duo", JSONObject()) }

    fun saveName(newName: String) = run { write("save_profile", JSONObject().put("name", newName), say = false) }

    fun createKey() = run(true) {
        try {
            connectorKey = api.newKey()
        } catch (e: Offline) {
            if (!e.sent) throw e
            // It may have been made: then the old one is already off, and the new one is seen only once.
            wentOffline()
            connectorKey = null
            notice = "No llegó tu clave nueva, y la anterior puede haber dejado de servir. Crea otra."
        }
    }
}
