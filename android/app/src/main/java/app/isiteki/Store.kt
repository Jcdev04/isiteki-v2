package app.isiteki

import android.app.Application
import androidx.compose.runtime.derivedStateOf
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

/** What waits to be sent, as a task: seen, and ringing, before the service knows it. */
private fun waitingTask(args: JSONObject): Task {
    val item = args.getJSONArray("items").getJSONObject(0)
    val day = item.str("day")
    return Task(TaskAlarmRules.WAITING + args.getString("request_id"), item.getString("title"), null, item.str("area_id"), if (day == null) "inbox" else "day", day, item.str("start_time"),
        if (item.has("duration_min")) item.getInt("duration_min") else null, null, false, rings = item.has("start_time") && item.optBoolean("rings", true), priority = item.optInt("priority", 4), waiting = true)
}

/** What only this phone knows yet, read without opening the app: the alarms count on it. */
class Pending(c: android.content.Context) {
    private val prefs = c.getSharedPreferences("capture_queue", android.content.Context.MODE_PRIVATE)
    private val owner = Api.get(c).userId
    val tasks: List<Task> = runCatching {
        CaptureQueue(object : Slot { override fun read(key: String) = prefs.getString(key, null); override fun write(key: String, value: String) = false }, owner).waiting().map(::waitingTask)
    }.getOrDefault(emptyList())
    private val ticks = runCatching { JSONArray(prefs.getString("done_$owner", "[]")).objects() }.getOrDefault(emptyList())
    /** Marked done here: the service may still name them. The last word about each one counts. */
    val done: Set<String> = ticks.associate { it.getString("id") to it.getBoolean("done") }.filterValues { it }.keys
    /** How each habit went, marked here and not sent yet. */
    val habits: List<JSONObject> = runCatching { JSONArray(prefs.getString("habits_$owner", "[]")).objects() }.getOrDefault(emptyList())
    val any = tasks.isNotEmpty() || ticks.isNotEmpty() || habits.isNotEmpty()
}

/** Everything the screens show. Loaded from the service; the app decides nothing. One for the whole app: writing from outside and the app itself see the same. */
class Store private constructor(app: Application) : AndroidViewModel(app) {
    companion object {
        private var one: Store? = null
        fun get(c: android.content.Context): Store = one ?: Store(c.applicationContext as Application).also { one = it }

        /** The session ran out behind the screens: they close too. On the main thread. */
        fun sessionOver() { one?.let { if (it.signedIn && !it.api.signedIn) it.closed() } }

        private fun copies(c: android.content.Context) = c.getSharedPreferences("last_copy", android.content.Context.MODE_PRIVATE)

        /** Noted before asking for `home`: whose it is, and of which moment. On the main thread, like `arrived`. */
        class Asked(c: android.content.Context) {
            val session = Api.get(c).session
            val owner = Api.get(c).userId
            // The moment is taken before asking. If the load crosses midnight, the
            // data comes out marked as of the day before and is loaded again: the safe side.
            val moment: java.time.Instant = java.time.Instant.now()
            val elapsed = android.os.SystemClock.elapsedRealtime()
            internal val writes = one?.writes ?: 0
        }

        /**
         * The phone woke up by itself and asked. The alarms are set, and the
         * copy is left ready: the first opening of the day is already of today.
         */
        fun arrived(c: android.content.Context, home: JSONObject, asked: Asked) {
            if (Api.get(c).session != asked.session) return
            TaskAlarm.sync(c, home.optJSONArray("alarms").tasks(), home.optString("timezone"), asked.elapsed, asked.session)
            if (home.has("focus")) Focusing.adopt(c, home.optJSONObject("focus")?.optJSONObject("current"), asked.elapsed)   // begun by Claude, or paused or ended on the other device
            val open = one
            // Something is being written or loaded: that is newer than this answer.
            if (open != null && (open.reloading || open.changing.isNotEmpty() || open.writes != asked.writes || open.queue.owner != asked.owner)) return
            keep(c, home, asked)
            open?.show(home, live = true)
        }

        /** A session that ended is already in the service: the time of its task is asked again. */
        fun focusSaved() { android.os.Handler(android.os.Looper.getMainLooper()).post { one?.takeIf { it.signedIn }?.refresh() } }

        /** Kept under the person it was loaded for, and never without one. */
        private fun keep(c: android.content.Context, home: JSONObject, asked: Asked) {
            val zone = home.optString("timezone")
            home.put("saved_at", System.currentTimeMillis()).put("loaded_on", dayAt(asked.moment, zone))
            if (asked.owner.isNotEmpty()) copies(c).edit().putString("home_" + asked.owner, home.toString()).apply()
            // The alarm keeps the last thing the service said, for when it cannot ask.
            PlanAlarm.remember(c, home.getString("tomorrow"), zone, home.getJSONObject("summary").getJSONObject("tomorrow_plan").getJSONObject("confirmation").getBoolean("confirmed"))
            home.optJSONObject("habits")?.let { HabitAlarm.sync(c, it, home.getString("today")) }
            Nudges.settle(c, Nudges.evening(home.getJSONObject("summary")))   // confirmed from Claude, or by the partner: also with the app closed
        }

        /** The last thing the service said, if it was today. For when it cannot be asked. */
        fun copyOfToday(c: android.content.Context): JSONObject? = runCatching { copies(c).getString("home_" + Api.get(c).userId, null)?.let(::JSONObject) }.getOrNull()
            ?.takeIf { it.optString("loaded_on") == dayAt(java.time.Instant.now(), it.optString("timezone")) }

        private fun dayAt(moment: java.time.Instant, zoneName: String): String {
            val zone = runCatching { java.time.ZoneId.of(zoneName) }.getOrDefault(java.time.ZoneId.systemDefault())
            return moment.atZone(zone).toLocalDate().toString()
        }
    }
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
    /** What is in the line, as tasks: written is seen at once, sent or not. */
    private var queued by mutableStateOf(waitingTasks())
    val waiting: Int get() = queued.size
    /** Captures the service did not accept. They stay until the person corrects or discards them. */
    var rejected by mutableStateOf(queue.rejected()); private set
    private fun showQueue() { queued = waitingTasks(); rejected = queue.rejected(); TaskAlarm.queued(getApplication()) }
    private fun waitingTasks() = queue.waiting().map(::waitingTask)
    private fun openQueue() { queue = CaptureQueue(slot, api.userId); showQueue(); completing = keptDone(); marking = keptMarks() }

    // What was marked done (or not) also waits here until the service knows it: a tick never bounces back for lack of signal.
    private fun keptDone(): List<JSONObject> = if (!queue.usable) emptyList() else runCatching { JSONArray(queuePrefs.getString("done_" + queue.owner, "[]")).objects() }.getOrDefault(emptyList())
    private var completing by mutableStateOf(keptDone())
    private fun keepDone(list: List<JSONObject>): Boolean = (queue.usable && slot.write("done_" + queue.owner, JSONArray(list).toString())).also { if (it) completing = list }
    /** Changes still only in this phone. */
    val unsent: Int get() = waiting + completing.size + marking.size

    // And how each habit went: one for each habit and day, the last one said.
    private fun keptMarks(): List<JSONObject> = if (!queue.usable) emptyList() else runCatching { JSONArray(queuePrefs.getString("habits_" + queue.owner, "[]")).objects() }.getOrDefault(emptyList())
    private var marking by mutableStateOf(keptMarks())
    private fun keepMarks(list: List<JSONObject>): Boolean = (queue.usable && slot.write("habits_" + queue.owner, JSONArray(list).toString())).also { if (it) marking = list }

    // One reload at a time. Asked again meanwhile: one more when it ends,
    // never several at once.
    private var reloading = false
    private var reloadAgain = false
    // Whoever loads, loads alone and asks the service after getting its
    // turn: an older answer can never land on top of a newer one.
    private val loadTurn = Mutex()
    // Writes leave one at a time, in the order they were made: "Deshacer" never arrives before what it undoes.
    private val writing = Mutex()
    // Grows with every answer to a write. A read that began before is of
    // the world as it was: it is thrown away and asked again.
    private var writes = 0
    // The day it was, in the service's zone, when what is on screen was loaded.
    private var loadedOn by mutableStateOf("")
    private var clockLooks by mutableStateOf(0)
    /** The minutes of the day, for the screens to look again as they pass. */
    var minute by mutableStateOf(0); private set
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
    var tomorrowConfirmed by mutableStateOf(false); private set
    var tomorrowRest by mutableStateOf(false); private set

    /** A change already on screen that the service has not answered about yet. */
    private class Change(val on: (List<Task>) -> List<Task>)
    private var changing by mutableStateOf(listOf<Change>())
    /** The tasks as the service last said they are. */
    private var saved by mutableStateOf(listOf<Task>())
    /** The one list of the app: what the service said, with what was just changed or written here on top. Every screen looks at it. */
    val tasks: List<Task> by derivedStateOf {
        completing.fold(changing.fold(saved) { list, c -> c.on(list) }) { list, d -> list.ticked(d) } + queued
    }
    /** Just ticked: its row is still leaving the screen. */
    var leaving by mutableStateOf(setOf<String>()); private set
    /** Just swept to the left: its row folds, and then it is deleted. */
    var swept by mutableStateOf(setOf<String>()); private set
    /** The same list for what is still to do, with the rows that are leaving in their place. */
    val shown: List<Task> by derivedStateOf { if (leaving.isEmpty()) tasks else tasks.map { if (it.id in leaving) it.copy(done = false) else it } }
    private var ticks by mutableStateOf(mapOf<String, Boolean>())
    private fun unsentTicks() = completing.filter { !it.has("done_on") }.fold(mapOf<String, Boolean>()) { m, d -> m.toggled(d.getString("id"), d.getBoolean("done")) }
    /** How many were finished today, whatever day they were noted for: what the service counted, and what was marked here since. */
    val doneToday: Int by derivedStateOf {
        val counted = weeks.values.firstNotNullOfOrNull { it.doneByDay[today] } ?: 0
        (counted + ticks.values.sumOf { if (it) 1 else -1 }).coerceAtLeast(0)
    }
    /** Seconds in focus today, as the service last counted them. */
    var focusToday by mutableStateOf(0); private set
    /** Seconds in focus on each task, in the sessions already ended. */
    private var focusByTask by mutableStateOf(mapOf<String, Int>())
    /** Minutes worked on a task, all its sessions together. The one running now is not here. */
    fun workedOn(id: String?): Int = ((focusByTask[id] ?: 0) + (Focusing.unsentByTask[id] ?: 0)) / 60
    /** How many tasks the plan of tomorrow needs. The service says it; one from before this does not, and there it is 2. */
    var planMin by mutableStateOf(2); private set
    /** How many were chosen for today. 0: none, or a service that does not say it yet. */
    var pickedToday by mutableStateOf(0); private set
    /** In the person's own words: what happens if nothing changes. */
    var antivision by mutableStateOf(""); private set

    /** What was done in each week already asked for. This one comes with every load. */
    var weeks by mutableStateOf(mapOf<String, Week>()); private set
    var areas by mutableStateOf(listOf<Area>()); private set
    var streak by mutableStateOf<JSONObject?>(null); private set
    var name by mutableStateOf(""); private set

    /** The habits as the service last said. Null: nothing was ever loaded, or the service does not know them yet. */
    var habits by mutableStateOf<Habits?>(null); private set
    /** The ones of today by the clock, with what was marked here. Also if the day began without connection. */
    val habitsToday: List<Habit> by derivedStateOf {
        minute   // the day may change with the app open
        habits?.let { h -> ofDay(h.askedOn(clockToday.toString()), clockToday.toString()) }.orEmpty()
    }
    private fun ofDay(list: List<Habit>, day: String) = list.with(marking, day).map { if (it.plan && day == today && oldCopyDay == null) it.copy(did = if (tomorrowConfirmed) Did.Full else null) else it }
    /** The days already asked for, each one counted. Today is always counted here. */
    private var daysAsked by mutableStateOf(mapOf<String, HabitDay>())
    val habitDays: List<HabitDay> by derivedStateOf {
        // With what waits to be sent, also if it is of another day.
        val here = (marking.map { it.getString("day") } + listOfNotNull(habits?.day) + clockToday.toString()).distinct().mapNotNull { d -> habitsOf(d)?.counted(d) }
        (daysAsked + habits?.days.orEmpty().associateBy { it.day } + here.associateBy { it.day }).values.toList()
    }
    private var daysSeen by mutableStateOf(mapOf<String, List<Habit>>())
    /** What was asked on one day and how it went. Null: it is being asked, or it could not be. */
    fun habitsOf(day: String): List<Habit>? = if (day == clockToday.toString()) habitsToday else (daysSeen[day] ?: habits?.takeIf { it.day == day }?.today /* the copy of before midnight */)?.let { ofDay(it, day) }
    /** `to`: the thirty days that end there come too. */
    fun lookHabits(day: String, to: String? = null) = look {
        var before: Int
        var r: JSONObject
        do {   // written meanwhile: the answer is of before
            before = writes
            r = try { api.call("habits", JSONObject().put("day", day).apply { if (to != null) put("to", to) }) } catch (e: Offline) { wentOffline(); throw e }
        } while (before != writes)
        if (r.optBoolean("ok")) { daysSeen = daysSeen + (day to r.optJSONArray("of_day").habits()); daysAsked = daysAsked + r.optJSONArray("days").habitDays().associateBy { it.day } }
    }
    init {
        if (copyPrefs.all.keys.any { it.startsWith("copy_") }) copyPrefs.edit().clear().apply()   // the copy of an older version: it had another shape
        if (signedIn) {
            runCatching { copyPrefs.getString("home_" + queue.owner, null)?.let { show(JSONObject(it), live = false) } }
            // With a copy the screens ask when they are seen, and what waits leaves as soon as there is network: once, not twice.
            if (today.isEmpty()) refresh()
        }
        // When the connection comes back, send what was waiting and reload.
        val cm = app.getSystemService(android.net.ConnectivityManager::class.java)
        cm?.registerDefaultNetworkCallback(object : android.net.ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) {
                if (!signedIn) return
                // A confirmation in doubt is settled first, by asking. It is never sent again by itself.
                if (pendingPlan != null) checkPlan() else if (offline || unsent > 0) refresh()
            }
        }, android.os.Handler(android.os.Looper.getMainLooper()))   // on the screens' own thread, like every other reload
    }

    private var offlineSeen = 0
    private fun wentOffline() { offline = true; offlineSeen++ }

    /** `quiet`: nobody asked for it, so if it fails the banner is enough. */
    private fun run(showLoading: Boolean = false, quiet: Boolean = false, block: suspend () -> Unit): Unit {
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
                if (!quiet) notice = "Sin conexión. Eso necesita conexión."
            } catch (e: SignedOut) {
                closed()
            } catch (e: Exception) {
                android.util.Log.e("isiteki", "call failed: ${e.javaClass.simpleName}")
                if (!quiet) notice = "Algo falló. Prueba otra vez."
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

    /** The session ran out: the very same closing as leaving by hand, and it is said. */
    private fun closed() {
        signOut()
        notice = "Tu sesión se cerró. Entra otra vez: lo que anotaste sigue guardado."
    }

    fun signOut() {
        // Whatever was still on its way belongs to this person: stop it, so a
        // late answer never lands on the next person's screen.
        viewModelScope.coroutineContext.cancelChildren()
        // The owner is the one noted at sign-in: when a session runs out its id is already gone from Api.
        if (queue.usable) copyPrefs.edit().remove("home_" + queue.owner).commit()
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
        queued = emptyList(); rejected = emptyList(); pendingPlan = null; today = ""; tomorrow = ""; saved = emptyList(); changing = emptyList(); weeks = emptyMap(); doneThere = null; past = null
        completing = emptyList(); ticks = emptyMap(); leaving = emptySet(); swept = emptySet(); focusToday = 0; focusByTask = emptyMap(); antivision = ""
        tomorrowConfirmed = false; tomorrowRest = false; deleted = null; areas = emptyList(); habits = null; marking = emptyList(); daysAsked = emptyMap(); daysSeen = emptyMap()
        streak = null; name = ""; savedAt = 0L; timezone = ""; fromCopy = false; loadedOn = ""; inviteCode = null; connectorKey = null; notice = null; captureSaid = null; undo = null; streakStale = false
    }

    // -------------------------------------------------------------- reads

    /** `afterWrite`: the change is already on screen, so if this fails nothing else is said. */
    fun refresh(afterWrite: Boolean = false) {
        clockLooks++; minute = minutesNow()
        if (reloading) { reloadAgain = true; return }
        reloading = true
        run(quiet = true) {
            try {
                do { reloadAgain = false; if (afterWrite) reloadAfterWrite() else load() } while (reloadAgain)
            } finally {
                reloading = false
            }
        }
    }

    /** With the app closed: sends what waits, and then asks. Throws if it could not. On the main thread. */
    suspend fun catchUp() = load()

    private suspend fun load() = loadTurn.withLock {
        val owner = queue.owner
        while (true) {
            send()
            val before = writes
            val asked = Asked(getApplication())
            val home = api.call("home")   // everything the app shows, in one trip
            if (!home.optBoolean("ok")) throw java.io.IOException("the service does not know this reading yet")
            if (before != writes) continue   // something was written meanwhile: this is already old
            if (owner != queue.owner || asked.session != api.session) return@withLock   // nobody else's data on this screen
            TaskAlarm.sync(getApplication(), home.optJSONArray("alarms").tasks(), home.optString("timezone"), asked.elapsed, asked.session)
            Focusing.adopt(getApplication(), home.optJSONObject("focus")?.optJSONObject("current"), asked.elapsed)
            keep(getApplication(), home, asked)
            show(home, live = true)
            if (streak?.optBoolean("has_partner") == true) inviteCode = null   // that code is used
            break
        }
    }

    /** Puts on screen what the service answered: just now, or the last time there was connection. */
    private fun show(home: JSONObject, live: Boolean) {
        fromCopy = !live
        val summary = home.getJSONObject("summary")
        val list = home.getJSONArray("tasks").tasks()
        val week = home.getJSONObject("week").toWeek()
        today = home.getString("today")
        tomorrow = home.getString("tomorrow")
        timezone = home.optString("timezone"); minute = minutesNow()
        val confirmation = summary.getJSONObject("tomorrow_plan").getJSONObject("confirmation")
        tomorrowConfirmed = confirmation.getBoolean("confirmed")
        tomorrowRest = confirmation.optBoolean("rest")
        streak = summary.optJSONObject("streak")
        saved = list
        weeks = weeks + (week.start to week)
        ticks = unsentTicks()   // the rest is already in that count
        areas = home.areas()
        habits = home.optJSONObject("habits")?.toHabits(today)
        name = home.getJSONObject("profile").getString("name")
        antivision = home.getJSONObject("profile").optString("antivision")
        focusToday = home.optJSONObject("focus")?.optInt("today_sec") ?: 0
        focusByTask = home.optJSONObject("focus")?.optJSONObject("by_task")?.let { o -> o.keys().asSequence().associateWith { o.getInt(it) } } ?: emptyMap()
        planMin = summary.optInt("plan_min", 2)
        pickedToday = summary.optJSONObject("today_plan")?.optInt("picked") ?: 0
        Focusing.countUnsent(getApplication())   // the rest is already in those times
        savedAt = home.optLong("saved_at")
        loadedOn = home.optString("loaded_on")
        if (live) streakStale = false
        // A confirmation in doubt of a day that already began: there is nothing left to confirm.
        pendingPlan?.let { if (it.day <= today && !planSending) { pendingPlan = null; notice = "Ya es otro día. Ese plan no se confirmó a tiempo." } }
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

    /**
     * Midnight passed with the app open: what is on screen is of yesterday now. And `seen`, in front of the person: what could
     * not be sent is tried again, since a Wi-Fi without internet never says that it came back.
     */
    fun checkDay(seen: Boolean) {
        minute = minutesNow()
        if (!loading && (oldCopyDay != null || seen && pendingPlan == null && (offline || unsent > 0))) refresh()
    }

    private fun dayNow(zoneName: String) = dayAt(java.time.Instant.now(), zoneName)

    /** The hour of this one is over. A copy of another day says nothing of now, and what is being done is not late. */
    fun isLate(t: Task): Boolean = oldCopyDay == null && Focusing.now?.taskId != t.id && t.hourOver(today, minute)

    /** Minutes of the day now, by the service's zone: today's free hours start from here. */
    fun minutesNow(): Int {
        val zone = runCatching { java.time.ZoneId.of(timezone) }.getOrDefault(java.time.ZoneId.systemDefault())
        return java.time.ZonedDateTime.now(zone).let { it.hour * 60 + it.minute }
    }

    private var doneThere by mutableStateOf<Pair<String, List<Task>>?>(null)
    /** What was done of a day. Today's is always here; another day's comes after asking (`lookBack`). */
    fun doneOf(day: String): List<Task> = if (day == today) tasks.doneOf(day) else doneThere?.takeIf { it.first == day }?.second.orEmpty()

    private var past by mutableStateOf<List<Task>?>(null)
    /** What was finished in the last days, the last one first, with what was just corrected here. Null: not asked yet, or it could not be asked. */
    val history: List<Task>? by derivedStateOf { past?.let { p -> completing.fold(changing.fold(p) { list, c -> c.on(list) }) { list, d -> list.ticked(d) }.finished() } }
    fun loadHistory() = look {
        val day = today
        val before = writes
        val r = try { api.call("day", JSONObject().put("day", day).put("finished", true).put("days", HISTORY_DAYS)) } catch (e: Offline) { wentOffline(); throw e }
        // Something changed meanwhile: this is of before, and the reload that follows it asks again.
        if (before == writes && r.optBoolean("ok")) past = r.optJSONArray("finished").tasks().map { if (it.doneOn == null) it.copy(doneOn = day) else it }
    }

    /** What the service says some tasks are now: in the list, and in the history the ones that are no longer done. */
    private fun heard(r: JSONObject) {
        val changed = r.optJSONArray("changed").tasks()
        saved = saved.with(changed, today)
        past = past?.without(changed)
    }

    /** Asks for what the list does not keep: the done ones of another day. Only a look: if it cannot be asked, nothing is said. */
    fun lookBack(day: String) = look { doneThere = day to api.call("day", JSONObject().put("day", day)).optJSONArray("tasks").tasks().filter { it.done } }
    fun loadWeek(day: String) = look { api.call("week", JSONObject().put("day", day)).takeIf { it.optBoolean("ok") }?.toWeek()?.let { weeks = weeks + (it.start to it) } }

    private fun look(ask: suspend () -> Unit) {
        viewModelScope.launch {
            try { ask() } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Exception) { android.util.Log.w("isiteki", "no look: ${e.javaClass.simpleName}") }
        }
    }

    /** A list to the end: the service gives 50 at a time. */
    private suspend fun whole(op: String, args: JSONObject = JSONObject()): JSONObject =
        wholeList { cursor -> api.call(op, JSONObject(args.toString()).put("limit", 50).apply { if (cursor != null) put("cursor", cursor) }) }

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
            .filter { w -> w.substringAfterLast("\"").let { "Abre Isiteki" !in it && "volvió como anotada" !in it } }   // after the title, which may say anything
            .takeIf { it.isNotEmpty() }?.joinToString(" ")

    /**
     * Changes the screen at once and sends it after. The service's own version
     * takes the place of the guess when it answers; if it says no, or it never
     * left the phone, the screen goes back and the reason is said. `then` runs
     * when it was saved and there was nothing to warn about.
     */
    private fun act(op: String, args: JSONObject, on: (List<Task>) -> List<Task>, fixedDay: Boolean = true, then: () -> Unit = {}) {
        // The first touch of the morning, over yesterday's copy. What names no "hoy" nor "mañana" goes on by itself once today is here.
        if (oldCopyDay != null) { run(true) { if (fixedDay) { load(); if (oldCopyDay == null) act(op, args, on, true, then) } else waitForToday() }; return }
        val change = Change(on)
        changing = changing + change
        run {
            try {
                val r = writing.withLock { write(op, args, change) } ?: return@run
                if (!r.optBoolean("ok")) notice = saying(r) else warningsOf(r)?.let { notice = it } ?: then()
                refresh(afterWrite = true)   // behind: the week and the streak
            } finally {
                changing = changing - change
            }
        }
    }

    /** Sends one write and puts its answer on screen. Null: no answer came, and that was already said. */
    private suspend fun write(op: String, args: JSONObject, change: Change? = null): JSONObject? {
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
            return null
        }
        writes++
        if (r.optBoolean("ok")) {
            heard(r)
            TaskAlarm.changed(getApplication(), r, timezone, session)
        }
        if (change != null) changing = changing - change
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
            if (queue.usable) copyPrefs.edit().remove("home_" + queue.owner).apply()
            return false
        }
    }

    private fun changes(list: List<JSONObject>) = JSONObject().put("changes", JSONArray(list))
    private fun change(action: String, task: Task) = JSONObject().put("action", action).put("id", task.id)

    private fun captureArgs(item: JSONObject) =
        JSONObject().put("items", JSONArray().put(item)).put("request_id", java.util.UUID.randomUUID().toString())

    private fun NewTask.item(rings: Boolean = true) = JSONObject().put("title", title).apply {
        if (startTime != null && !rings) put("rings", false)   // with an hour it rings, unless it is said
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
    fun capture(tasks: List<NewTask>, seen: Boolean = false): Boolean {
        val before = this.tasks.mapTo(HashSet()) { it.id }
        val saved = queue.addAll(tasks.map { captureArgs(it.item()) })
        if (saved) light(tasks.map { it.title }, before)
        return queued(saved, tasks.map { it.day }.distinct().singleOrNull(), tasks.size, tasks.all { it.day == null }, seen)
    }

    /** The titles just written, for a moment: their rows come into sight and are lit. By title, since the id changes when the service answers; what was there `before` with the same title is not new. */
    private var fresh by mutableStateOf(listOf<String>())
    private var before = setOf<String>()
    fun isFresh(task: Task) = task.title in fresh && task.id !in before
    /** Of several written at once, the last one of its own day: the list shown may not have the others. */
    fun isNewest(task: Task) = isFresh(task) && task.title == fresh.last { title -> tasks.any { it.title == title && it.day == task.day } }
    private var lighting: kotlinx.coroutines.Job? = null
    private fun light(titles: List<String>, before: Set<String>) {
        this.before = before; fresh = titles
        lighting?.cancel()
        lighting = viewModelScope.launch { kotlinx.coroutines.delay(2_500); fresh = emptyList() }
    }

    /** Today by the real clock, in the person's zone: what "mañana" is measured from, even if the screen is of yesterday. */
    val clockToday: java.time.LocalDate get() = java.time.LocalDate.parse(dayNow(timezone))

    /** What the service had to say about what was just sent: two tasks that cross, an alarm that is too near. */
    private var captureSaid: String? = null

    private fun queued(saved: Boolean, day: String?, count: Int = 1, inbox: Boolean = day == null, seen: Boolean = false): Boolean {
        if (!saved) {
            notice = "No se pudo guardar en este teléfono. Tu texto sigue en el campo."
            return false
        }
        showQueue()   // from here it is on screen
        val what = if (count == 1) "Anotada" else "$count anotadas"
        // Say where it went: from Hoy the Inbox is not on screen.
        // And if it is in the list being looked at, its row says it: a notice would cover it.
        notice = when {
            seen -> null
            inbox -> "$what en tu Inbox."
            day == null -> "$what."
            day == clockToday.toString() -> "$what para hoy."
            day == clockToday.plusDays(1).toString() -> "$what para mañana."
            else -> "$what para el ${dayName(day)}."
        }
        run {
            try {
                load()
                captureSaid?.let { notice = it }
                captureSaid = null
            } catch (e: Offline) {
                wentOffline()
                notice = if (seen && waiting > 0) null else when (waiting) {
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
    private suspend fun send() = sending.withLock { sendCaptures(); sendDone(); sendMarks() }

    private suspend fun sendDone() {
        while (queue.usable && queue.owner == api.userId) {
            val d = completing.firstOrNull() ?: break
            val session = api.session
            val r = try {
                api.call("complete", JSONObject(d.toString()).apply { remove("done_on") }, write = true)   // the same request id each time: never done twice
            } catch (e: Api.HttpError) {
                if (!refusesCapture(e.status)) throw e
                JSONObject().put("ok", false).put("message", "El servicio no pudo guardarlo.")
            }
            writes++
            if (r.optBoolean("ok")) { heard(r); TaskAlarm.changed(getApplication(), r, timezone, session) }
            else notice = saying(r)
            if (!keepDone(completing.filter { it.getString("request_id") != d.getString("request_id") })) break
        }
    }

    /** What a write of the habits answered: on screen, and in their notices. */
    private fun heardHabits(r: JSONObject) {
        habits = r.getJSONObject("habits").toHabits(r.getString("today"))
        HabitAlarm.sync(getApplication(), r.getJSONObject("habits"), r.getString("today"))
    }

    private suspend fun sendMarks() {
        val early = mutableSetOf<String>()
        while (queue.usable && queue.owner == api.userId) {
            val m = marking.firstOrNull { it.getString("request_id") !in early } ?: break
            val day = m.getString("day")
            val r = try { api.call("mark_habit", JSONObject(m.toString()), write = true) } catch (e: Api.HttpError) {
                if (!refusesCapture(e.status)) throw e
                JSONObject().put("ok", false).put("message", "El servicio no pudo guardar ese hábito.")
            }
            // The clock of this phone goes ahead, and for the service it is not that day yet: it waits.
            if (!r.optBoolean("ok") && r.optString("today").let { it.isNotEmpty() && day > it }) { early += m.getString("request_id"); continue }
            writes++
            if (r.optBoolean("ok")) { heardHabits(r); daysSeen[day]?.let { daysSeen = daysSeen + (day to it.with(listOf(m), day)) } }
            else notice = (habits?.all?.firstOrNull { it.habit.id == m.getString("id") }?.let { "${it.habit.name}, ${dayWord(day)}: " } ?: "") + saying(r)
            // Found by its request: what was said again meanwhile stays, and goes next.
            if (!keepMarks(marking.filter { it.getString("request_id") != m.getString("request_id") })) break
        }
    }

    private suspend fun sendCaptures() {
        while (true) {
            val mine = queue
            if (!mine.usable || mine.owner != api.userId) break   // never send one person's captures as another
            val args = mine.waiting().firstOrNull() ?: break
            val id = args.getString("request_id")
            val session = api.session
            val r = try {
                api.call("capture", JSONObject(args.toString()), write = true)
            } catch (e: Api.HttpError) {
                if (!refusesCapture(e.status)) throw e
                // One the service cannot even read must not stop the rest: apart, to be corrected or discarded.
                JSONObject().put("ok", false).put("message", "El servicio no pudo guardarla. Corrígela o descártala.")
            }
            if (r.optString("code") == "NOT_FOUND" && mine.withoutArea(id)) continue   // in a capture, only the area can be missing
            writes++
            // First its place in the list, then out of the line: it is never missing from the screen.
            if (r.optBoolean("ok")) {
                saved = saved.with(r.optJSONArray("changed").tasks(), today)
                TaskAlarm.sent(getApplication(), TaskAlarmRules.WAITING + id, r, timezone, session)
            }
            val kept = if (r.optBoolean("ok")) mine.sent(id) else mine.reject(id, r.optString("message"))
            showQueue()
            if (r.optBoolean("ok")) warningsOf(r)?.let { captureSaid = it }
            if (!r.optBoolean("ok")) notice = "Una anotación no se guardó. Está en Inbox para corregirla."
            if (!kept) break   // the phone could not write: stop here, nothing was lost
        }
    }

    /** A rejected capture, written again. The new one enters and the old one leaves in one single write. */
    fun fixRejected(r: Rejected, new: NewTask, rings: Boolean): Boolean = queued(queue.fix(r.id, captureArgs(new.item(rings))), new.day)
    fun dropRejected(r: Rejected) { queue.drop(r.id); showQueue() }

    /** Said and undoable from the first moment: "Deshacer" waits its turn behind the change itself. */
    private fun said(text: String, back: () -> Unit) { if (oldCopyDay == null) { notice = text; undo = back } }

    fun complete(task: Task, done: Boolean = true) = complete(task.id, task.title, done)

    /** From the history: it was not done after all. Without "Deshacer": marking it again would make it of today. */
    fun reopen(task: Task) {
        if (!complete(task.id, task.title, false, task.doneOn)) return
        saved = saved.put(task)   // the list did not have it: seen at once as pending, by the mark that waits to be sent
        notice = "Volvió a pendientes, " + when { task.day == null -> "en tu Inbox"; task.day < today -> "en Hoy, con las de días anteriores"; else -> "para ${dayWord(task.day)}" } + "."
    }

    /** Kept in the phone first and sent behind, like what is written. False: the phone could not keep it. */
    fun complete(id: String, title: String, done: Boolean = true, doneOn: String? = null): Boolean {
        val before = doneOn != null && doneOn != today   // finished another day: the count of today does not change
        if (!keepDone(completing + JSONObject().put("id", id).put("done", done).put("request_id", java.util.UUID.randomUUID().toString()).apply { if (before) put("done_on", doneOn) })) {
            notice = "No se pudo guardar en este teléfono. Prueba otra vez."
            return false
        }
        if (!before) ticks = ticks.toggled(id, done)
        if (done) {
            TaskAlarm.forget(getApplication(), id, api.session)
            leaving = leaving + id
            viewModelScope.launch { kotlinx.coroutines.delay(600); leaving = leaving - id }
            notice = "Hecha: $title"
            undo = { complete(id, title, false) }
        } else leaving = leaving - id
        refresh()
        return true
    }

    /** How a habit went: kept in the phone first, and sent behind. Null takes the mark away. False: the phone could not keep it. */
    fun mark(id: String, day: String, did: Did?): Boolean {
        if (!keepMarks(marking.marked(markOf(id, day, did, java.util.UUID.randomUUID().toString())))) {
            notice = "No se pudo guardar en este teléfono. Prueba otra vez."
            return false
        }
        HabitAlarm.marked(getApplication(), id)
        refresh()
        return true
    }

    /** `then` gets why it could not be, or null: the sheet says it itself. */
    fun saveHabit(args: JSONObject, then: (String?) -> Unit) = run(quiet = true) {
        var why: String? = "Algo falló. Prueba otra vez."
        val r = try {
            send()   // what was marked here goes first: from which day the change counts depends on it
            writing.withLock { write("save_habit", args) }.also { r ->
                why = if (r == null) notice else if (r.optBoolean("ok")) null else if (r.optString("message").startsWith("No existe la operación")) "Todavía no se puede: falta actualizar el servicio." else r.optString("message")
                if (r != null && why == null) { heardHabits(r); notice = r.optString("message") }
            }
        } catch (e: Offline) { why = "Sin conexión. Eso necesita conexión."; throw e } finally { then(why) }
        if (r != null) reloadAfterWrite()
    }

    /** Written here and not sent yet: it has no place in the service to change. */
    fun sayUnsent() { notice = if (offline) "Todavía no se envía. Podrás cambiarla al volver la conexión." else "Se está guardando. Prueba en un segundo." }

    // How Hoy is seen is of the device, not of the person: it says nothing of anyone.
    private val viewPrefs = app.getSharedPreferences("view", android.content.Context.MODE_PRIVATE)
    var view by mutableStateOf(DayView.entries.firstOrNull { it.name == viewPrefs.getString("today", null) } ?: DayView.Priority); private set
    fun look(v: DayView) { view = v; viewPrefs.edit().putString("today", v.name).apply() }

    /** Everything the sheet changed, in one request: all of it or nothing. */
    fun edit(task: Task, new: NewTask, rings: Boolean) {
        val list = task.editChanges(new, rings)
        if (list.isEmpty()) return
        val to = task.edited(new, rings)
        act("organize", changes(list), { it.put(to) }) {
            if (to.rings && (to.startTime != task.startTime || to.day != task.day || !task.rings)) sayRings(to)
            else if (to.day != task.day) notice = if (to.day == null) "Quedó en tu Inbox." else "Quedó para ${dayWord(to.day)}."
        }
    }

    /** To another day, with its hour if it has one. Null: without a date. */
    fun toDay(list: List<Task>, day: String?) {
        if (list.isEmpty()) return
        fun move(to: (Task) -> String?) = list.chunked(25).forEach { some ->   // 50 changes fit in one request, and one may take two
            act("organize", changes(some.flatMap { t -> listOfNotNull(change("mover", t).put("place", if (to(t) == null) "inbox" else "day").apply { to(t)?.let { put("day", it) } },
                // Back to its day, it is again one of the chosen: moving alone leaves it only noted.
                if (t.chosen && t.position != null && to(t) == t.day && t.day!! >= today) change("elegir", t).put("day", t.day).put("position", t.position) else null) }),
                { all -> some.fold(all) { l, t -> l.put(t.copy(place = if (to(t) == null) "inbox" else "day", day = to(t), chosen = t.chosen && to(t) == t.day, startTime = if (to(t) == null) null else t.startTime)) } }, fixedDay = false)
        }
        move { day }
        val where = if (day == null) "tu Inbox" else dayWord(day)
        said(if (list.size == 1) "A $where: ${list[0].title}" else "${list.size} tareas pasaron a $where.") { move { it.day } }
    }

    /** "hoy", "mañana", "el jueves 31". */
    fun dayWord(day: String) = when (day) { today -> "hoy"; tomorrow -> "mañana"; else -> "el ${dayName(day)}" }

    /** Only what the phone really has set is promised. */
    private fun sayRings(t: Task) {
        val day = t.day ?: return
        val time = t.startTime ?: return
        notice = if (day == today && minutes(time) <= minutesNow()) "Guardada. Esa hora ya pasó: hoy no sonará."
                 else if (TaskAlarm.find(getApplication(), t.id)?.let { it.at > 0 && it.day == day && it.start == time } == true)
                     PlanAlarm.problem(getApplication())?.let { "Guardada. ${it.text}" } ?: "Sonará ${dayWord(day)} a las ${clock(time)}."
                 else "Guardada, pero su alarma no quedó puesta. Apágala y préndela otra vez."
    }

    fun areaById(id: String?): Area? = areas.firstOrNull { it.id == id }
    fun areaOf(task: Task): Area? = areaById(task.areaId)

    fun delete(task: Task) {
        act("organize", changes(listOf(change("eliminar", task))), { all -> all.filter { it.id != task.id } })
        said("Eliminada: ${task.title}") { recover(task) }
    }

    /** Swept to the left: the row is seen leaving, and then it is the same as deleting it. */
    fun sweep(task: Task): Boolean {
        if (task.id in swept) return true
        // A copy of another day has no "Deshacer": nothing leaves by a gesture until the list is today's.
        if (oldCopyDay != null) { notice = if (offline) "Sin conexión. Eso necesita conexión." else "Se está actualizando. Prueba en un segundo."; return false }
        swept = swept + task.id
        viewModelScope.launch { kotlinx.coroutines.delay(300); delete(task); swept = swept - task.id }
        return true
    }

    fun recover(task: Task) = act("organize", changes(listOf(change("recuperar", task))), { it.put(task.copy(deleted = false)).filter { t -> t.id != task.id || !t.done || t.day == today || t.doneOn != null } }) {
        notice = "\"${task.title}\" volvió a ${if (task.done) "tus hechas" else if (task.day == null) "tu Inbox" else "su día"}."
    }

    /** What was deleted and can still come back. Null: not asked yet, or it could not be asked (and that was said). */
    var deleted by mutableStateOf<List<Task>?>(null); private set
    fun loadDeleted() { deleted = null; run(true) { deleted = whole("deleted").optJSONArray("items").tasks() } }

    /** A confirmation that was sent, or could not be sent, and has no answer yet. */
    data class PendingPlan(val day: String, val args: JSONObject, val sent: Boolean)
    var pendingPlan by mutableStateOf<PendingPlan?>(null); private set

    /** True while the confirmation is travelling. */
    var planSending by mutableStateOf(false); private set

    /** The three first ones of tomorrow are the plan the service asks for. The list itself does not change. */
    fun tomorrowReady() = plan(tasks.ofDay(tomorrow).filter { !it.waiting }.take(3).map { it.id }, rest = false)
    fun tomorrowRests() = plan(emptyList(), rest = true)

    private fun plan(ids: List<String>, rest: Boolean) {
        if (pendingPlan != null) return
        if (oldCopyDay != null) { run(true) { waitForToday() }; return }
        // The date being planned, the today it was seen with and the request
        // id stay with the attempt: a retry is the same request, never a new one.
        val args = JSONObject().put("day", tomorrow).put("expected_today", today)
            .put("task_ids", JSONArray(ids)).put("rest", rest)
            .put("request_id", java.util.UUID.randomUUID().toString())
        val p = PendingPlan(tomorrow, args, sent = false)
        pendingPlan = p        // from this very touch it cannot be sent twice
        run(true) { sendPlan(p) }
    }

    private suspend fun sendPlan(p: PendingPlan) {
        planSending = true
        val session = api.session
        val r = try {
            writing.withLock { api.call("plan_day", JSONObject(p.args.toString()), write = true) }
        } catch (e: Offline) {
            wentOffline()
            // Never say "confirmed" without the service's answer.
            if (pendingPlan === p) pendingPlan = p.copy(sent = p.sent || e.sent)
            return
        } finally {
            planSending = false
        }
        // The service answered: the doubt is over, whatever happens to the reload after.
        writes++
        pendingPlan = null
        if (r.optBoolean("ok")) confirmedNow(p.day, p.args.optBoolean("rest"))
        if (r.optBoolean("ok")) TaskAlarm.changed(getApplication(), r, timezone, session)
        // Of its message only what is about the pair: which tasks they are is on screen, and a crossing was said when it was made.
        notice = if (!r.optBoolean("ok")) saying(r) else ("Mañana listo. " + (Regex("(¡Los dos cumplieron!|Para la racha falta).*$").find(r.optString("message"))?.value ?: "")).trim()
        reloadAfterWrite()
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
        if (confirmed) { writes++; confirmedNow(p.day, p.args.optBoolean("rest")) }
        reloadAfterWrite()
    }

    /**
     * The service said this day is confirmed. The screen and the alarm know
     * it at once, also if the reload after fails: a good confirmation is
     * never shown as pending.
     */
    private fun confirmedNow(day: String, rest: Boolean) {
        if (day != tomorrow) return
        tomorrowConfirmed = true
        tomorrowRest = rest
        streakStale = true   // until the next load: the count and the days are from before
        PlanAlarm.remember(getApplication(), tomorrow, timezone, true)
        Nudges.settle(getApplication(), mine = true, theirs = false)
        streak?.let { old ->
            val s = JSONObject(old.toString())
            s.optJSONObject("me")?.put("tomorrow_confirmed", true)
            streak = s
        }
    }

    /** "Reintentar": the same request again, with the same id. After midnight the service itself says the day changed. */
    fun retryPlan() = run(true) { pendingPlan?.let { if (!planSending) sendPlan(it) } }

    /** Tomorrow got confirmed but the streak on screen is from before: Racha says so instead of contradicting itself. */
    var streakStale by mutableStateOf(false); private set

    /** Called by the alarm of the morning: the first one is pointed at, until the person leaves Hoy. */
    var beginning by mutableStateOf(false)

    /** True the first time the goal of a day is seen met: the party is once a day, also if the last one was marked from a notice. */
    fun firstWin(): Boolean = (viewPrefs.getString("won", null) != today).also { if (it) viewPrefs.edit().putString("won", today).apply() }

    /** The sheet of the permissions is on screen: by itself, from the yellow line, or from Perfil. */
    var setupOpen by mutableStateOf(false)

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

    fun leaveDuo() = run(true) { if (!waitForToday()) write("leave_duo", JSONObject())?.let { notice = saying(it); reloadAfterWrite() } }

    fun saveName(newName: String) = run { write("save_profile", JSONObject().put("name", newName))?.let { if (!it.optBoolean("ok")) notice = saying(it); reloadAfterWrite() } }

    private fun JSONObject.areas() = optJSONArray("areas").objects().map { Area(it.getString("id"), it.getString("name"), it.getString("color"), it.getString("icon")) }

    /** `id` null: a new one. `then` gets why it could not be, or null: the sheet covers the notices, so it says it itself. */
    fun saveArea(id: String?, name: String, color: String, icon: String, then: (String?) -> Unit) = area(then, JSONObject().put("name", name).put("color", color).put("icon", icon).apply { if (id != null) put("id", id) })
    fun deleteArea(area: Area, then: (String?) -> Unit) = area(then, JSONObject().put("id", area.id).put("delete", true))
    private fun area(then: (String?) -> Unit, args: JSONObject) = run(quiet = true) {
        var why: String? = "Algo falló. Prueba otra vez."
        val r = try {
            writing.withLock { write("save_area", args) }.also { r ->
                why = when {
                    r == null -> notice   // no answer came: it already says what to do
                    r.optBoolean("ok") -> null
                    r.optString("message").startsWith("No existe la operación") -> "Todavía no se puede: falta actualizar el servicio."
                    else -> r.optString("message")
                }
                if (r != null && why == null) { areas = r.areas(); notice = r.optString("message") }
            }
        } catch (e: Offline) { why = "Sin conexión. Eso necesita conexión."; throw e } finally { then(why) }
        if (r != null) reloadAfterWrite()
    }

    fun saveAntivision(text: String) = run { write("save_profile", JSONObject().put("antivision", text))?.let { notice = if (it.optBoolean("ok")) "Guardada. Saldrá cuando estés por rendirte." else saying(it); reloadAfterWrite() } }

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
