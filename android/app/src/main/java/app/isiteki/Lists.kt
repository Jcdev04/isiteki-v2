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

/** The hours drawn: from the first thing still to do, or from now if that is before (null: it is not that day), to the hour after the last one. Nothing is drawn below it: hours of empty lines say nothing. */
fun hoursDrawn(blocks: List<Block>, now: Int?): IntRange {
    val last = (maxOf(blocks.maxOfOrNull { it.to } ?: 0, (now ?: 0) + 1) + 59) / 60
    return (blocks.map { it.from } + listOfNotNull(now)).min() / 60..minOf(last, 24)
}

/** An hour with nothing in it is drawn this small, so the next thing is not three screens below. */
const val EMPTY_HOUR = 0.4f

private fun List<Block>.busy(h: Int) = any { it.from < (h + 1) * 60 && it.to > h * 60 }

/** The stretches of three hours or more with nothing in them: each is drawn as one, "Libre hasta las 5 pm". The hour of now is never inside. */
fun List<Block>.folds(hours: IntRange, now: Int?): List<IntRange> {
    val out = mutableListOf<IntRange>()
    var from = hours.first
    for (h in hours) if (h == hours.last || busy(h) || now != null && now / 60 == h) { if (h - from >= 3) out += from until h; from = h + 1 }
    return out
}

/** How far down a minute goes from the first hour drawn, counted in whole hours. The hours with something keep all their height. */
fun List<Block>.down(first: Int, minute: Int, folds: List<IntRange> = emptyList()): Float {
    fun height(h: Int) = if (busy(h)) 1f else if (folds.any { h in it && h != it.first }) 0f else EMPTY_HOUR
    return (first until minute / 60).fold(0f) { sum, h -> sum + height(h) } + height(minute / 60) * (minute % 60) / 60f
}

fun List<Task>.ofDay(day: String) = filter { !it.done && it.day == day }.sortedWith(taskOrder)
/** Written here for today while what is on screen is still of another day: it has no place in that list, and it is never out of sight. */
fun List<Task>.apart(shown: String, today: String) = if (shown == today) emptyList() else filter { it.waiting && it.day == today }
fun List<Task>.doneOf(day: String) = filter { it.done && it.day == day }
fun List<Task>.overdue(today: String) = filter { !it.done && it.day != null && it.day < today }.sortedWith(compareBy<Task>({ it.priority }, { it.day }).then(taskOrder))

/** What was chosen the night before, in the order it was chosen. */
fun List<Task>.chosenOf(day: String) = filter { !it.done && it.chosen && it.day == day }.sortedBy { it.position ?: 9 }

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

/**
 * How the day goes. With a plan, the goal is what was chosen: `of` are those, and `apart` what was done besides.
 * Without one it is `GOAL`, of any. `left`: what is still pending today. `open`: of the chosen ones.
 */
data class Progress(val done: Int, val of: Int, val planned: Boolean, val apart: Int, val left: Int, val open: Int = 0) {
    val won: Boolean get() = done >= of
    /** Nothing chosen is left, but not all of it was done: the rest went to another day. Said as it is, without a party. */
    val closed: Boolean get() = planned && !won && open == 0
}

/** `picked`: how many the plan of today had, as the service says. Moving one to another day does not make the goal smaller. */
fun List<Task>.progress(today: String, doneToday: Int, picked: Int): Progress {
    val left = ofDay(today).size + overdue(today).size
    val chosen = filter { it.chosen && it.day == today }
    if (chosen.isEmpty()) return Progress(doneToday, if (left == 0) minOf(doneToday, GOAL) else GOAL, false, 0, left)
    val done = chosen.count { it.done }
    return Progress(done, maxOf(chosen.size, picked), true, (doneToday - done).coerceAtLeast(0), left, chosen.size - done)
}

/** In few words. Never a reproach. */
fun goalTitle(p: Progress, focusSec: Int): String = when {
    p.planned && p.won -> "${p.done} de ${p.of}. Cumpliste lo que te propusiste."
    p.closed -> "Hiciste ${p.done} de ${p.of}"
    p.done >= GOAL && !p.planned -> "¡Meta cumplida!"
    p.won -> "Listo por hoy"
    p.done == 0 -> if (focusSec >= 60) "Vas por la primera" else "Empieza por una"
    else -> (if (p.done == 1) "Ya va 1. " else "Ya van ${p.done}. ") + faltan(p.of - p.done)
}

/** What goes under it, if there is something to say. How many were chosen is said by the circles. */
fun goalDetail(p: Progress): String? {
    fun hechas(n: Int) = if (n == 1) "1 hecha" else "$n hechas"
    return when {
        p.planned -> listOfNotNull(if (p.won) "Por hoy, listo" else if (p.closed) "Lo demás pasó a otro momento" else null, if (p.apart > 0) hechas(p.apart) + " aparte" else null).joinToString(" · ").ifEmpty { null }
        p.done > GOAL || p.won && p.done < GOAL -> hechas(p.done)
        else -> null
    }
}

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
    durationMin = n.durationMin ?: if (n.startTime != null) 60 else null, rings = n.startTime != null && rings, chosen = chosen && n.day == day,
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
