package app.isiteki

import org.json.JSONObject

// The phone keeps one single list of tasks. Every screen is a look at it, and
// a change is made on it at once, before the service answers. Nothing here
// touches Android: it has its own tests (ListsTest).

/** The order of every day: priority, then hour. Between equals, as they come: the oldest first. */
private val taskOrder = compareBy<Task>({ it.priority }, { it.startTime ?: "99" })

/** How Hoy is seen on this device. Only seen: the plan of tomorrow and Claude go on by priority. */
enum class DayView(val label: String) { Priority("Prioridad"), Hour("Hora"), Calendar("Calendario") }
private val byHour = compareBy<Task>({ it.startTime ?: "99" }, { it.priority })
/** By hour, what has none goes after, by priority. */
fun List<Task>.ordered(by: DayView): List<Task> = if (by == DayView.Priority) this else sortedWith(byHour)

/** Where a task goes in the day drawn by hours: from, to (as drawn), and its column among the ones it crosses. */
data class Block(val task: Task, val from: Int, val to: Int, val lane: Int, val lanes: Int)

/** Nothing shorter than this is drawn: a finger has to find it. */
const val SHORTEST_BLOCK = 30

/** The tasks with an hour, side by side when they cross. The ones that only touch (one ends when the other begins) do not share the width. */
fun List<Task>.blocks(): List<Block> {
    val out = mutableListOf<Block>()
    val group = mutableListOf<Block>()
    fun close() { val n = (group.maxOfOrNull { it.lane } ?: 0) + 1; group.forEach { out += it.copy(lanes = n) }; group.clear() }
    filter { it.startTime != null }.sortedWith(compareBy({ it.startTime }, { it.priority })).forEach { t ->
        val from = minutes(t.startTime!!)
        val to = from + maxOf(t.durationMin ?: 60, SHORTEST_BLOCK)
        if (group.isNotEmpty() && group.all { it.to <= from }) close()
        val lane = generateSequence(0) { it + 1 }.first { n -> group.none { it.lane == n && it.to > from } }
        group += Block(t, from, to, lane, 1)
    }
    close()
    return out
}

/** The hours drawn: from the first thing still to do, or from now if that is before (null: it is not that day), to 11 pm; to midnight if something goes on. */
fun hoursDrawn(blocks: List<Block>, now: Int?): IntRange {
    val last = (maxOf(23 * 60, blocks.maxOfOrNull { it.to } ?: 0, (now ?: 0) + 1) + 59) / 60
    return (blocks.map { it.from } + listOfNotNull(now)).min() / 60..minOf(last, 24)
}

/** An hour with nothing in it is drawn this small, so the next thing is not three screens below. */
const val EMPTY_HOUR = 0.4f

/** How far down a minute goes from the first hour drawn, counted in whole hours. The hours with something keep all their height. */
fun List<Block>.down(first: Int, minute: Int): Float {
    fun height(h: Int) = if (any { it.from < (h + 1) * 60 && it.to > h * 60 }) 1f else EMPTY_HOUR
    return (first until minute / 60).fold(0f) { sum, h -> sum + height(h) } + height(minute / 60) * (minute % 60) / 60f
}

fun List<Task>.ofDay(day: String) = filter { !it.done && it.day == day }.sortedWith(taskOrder)
fun List<Task>.doneOf(day: String) = filter { it.done && it.day == day }
fun List<Task>.overdue(today: String) = filter { !it.done && it.day != null && it.day < today }.sortedWith(compareBy<Task>({ it.priority }, { it.day }).then(taskOrder))

/** Its hour of today is over and it is still to do. While its stretch lasts it is not late: whoever is in the meeting is doing it. `now`: minutes of today. */
fun Task.hourOver(today: String, now: Int): Boolean = !done && startTime != null && day == today && now >= minutes(startTime) + (durationMin ?: 60)

/** The stretches of a day already taken, in minutes. `except`: the task being changed does not get in its own way. */
fun List<Task>.taken(day: String, except: String? = null): List<IntRange> =
    filter { !it.done && it.day == day && it.id != except && it.startTime != null }.map { t -> minutes(t.startTime!!).let { it until it + (t.durationMin ?: 60) } }

private val partsOfDay = listOf(listOf(9, 10, 8, 11), listOf(12, 13), listOf(15, 16, 14, 17), listOf(19, 20, 18, 21))

/**
 * The hours worth offering, few and free. Today (`now`: its minutes): in a
 * moment, the next two, and one later on. Another day (null): one for each
 * part of it. None goes past midnight. Free is that the whole `length` fits.
 */
fun hourIdeas(now: Int?, taken: List<IntRange>, length: Int = 60): List<Int> {
    fun free(m: Int) = taken.none { m <= it.last && it.first < m + length }
    fun later(than: Int) = partsOfDay.mapNotNull { part -> part.map { it * 60 }.firstOrNull { it > than && free(it) } }
    if (now == null) return later(-1)
    val soon = (now / 5 + 1) * 5
    val half = (now + 15 + 29) / 30 * 30
    val next = (listOf(half) + (half / 60 + 1..23).map { it * 60 }).filter { free(it) }.take(2)
    return (listOf(soon) + next + later((next.lastOrNull() ?: soon) + 120).take(1)).filter { it < 24 * 60 }.distinct()
}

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

/** The lives of the pair (spec 17). The service counts them; this only says them. */
fun livesText(lives: Int, max: Int) = if (lives == 1) "Última vida de este mes" else "$lives de $max vidas este mes"

/** What to say of last night, if a plan was missing. Never whose. */
fun nightText(night: String?): String? = when (night) {
    "salvada" -> "Anoche faltó un plan y se usó una vida. La racha sigue."
    "perdida" -> "Se acabaron las vidas. Hoy empieza otra racha."
    else -> null
}

/** "3, 7 y 14 días". */
fun reachedDays(days: List<Int>) = (if (days.size < 2) days.joinToString() else days.dropLast(1).joinToString() + " y " + days.last()) + " días"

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

/** How many days back the history goes, today included. */
const val HISTORY_DAYS = 7

/** The list with one mark made here and not sent yet. What is no longer done loses the day it was done: marked again, it is of now. */
fun List<Task>.ticked(d: JSONObject): List<Task> = map { if (it.id != d.getString("id")) it else if (d.getBoolean("done")) it.copy(done = true) else it.copy(done = false, doneOn = null, doneAt = null) }

/** What the history shows: done, and with the day it was done. */
fun List<Task>.finished() = filter { it.done && !it.deleted && it.doneOn != null }

/** The history without what the service says is pending again, or deleted. */
fun List<Task>.without(changed: List<Task>): List<Task> = changed.filter { !it.done || it.deleted }.map { it.id }.toSet().let { gone -> filter { it.id !in gone } }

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
