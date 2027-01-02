package app.isiteki

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** One list of tasks: what each screen takes from it, and what an edit sends. */
class ListsTest {
    private val today = "2026-12-28"
    private fun task(id: String, day: String? = today, start: String? = null, p: Int = 4, done: Boolean = false, min: Int? = null, rings: Boolean = false, area: String? = null) =
        Task(id, id, null, area, if (day == null) "inbox" else "day", day, start, min, null, done, rings = rings, priority = p)
    private fun Task.new() = NewTask(title, day, startTime, durationMin, priority, areaId)
    private fun List<Task>.ids() = joinToString(" ") { it.id }

    @Test fun `a day goes by priority, then hour, then the oldest`() {
        val all = listOf(task("old"), task("late", start = "16:00"), task("early", start = "09:00"), task("top", p = 1), task("new"), task("done", done = true), task("other", "2026-12-29"))
        assertEquals("top early late old new", all.ofDay(today).ids())
        assertEquals("done", all.doneOf(today).ids())
    }

    @Test fun `every pending task is in one screen`() {
        val all = listOf(task("a", null), task("b", null), task("c", null, p = 2), task("past", "2026-12-20"), task("now"), task("far", "2027-03-01"))
        assertEquals("c b a", all.inbox().ids())
        assertEquals("past", all.overdue(today).ids())
        assertEquals(all.size, all.inbox().size + all.overdue(today).size + all.ofDay(today).size + all.ofDay("2027-03-01").size)
    }

    @Test fun `the answer of the service replaces the guess, in its place`() {
        val all = listOf(task("a"), task("b"), task("c"))
        assertEquals("a b c d", all.with(listOf(task("b", p = 1), task("d")), today).ids())
        assertEquals("a c", all.with(listOf(task("b").copy(deleted = true)), today).ids())
        assertEquals("a b c", all.with(listOf(task("b", done = true)), today).ids())
        assertEquals("a c", all.with(listOf(task("b", "2026-12-20", done = true)), today).ids())   // done of another day: not kept
        assertEquals("a b c", all.put(task("b", p = 1)).ids())
        assertEquals("a b c d", all.put(task("d")).ids())
    }

    @Test fun `an edit that changes nothing sends nothing`() {
        assertTrue(task("a").run { editChanges(new(), false) }.isEmpty())
        assertTrue(task("a", start = "15:00", min = 60, rings = true).run { editChanges(new(), true) }.isEmpty())
        assertTrue(task("a", null, min = 30).run { editChanges(new(), false) }.isEmpty())
    }

    @Test fun `only what changed is sent`() {
        val a = task("a", area = "w")
        assertEquals("""[{"action":"editar","id":"a","title":"b"}]""", sent(a, a.new().copy(title = "b")))
        assertEquals("""[{"action":"editar","area_id":null,"id":"a","priority":1}]""", sent(a, a.new().copy(areaId = null, priority = 1)))
        assertEquals("""[{"action":"mover","day":"2026-12-31","id":"a","place":"day","start_time":null}]""", sent(a, a.new().copy(day = "2026-12-31")))
    }

    @Test fun `an hour takes its duration and its alarm`() {
        val a = task("a", null, min = 30)
        val at = a.new().copy(day = today, startTime = "15:00")
        val move = """{"action":"mover","day":"$today","duration_min":30,"id":"a","place":"day","start_time":"15:00"}"""
        assertEquals("[$move]", sent(a, at, true))   // the service rings by itself
        assertEquals("""[$move,{"action":"editar","id":"a","rings":false}]""", sent(a, at, false))
        assertEquals(60, a.edited(at.copy(durationMin = null), true).durationMin)
    }

    @Test fun `without its hour it keeps the duration only if asked`() {
        val a = task("a", start = "15:00", min = 45, rings = true)
        val move = """{"action":"mover","day":"$today","id":"a","place":"day","start_time":null}"""
        assertEquals("[$move]", sent(a, a.new().copy(startTime = null, durationMin = null), true))
        assertEquals("""[$move,{"action":"editar","duration_min":45,"id":"a"}]""", sent(a, a.new().copy(startTime = null), true))
        assertEquals("""[{"action":"mover","id":"a","place":"inbox","start_time":null}]""", sent(a, a.new().copy(day = null, startTime = null, durationMin = null)))
        assertEquals("""[{"action":"editar","duration_min":90,"id":"a"}]""", sent(a, a.new().copy(durationMin = 90), true))
    }

    /** The changes with their fields in order, so the text can be compared. */
    private fun sent(t: Task, n: NewTask, rings: Boolean = false) = t.editChanges(n, rings).joinToString(",", "[", "]") { c ->
        c.keys().asSequence().toList().sorted().joinToString(",", "{", "}") { k -> "\"$k\":" + c.get(k).let { if (it is String) "\"$it\"" else "$it" } }
    }

    @Test fun `the goal of the day says how it goes, without reproach`() {
        fun p(done: Int, left: Int) = Progress(done, if (left == 0) minOf(done, GOAL) else GOAL, false, 0, left)
        assertEquals("Empieza por una", goalTitle(p(0, 4), 0))
        assertEquals("Vas por la primera", goalTitle(p(0, 4), 300))
        assertEquals(null, goalDetail(p(0, 4)))
        assertEquals(listOf("Ya va 1. Faltan 2", "Ya van 2. Falta 1", "¡Meta cumplida!", "¡Meta cumplida!"), listOf(1, 2, 3, 5).map { goalTitle(p(it, 4), 0) })
        // Two of two: nothing is missing.
        assertEquals("Listo por hoy", goalTitle(p(2, 0), 0))
        assertEquals("2 hechas", goalDetail(p(2, 0)))
        assertEquals("5 hechas", goalDetail(p(5, 1)))
        assertEquals(null, goalDetail(p(2, 1)))
    }

    @Test fun `with a plan the goal is what was chosen, and nothing else`() {
        fun t(id: String, position: Int?, done: Boolean = false, chosen: Boolean = true, day: String = today) =
            Task(id, id, null, null, "day", day, null, null, position, done, chosen = chosen)
        val plan = listOf(t("b", 2), t("a", 1), t("loose", null, chosen = false), t("old", 1, day = "2026-01-01"))
        assertEquals(listOf("a", "b"), plan.chosenOf(today).map { it.id })
        plan.progress(today, 0, 2).let { assertEquals(listOf(0, 2, true, false), listOf(it.done, it.of, it.planned, it.won)); assertEquals(null, goalDetail(it)) }
        // Another one was done: it counts apart, it does not fill a circle.
        plan.progress(today, 1, 2).let { assertEquals(0, it.done); assertEquals("1 hecha aparte", goalDetail(it)) }
        val one = plan.map { if (it.id == "a") it.copy(done = true, position = null) else it }
        one.progress(today, 1, 2).let { assertEquals("Ya va 1. Falta 1", goalTitle(it, 0)); assertEquals(null, goalDetail(it)) }
        val both = plan.map { if (it.id == "a" || it.id == "b") it.copy(done = true, position = null) else it }
        both.progress(today, 2, 2).let {
            assertEquals(true, it.won)
            assertEquals("2 de 2. Cumpliste lo que te propusiste.", goalTitle(it, 0))
            assertEquals("Por hoy, listo", goalDetail(it))
        }
        assertEquals("Por hoy, listo · 3 hechas aparte", goalDetail(both.progress(today, 5, 2)))
        // One finished and the other sent to tomorrow: it is told as it was, and it is not a goal met.
        one.map { if (it.id == "b") it.copy(day = "2027-06-01", chosen = false) else it }.progress(today, 1, 2).let {
            assertEquals(listOf(false, true), listOf(it.won, it.closed))
            assertEquals("Hiciste 1 de 2", goalTitle(it, 0))
            assertEquals("Lo demás pasó a otro momento", goalDetail(it))
        }
        // Without a plan, the usual goal, and no empty circles once nothing is left.
        assertEquals(Progress(1, 3, false, 0, 1), listOf(t("x", null, chosen = false)).progress(today, 1, 0))
        assertEquals(Progress(2, 2, false, 0, 0), emptyList<Task>().progress(today, 2, 0))
    }

    @Test fun `the days of the streak are told by what was done`() {
        assertEquals("Planificaron 5 de los últimos 7 días", plannedDays(5, 7, true))
        assertEquals("Planificaste los últimos 7 días", plannedDays(7, 7, false))
        assertEquals("Mañana puede ser el primero", plannedDays(0, 7, true))
        assertEquals("Planificaron el último día", plannedDays(1, 1, true))
    }

    @Test fun `lives, last night and achievements in words`() {
        assertEquals(listOf("5 de 5 vidas este mes", "2 de 5 vidas este mes", "Última vida de este mes"), listOf(5, 2, 1).map { livesText(it, 5) })
        assertEquals("Anoche faltó un plan y se usó una vida. La racha sigue.", nightText("salvada"))
        assertEquals("Se acabaron las vidas. Hoy empieza otra racha.", nightText("perdida"))
        assertEquals(null, nightText(null))
        assertEquals(listOf("3 días", "3 y 7 días", "3, 7 y 14 días"), listOf(listOf(3), listOf(3, 7), listOf(3, 7, 14)).map { reachedDays(it) })
    }

    @Test fun `marking and unmarking the same one counts nothing`() {
        val none = emptyMap<String, Boolean>()
        assertEquals(mapOf("a" to true), none.toggled("a", true))
        assertEquals(none, none.toggled("a", true).toggled("a", false))
        // One the service already counted as done, taken back.
        assertEquals(mapOf("a" to false), none.toggled("a", false))
        assertEquals(none, none.toggled("a", false).toggled("a", true))
    }

    @Test fun `a row is deleted after a part of a phone, and never a long trip on a tablet`() {
        assertEquals(120f, awayAt(300f, 160f))
        assertEquals(160f, awayAt(900f, 160f))
    }

    private fun hours(now: Int?, vararg taken: IntRange) = hourIdeas(now, taken.toList()).map { "%d:%02d".format(it / 60, it % 60) }

    @Test fun `the hours offered for today begin now`() {
        assertEquals(listOf("17:15", "17:30", "18:00", "21:00"), hours(17 * 60 + 12))
        assertEquals(listOf("8:15", "8:30", "9:00", "12:00"), hours(8 * 60 + 12))
        assertEquals(listOf("8:20", "8:30", "9:00", "12:00"), hours(8 * 60 + 15))
        assertEquals(listOf("22:45", "23:00"), hours(22 * 60 + 40))
        assertEquals(listOf("23:55"), hours(23 * 60 + 50))
        assertEquals(emptyList<String>(), hours(23 * 60 + 57))   // nothing past midnight
    }

    @Test fun `what is taken is not offered`() {
        assertEquals(listOf("17:15", "19:00", "20:00"), hours(17 * 60 + 12, 17 * 60 + 30 until 19 * 60))
        assertEquals(listOf("9:00", "12:00", "15:00", "19:00"), hours(null))
        assertEquals(listOf("11:00", "12:00", "16:00", "19:00"), hours(null, 8 * 60 until 11 * 60, 15 * 60 until 16 * 60))
        assertEquals(listOf("8:00", "12:00", "15:00", "19:00"), hours(null, 9 * 60 + 30 until 10 * 60 + 30))   // from 9 to 10 does not fit either
        assertEquals(listOf(11 * 60, 12 * 60, 15 * 60, 19 * 60), hourIdeas(null, listOf(9 * 60 + 30 until 10 * 60 + 30), 120))
    }

    @Test fun `an hour is over when its stretch ends, not when it begins`() {
        val t = Task("a", "Reunión", null, null, "day", "2026-12-30", "15:00", 90, null, false)
        assertEquals(listOf(false, false, true), listOf(14 * 60, 16 * 60, 16 * 60 + 30).map { t.hourOver("2026-12-30", it) })
        assertEquals(true, t.copy(durationMin = null).hourOver("2026-12-30", 16 * 60))
        assertEquals(false, t.hourOver("2026-12-31", 0))   // of another day: its date says it
        assertEquals(false, t.hourOver("2026-12-29", 23 * 60))
        assertEquals(false, t.copy(done = true).hourOver("2026-12-30", 23 * 60))
        assertEquals(false, t.copy(startTime = null).hourOver("2026-12-30", 23 * 60))
    }

    @Test fun `the task being changed does not get in its own way`() {
        val t = Task("a", "Reunión", null, null, "day", "2026-12-30", "15:00", 90, null, false)
        assertEquals(listOf(900 until 990), listOf(t).taken("2026-12-30"))
        assertEquals(emptyList<IntRange>(), listOf(t).taken("2026-12-30", "a"))
        assertEquals(emptyList<IntRange>(), listOf(t, t.copy(id = "b", done = true)).taken("2026-12-31"))
    }

    private fun at(id: String, start: String?, min: Int? = null, priority: Int = 4) = Task(id, id, null, null, "day", "2026-12-30", start, min, null, false, priority = priority)
    private fun drawn(vararg t: Task) = t.toList().blocks().map { "${it.task.id} ${it.from}-${it.to} ${it.lane + 1}/${it.lanes}" }

    @Test fun `by hour, what has no hour goes after by priority`() {
        val list = listOf(at("a", null, priority = 1), at("b", "15:00", priority = 1), at("c", "09:00"), at("d", null, priority = 2), at("e", "09:00", priority = 2))
        assertEquals(listOf("e", "c", "b", "a", "d"), list.ordered(DayView.Hour).map { it.id })
        assertEquals(list, list.ordered(DayView.Priority))
    }

    @Test fun `tasks that cross go side by side, and the ones that only touch do not`() {
        assertEquals(listOf("a 540-600 1/1", "b 600-660 1/1"), drawn(at("a", "09:00", 60), at("b", "10:00")))
        assertEquals(listOf("a 540-660 1/2", "b 600-660 2/2", "c 660-720 1/1"), drawn(at("a", "09:00", 120), at("b", "10:00", 60), at("c", "11:00", 60)))
        assertEquals(listOf("a 540-780 1/3", "b 540-600 2/3", "c 570-630 3/3", "d 600-660 2/3"), drawn(at("a", "09:00", 240), at("b", "09:00", 60, 4), at("c", "09:30", 60), at("d", "10:00", 60)))
        assertEquals(emptyList<String>(), drawn(at("a", null)))
    }

    @Test fun `a very short one can be touched, also just before midnight`() {
        assertEquals(listOf("a 540-570 1/2", "b 555-585 2/2"), drawn(at("a", "09:00", 15), at("b", "09:15", 15)))
        assertEquals(listOf("a 1425-1455 1/1"), drawn(at("a", "23:45", 15)))
    }

    @Test fun `the day is drawn from what is still to do, or from now`() {
        fun hours(now: Int, vararg t: Task) = hoursDrawn(t.toList().blocks(), now)
        assertEquals(9..19, hours(18 * 60, at("a", "09:30")))
        assertEquals(18..21, hours(18 * 60 + 40, at("a", "20:00")))
        assertEquals(0..10, hours(5, at("a", "09:00")))
        assertEquals(20..24, hours(20 * 60, at("a", "23:45", 15)))
        assertEquals(23..24, hours(23 * 60 + 30, at("a", "23:40", 15)))
        assertEquals(15..16, hoursDrawn(listOf(at("a", "15:00")).blocks(), null))   // a copy of another day has no "now"
    }

    @Test fun `an empty hour is drawn small, and one with something is not`() {
        val b = listOf(at("a", "10:30", 60)).blocks()   // it touches the 10 and the 11
        assertEquals(0f, b.down(8, 8 * 60), 0.001f)
        assertEquals(EMPTY_HOUR / 2, b.down(8, 8 * 60 + 30), 0.001f)
        assertEquals(EMPTY_HOUR * 2 + 0.5f, b.down(8, 10 * 60 + 30), 0.001f)
        assertEquals(1f, b.down(8, 11 * 60 + 30) - b.down(8, 10 * 60 + 30), 0.001f)
        assertEquals(EMPTY_HOUR * 3 + 2f, b.down(8, 13 * 60), 0.001f)
    }

    @Test fun `three empty hours or more are drawn as one`() {
        val b = listOf(at("a", "07:00"), at("b", "17:00")).blocks()
        assertEquals(listOf(8..16), b.folds(7..18, null))
        assertEquals(listOf(8..11, 13..16), b.folds(7..18, 12 * 60 + 10))   // now is always in sight
        assertEquals(emptyList<IntRange>(), listOf(at("a", "07:00"), at("b", "10:00")).blocks().folds(7..11, null))   // two are not many
        assertEquals(1f + EMPTY_HOUR, b.down(7, 17 * 60, b.folds(7..18, null)), 0.001f)
    }

    @Test fun `what is written over a copy of yesterday is seen apart`() {
        val yesterday = Task("a", "Ayer", null, null, "day", "2026-12-31", null, null, null, false)
        val now = yesterday.copy(id = "waiting:1", title = "Hoy", day = "2027-01-01", waiting = true)
        assertEquals(listOf(now), listOf(yesterday, now).apart("2026-12-31", "2027-01-01"))
        assertEquals(emptyList<Task>(), listOf(yesterday, now).apart("2027-01-01", "2027-01-01"))   // today's list has it already
    }

    @Test fun `every week says which one it is`() {
        assertEquals(listOf("Hace 2 semanas", "La pasada", "Esta semana", "La próxima", "En 2 semanas"), (-2..2).map { weekName(it) })
        assertEquals("28 dic – 3 ene", shortRange(java.time.LocalDate.parse("2026-12-28")))
        assertEquals("4 – 10 ene", shortRange(java.time.LocalDate.parse("2027-01-04")))
    }

    @Test fun `an area needs a name that is not taken`() {
        val areas = listOf(Area("1", "Trabajo", "blue", "briefcase"))
        assertEquals("Ponle un nombre.", areaNameProblem("  ", areas, null))
        assertEquals("Ya tienes un área con ese nombre.", areaNameProblem(" trabajo", areas, null))
        assertEquals(null, areaNameProblem("TRABAJO", areas, "1"))
        assertEquals(false, areaIdeas(areas).any { it.name == "Trabajo" })   // only what is missing
        assertEquals(true, areaIdeas(areas).any { it.name == "Hogar" })
        assertEquals(0, areaIdeas((1..7).map { Area("$it", "Área $it", "blue", "book") }).size)   // seven are enough
    }

    // ---- history (spec 19)

    private fun done(id: String) = JSONObject().put("id", id).put("title", id).put("place", "inbox").put("done", true).put("done_on", "2026-12-28").put("done_at", "15:40").toTask()

    @Test fun `the history loses at once what is marked as not done`() {
        val list = listOf(done("a"), done("b"))
        assertEquals("15:40", list[0].doneAt)
        assertEquals(listOf("b"), list.ticked(JSONObject().put("id", "a").put("done", false)).finished().map { it.id })
        // Marked again, it is of now: it does not come back to the day it had.
        assertEquals(listOf("b"), list.ticked(JSONObject().put("id", "a").put("done", false)).ticked(JSONObject().put("id", "a").put("done", true)).finished().map { it.id })
    }

    @Test fun `and what the service says is pending again or deleted`() {
        val list = listOf(done("a"), done("b"), done("c"))
        assertEquals(listOf("c"), list.without(listOf(done("a").copy(done = false), done("b").copy(deleted = true), done("c").copy(title = "otro"))).map { it.id })
    }
}
