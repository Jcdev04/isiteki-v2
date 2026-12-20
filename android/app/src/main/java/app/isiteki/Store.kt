package app.isiteki

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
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
    private val queuePrefs = app.getSharedPreferences("capture_queue", android.content.Context.MODE_PRIVATE)
    private fun readQueue() = JSONArray(queuePrefs.getString("items", "[]"))
    private fun saveQueue(q: JSONArray) { queuePrefs.edit().putString("items", q.toString()).apply(); waiting = q.length() }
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

    init { if (signedIn) refresh() }

    private fun run(showLoading: Boolean = false, block: suspend () -> Unit): Unit {
        viewModelScope.launch {
            if (showLoading) loading = true
            try {
                block()
                offline = false
            } catch (e: Offline) {
                offline = true
                notice = "Sin conexión. Eso necesita conexión."
            } catch (e: SignedOut) {
                forget()
                signedIn = false
            } catch (e: Exception) {
                android.util.Log.e("isiteki", "call failed", e)
                notice = "Algo falló. Prueba otra vez."
            } finally {
                loading = false
            }
        }
    }

    // ------------------------------------------------------------ session

    fun signInLocal(email: String) = run(true) {
        api.signInLocal(email, "isiteki-local")
        signedIn = true
        load()
    }

    fun signInWithGoogle(idToken: String) = run(true) {
        api.signInWithGoogle(idToken)
        signedIn = true
        load()
    }

    fun signOut() {
        api.signOut()
        forget()
        signedIn = false
    }

    /** Nothing of one person may stay on screen for the next one. */
    private fun forget() {
        saveQueue(JSONArray()); today = ""; tomorrow = ""; nextDays = emptyList(); todayView = null; openDay = null
        tomorrowConfirmed = false; inbox = emptyList(); later = emptyList(); areas = emptyList()
        streak = null; name = ""; inviteCode = null; connectorKey = null; notice = null; undo = null
    }

    // -------------------------------------------------------------- reads

    fun refresh() = run { load() }

    private suspend fun load() {
        flush()
        val summary = api.call("summary")
        today = summary.getString("today")
        tomorrow = summary.getString("tomorrow")
        nextDays = summary.getJSONArray("next_days").objects().map { it.getString("day") to it.getString("name") }
        tomorrowConfirmed = summary.getJSONObject("tomorrow_plan").getJSONObject("confirmation").getBoolean("confirmed")
        streak = summary.optJSONObject("streak")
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
    fun closeDay() { openDay = null }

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

    // Captures never get lost: without connection they wait in the phone, each with
    // its own request id, so sending one twice never makes two tasks.
    fun capture(title: String, day: String? = null) = run {
        val item = JSONObject().put("title", title)
        if (day != null) item.put("day", day)
        val args = JSONObject().put("items", JSONArray().put(item)).put("request_id", java.util.UUID.randomUUID().toString())
        try {
            write("capture", args, say = false)
        } catch (e: Offline) {
            saveQueue(readQueue().put(args))
            offline = true
            notice = if (waiting == 1) "Guardada en este teléfono. Se enviará al volver la conexión."
                     else "$waiting anotaciones pendientes de enviar"
        }
    }

    /** Sends what was waiting, oldest first. Stops at the first one that cannot go. */
    private suspend fun flush() {
        while (true) {
            val q = readQueue()
            if (q.length() == 0) return
            api.call("capture", q.getJSONObject(0), write = true)
            q.remove(0)
            saveQueue(q)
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

    /** Confirms a day. `done` runs only if the service said yes. */
    fun plan(day: String, ids: List<String>, rest: Boolean = false, done: () -> Unit = {}) = run(true) {
        val r = write("plan_day", JSONObject().put("day", day).put("expected_today", today)
            .put("task_ids", JSONArray(ids)).put("rest", rest))
        if (r.optBoolean("ok")) done()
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
