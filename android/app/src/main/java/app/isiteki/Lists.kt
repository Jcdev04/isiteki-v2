package app.isiteki

import org.json.JSONObject

// The phone keeps one single list of tasks. Every screen is a look at it, and
// a change is made on it at once, before the service answers. Nothing here
// touches Android: it has its own tests (ListsTest).

/** The order of every day: priority, then hour. Between equals, as they come: the oldest first. */
private val taskOrder = compareBy<Task>({ it.priority }, { it.startTime ?: "99" })

fun List<Task>.ofDay(day: String) = filter { !it.done && it.day == day }.sortedWith(taskOrder)
fun List<Task>.doneOf(day: String) = filter { it.done && it.day == day }
fun List<Task>.overdue(today: String) = filter { !it.done && it.day != null && it.day < today }.sortedWith(compareBy<Task>({ it.priority }, { it.day }).then(taskOrder))

/** How many done make a good day. Only the person's own: the streak does not look at it. */
const val GOAL = 3

/**
 * What was marked here since the service last counted. Marking and unmarking the same one leaves nothing.
 */
fun Map<String, Boolean>.toggled(id: String, done: Boolean): Map<String, Boolean> = if (this[id] == !done) minus(id) else plus(id to done)

private fun faltan(n: Int) = if (n == 1) "Falta 1" else "Faltan $n"

/** How the day goes, in few words. `left`: what is still pending today. Never a reproach. */
fun goalTitle(done: Int, left: Int, focusSec: Int): String = when {
    done >= GOAL -> "¡Meta cumplida!"
    done > 0 && left == 0 -> "Listo por hoy"
    done == 0 -> if (focusSec >= 60) "Vas por la primera" else "Empieza por una"
    else -> (if (done == 1) "Ya va 1. " else "Ya van $done. ") + faltan(GOAL - done)
}

/** What goes under it, if there is something to say. */
fun goalDetail(done: Int, left: Int, focusSec: Int): String? = listOfNotNull(
    if (done > GOAL) "$done hechas" else if (done == 0) "Tu meta de hoy: $GOAL" else if (left == 0 && done < GOAL) (if (done == 1) "1 hecha" else "$done hechas") else null,
    if (focusSec >= 60) "${durationText(focusSec / 60)} de enfoque" else null,
).joinToString(" · ").ifEmpty { null }

/** The last days of the streak, by what was done. The days without a plan are not pointed at. */
fun plannedDays(done: Int, total: Int, together: Boolean): String = when {
    total == 0 || done == 0 -> "Mañana puede ser el primero"
    else -> (if (together) "Planificaron " else "Planificaste ") + if (done == total) (if (total == 1) "el último día" else "los últimos $total días") else "$done de los últimos $total días"
}

/** Without a date. The last one written goes first: that is the one just thought of. */
fun List<Task>.inbox() = filter { !it.done && it.day == null }.asReversed().sortedBy { it.priority }

/** What the app keeps: every pending task, and what was already done of today. */
private fun Task.kept(today: String) = !deleted && (!done || day == today)

/** The list with what the service says these tasks are now. Each one stays in its place. */
fun List<Task>.with(changed: List<Task>, today: String): List<Task> {
    val now = changed.associateBy { it.id }
    val here = map { it.id }.toSet()
    return (map { now[it.id] ?: it } + now.values.filter { it.id !in here }).filter { it.kept(today) }
}

/** The list with one task changed, or put back if it was not there. */
fun List<Task>.put(task: Task): List<Task> = if (any { it.id == task.id }) map { if (it.id == task.id) task else it } else this + task

/** How a task looks after the edit, before the service says so. */
fun Task.edited(n: NewTask, rings: Boolean) = copy(
    title = n.title, areaId = n.areaId, priority = n.priority, place = if (n.day == null) "inbox" else "day", day = n.day, startTime = n.startTime,
    durationMin = n.durationMin ?: if (n.startTime != null) 60 else null, rings = n.startTime != null && rings,
)

/**
 * Only what changed, as the service asks for it: first the place and the hour,
 * then the rest. They travel in one request: all is saved or nothing is.
 */
fun Task.editChanges(n: NewTask, rings: Boolean): List<JSONObject> {
    val to = edited(n, rings)
    fun JSONObject.orNull(name: String, value: Any?) = put(name, value ?: JSONObject.NULL)
    val moved = to.day != day || to.startTime != startTime
    val move = if (!moved) null else JSONObject().put("action", "mover").put("id", id).put("place", to.place).orNull("start_time", to.startTime).apply {
        if (to.day != null) put("day", to.day)
        if (to.startTime != null) put("duration_min", to.durationMin)
    }
    // What the service leaves by itself after moving it.
    val durationLeft = when { !moved -> durationMin; to.startTime != null -> to.durationMin; startTime == null -> durationMin; else -> null }
    val ringsLeft = when { to.startTime == null -> false; moved && startTime == null -> true; else -> this.rings }
    val edit = JSONObject().apply {
        if (to.title != title) put("title", to.title)
        if (to.areaId != areaId) orNull("area_id", to.areaId)
        if (to.priority != priority) put("priority", to.priority)
        if (to.durationMin != durationLeft) orNull("duration_min", to.durationMin)
        if (to.rings != ringsLeft) put("rings", to.rings)
    }
    return listOfNotNull(move, edit.takeIf { it.length() > 0 }?.put("action", "editar")?.put("id", id))
}

/** What was done in one week: how much each day, and in which areas. */
data class Week(val start: String, val doneByDay: Map<String, Int>, val doneByArea: List<Pair<String?, Int>>, val focusMin: Int = 0) {
    val done: Int get() = doneByArea.sumOf { it.second }
}

fun JSONObject.toWeek() = Week(
    getString("start"),
    getJSONArray("days").objects().associate { it.getString("day") to it.getInt("done_count") },
    getJSONArray("done_by_area").objects().map { it.str("area_id") to it.getInt("count") },
    optInt("focus_sec") / 60,
)
