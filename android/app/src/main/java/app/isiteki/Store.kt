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

/** What one day looks like, as the service returns it. */
data class DayView(
    val day: String, val name: String, val confirmed: Boolean, val rest: Boolean,
    val status: String, val tasks: List<Task>, val candidates: List<Task>, val candidatesTotal: Int,
)

/** Everything the screens show. Loaded from the service; the app decides nothing. */
class Store(app: Application) : AndroidViewModel(app) {
    val api = Api(app)

    // Captures wait here until the service says "saved". One queue per
    // person, kept in the phone: it survives closing the app and signing out.
    private val queuePrefs = app.getSharedPreferences("capture_queue", android.content.Context.MODE_PRIVATE)
    private val queueLock = Any()
    private val sending = Mutex()
    private fun queueKey() = "items_" + api.userId
    private fun readQueue() = JSONArray(queuePrefs.getString(queueKey(), "[]"))
    private fun changeQueue(change: (JSONArray) -> JSONArray) = synchronized(queueLock) {
        val q = change(readQueue())
        queuePrefs.edit().putString(queueKey(), q.toString()).commit()
        waiting = q.length()
    }
    var waiting by mutableStateOf(readQueue().length()); private set

    var signedIn by mutableStateOf(api.signedIn); private set
    var offline by mutableStateOf(false); private set
    var loading by mutableStateOf(false); private set
    /** One short line for the person: what just happened, or why it did not. */
    var notice by mutableStateOf<String?>(null)
    /** "Deshacer" for the last thing done, if it can be undone. */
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

    init {
        if (signedIn) refresh()
        // When the connection comes back, send what was waiting and reload.
        val cm = app.getSystemService(android.net.ConnectivityManager::class.java)
        cm?.registerDefaultNetworkCallback(object : android.net.ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) { if (signedIn && (offline || waiting > 0)) refresh() }
        })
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
                forget()
                signedIn = false
            } catch (e: Exception) {
                android.util.Log.e("isiteki", "call failed: ${e.javaClass.simpleName}")
                notice = "Algo falló. Prueba otra vez."
            } finally {
                loading = false
            }
        }
    }

    // ------------------------------------------------------------ session

    fun signInWithPassword(email: String, password: String) = run(true) {
        api.signInWithPassword(email, password)
        signedIn = true
        waiting = readQueue().length()
        load()
    }

    fun signInWithGoogle(idToken: String) = run(true) {
        api.signInWithGoogle(idToken)
        signedIn = true
        waiting = readQueue().length()
        load()
    }

    fun signOut() {
        // Whatever was still on its way belongs to this person: stop it, so a
        // late answer never lands on the next person's screen.
        viewModelScope.coroutineContext.cancelChildren()
        PlanAlarm.cancelAll(getApplication())   // no alarm for someone who is not here
        api.signOut()
        forget()
        signedIn = false
        loading = false
    }

    /** Nothing of one person may stay on screen for the next one. */
    private fun forget() {
        waiting = 0; pendingPlan = null; today = ""; tomorrow = ""; nextDays = emptyList(); todayView = null; openDay = null
        tomorrowConfirmed = false; inbox = emptyList(); later = emptyList(); areas = emptyList()
        streak = null; name = ""; inviteCode = null; connectorKey = null; notice = null; undo = null
    }

    // -------------------------------------------------------------- reads

    fun refresh() = run { load() }

    private suspend fun load() {
        send()
        val summary = api.call("summary")
        today = summary.getString("today")
        tomorrow = summary.getString("tomorrow")
        nextDays = summary.getJSONArray("next_days").objects().map { it.getString("day") to it.getString("name") }
        tomorrowConfirmed = summary.getJSONObject("tomorrow_plan").getJSONObject("confirmation").getBoolean("confirmed")
        streak = summary.optJSONObject("streak")
        if (streak?.optBoolean("has_partner") == true) inviteCode = null   // that code is used
        todayView = loadDay(today, withCandidates = false)
        inbox = api.call("inbox", JSONObject().put("limit", 50)).optJSONArray("items").tasks()
        later = api.call("later", JSONObject().put("limit", 50)).optJSONArray("items").tasks()
        areas = api.call("areas").optJSONArray("areas").objects().map {
            Area(it.getString("id"), it.getString("name"), it.getString("color"), it.getString("icon"), it.getBoolean("is_work"))
        }
        name = api.call("profile").getJSONObject("profile").getString("name")
        openDay?.let { openDay = loadDay(it.day, withCandidates = true) }
    }

    private suspend fun loadDay(day: String, withCandidates: Boolean): DayView {
        val d = api.call("day", JSONObject().put("day", day))
        val c = if (withCandidates && (day == today || day == tomorrow))
            api.call("candidates", JSONObject().put("day", day).put("limit", 50)) else null
        val conf = d.getJSONObject("confirmation")
        return DayView(
            day = day, name = d.getString("name"), confirmed = conf.getBoolean("confirmed"), rest = conf.getBoolean("rest"),
            status = d.getString("status"), tasks = d.optJSONArray("tasks").tasks(),
            candidates = c?.optJSONArray("items").tasks(), candidatesTotal = c?.optInt("total") ?: 0,
        )
    }

    fun open(day: String) = run(true) { openDay = loadDay(day, withCandidates = true) }
    fun closeDay() { openDay = null; pendingPlan = null }

    // ------------------------------------------------------------- writes

    /** Sends one write. Says the service's own message, and reloads. Returns the answer. */
    private suspend fun write(op: String, args: JSONObject, say: Boolean = true): JSONObject {
        val r = api.call(op, args, write = true)
        if (say || !r.optBoolean("ok")) {
            val warnings = r.optJSONArray("warnings")
            notice = if (r.optBoolean("ok") && warnings != null && warnings.length() > 0) warnings.getString(0)
                     else r.optString("message")
        }
        load()
        return r
    }

    private fun changes(vararg change: JSONObject) = JSONObject().put("changes", JSONArray(change.toList()))
    private fun change(action: String, id: String) = JSONObject().put("action", action).put("id", id)

    /** Write it down first, send it after: a capture is never lost, even if the app is closed meanwhile. */
    fun capture(title: String, day: String? = null) = run {
        val item = JSONObject().put("title", title)
        if (day != null) item.put("day", day)
        val args = JSONObject().put("items", JSONArray().put(item)).put("request_id", java.util.UUID.randomUUID().toString())
        changeQueue { it.put(args) }
        try {
            load()
        } catch (e: Offline) {
            wentOffline()
            notice = when (waiting) {
                0 -> "Anotada. Sin conexión para actualizar la pantalla."
                1 -> "Guardada en este teléfono. Se enviará al volver la conexión."
                else -> "$waiting anotaciones pendientes de enviar"
            }
        }
    }

    /**
     * Sends what is waiting, oldest first, one sender at a time. Each one
     * leaves the queue only when the service answered about it, and only
     * that one (found by its request id), so a new capture is never stepped on.
     */
    private suspend fun send() = sending.withLock {
        while (true) {
            val q = readQueue()
            if (q.length() == 0) return@withLock
            val args = q.getJSONObject(0)
            val id = args.getString("request_id")
            val r = api.call("capture", JSONObject(args.toString()), write = true)
            if (!r.optBoolean("ok")) {
                // The service said no (it will say no again): tell the person, with the text.
                val title = args.getJSONArray("items").getJSONObject(0).optString("title")
                notice = "No se anotó \"$title\": ${r.optString("message")}"
            }
            changeQueue { old ->
                JSONArray((0 until old.length()).map { old.getJSONObject(it) }.filter { it.getString("request_id") != id })
            }
        }
    }

    fun complete(task: Task, done: Boolean = true): Unit = run {
        val r = write("complete", JSONObject().put("id", task.id).put("done", done), say = !done)
        if (done && r.optBoolean("ok")) {
            notice = "\"${task.title}\" quedó hecha."
            undo = { complete(task, false) }
        }
    }

    /** Note a task on a day, or send it to the Inbox or to "Para después". `time`: null keeps it, "" removes it. */
    fun move(task: Task, place: String, day: String? = null, time: String? = null, durationMin: Int? = null) = run {
        val c = change("mover", task.id).put("place", place)
        if (day != null) c.put("day", day)
        if (time != null) c.put("start_time", if (time.isEmpty()) JSONObject.NULL else time)
        if (time != null && time.isNotEmpty() && durationMin != null) c.put("duration_min", durationMin)
        write("organize", changes(c))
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

    fun replace(out: Task, incoming: Task) = run {
        write("organize", changes(change("reemplazar", out.id).put("new_id", incoming.id)))
    }

    fun rename(task: Task, title: String) = run { write("organize", changes(change("editar", task.id).put("title", title))) }

    fun setArea(task: Task, areaId: String?) = run {
        write("organize", changes(change("editar", task.id).put("area_id", areaId ?: JSONObject.NULL)), say = false)
    }

    fun delete(task: Task): Unit = run {
        val r = write("organize", changes(change("eliminar", task.id)))
        if (r.optBoolean("ok")) undo = { run { write("organize", changes(change("recuperar", task.id))) } }
    }

    /** A confirmation that was sent, or could not be sent, and has no answer yet. */
    data class PendingPlan(val day: String, val args: JSONObject, val sent: Boolean)
    var pendingPlan by mutableStateOf<PendingPlan?>(null); private set

    /** Confirms a day. `done` runs only if the service said yes. */
    fun plan(day: String, ids: List<String>, rest: Boolean = false, done: () -> Unit = {}) = run(true) {
        // The date being planned, the today it was seen with and the request
        // id stay with the attempt: a retry is the same request, never a new one.
        val args = JSONObject().put("day", day).put("expected_today", today)
            .put("task_ids", JSONArray(ids)).put("rest", rest)
            .put("request_id", java.util.UUID.randomUUID().toString())
        sendPlan(PendingPlan(day, args, sent = false), done)
    }

    private suspend fun sendPlan(p: PendingPlan, done: () -> Unit) {
        try {
            val r = write("plan_day", JSONObject(p.args.toString()))
            pendingPlan = null
            if (r.optBoolean("ok")) done()
        } catch (e: Offline) {
            // Never say "confirmed" without the service's answer.
            pendingPlan = p.copy(sent = p.sent || e.sent)
            wentOffline()
        }
    }

    /** "Comprobar": first ask the service whether that day got confirmed; only if not, send the same request again. */
    fun checkPlan(done: () -> Unit) = run(true) {
        val p = pendingPlan ?: return@run
        try {
            val d = api.call("day", JSONObject().put("day", p.day))
            if (d.getJSONObject("confirmation").getBoolean("confirmed")) {
                pendingPlan = null
                load()
                done()
            } else {
                sendPlan(p, done)
            }
        } catch (e: Offline) {
            wentOffline()
        }
    }

    // ------------------------------------------------------ partner, profile

    var inviteCode by mutableStateOf<String?>(null)
    var connectorKey by mutableStateOf<String?>(null)

    fun invite() = run(true) {
        val r = api.call("invite", write = true)
        if (r.optBoolean("ok")) inviteCode = r.getString("invite_code") else notice = r.optString("message")
    }

    fun acceptInvite(code: String) = run(true) {
        val r = api.call("accept_invite", JSONObject().put("code", code), write = true)
        notice = r.optString("message")
        load()
    }

    fun leaveDuo() = run(true) { write("leave_duo", JSONObject()) }

    fun saveName(newName: String) = run { write("save_profile", JSONObject().put("name", newName), say = false) }

    fun createKey() = run(true) { connectorKey = api.newKey() }
}
