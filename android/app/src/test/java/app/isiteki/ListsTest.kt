package app.isiteki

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
        assertEquals("Empieza por una", goalTitle(0, 4, 0))
        assertEquals("Vas por la primera", goalTitle(0, 4, 300))
        assertEquals("Tu meta de hoy: 3 · 5 min de enfoque", goalDetail(0, 4, 300))
        assertEquals(listOf("Ya va 1. Faltan 2", "Ya van 2. Falta 1", "¡Meta cumplida!", "¡Meta cumplida!"), listOf(1, 2, 3, 5).map { goalTitle(it, 4, 0) })
        // Two of two: nothing is missing.
        assertEquals("Listo por hoy", goalTitle(2, 0, 0))
        assertEquals("2 hechas · 50 min de enfoque", goalDetail(2, 0, 3000))
        assertEquals("5 hechas", goalDetail(5, 1, 0))
        assertEquals(null, goalDetail(2, 1, 0))
    }

    @Test fun `the days of the streak are told by what was done`() {
        assertEquals("Planificaron 5 de los últimos 7 días", plannedDays(5, 7, true))
        assertEquals("Planificaste los últimos 7 días", plannedDays(7, 7, false))
        assertEquals("Mañana puede ser el primero", plannedDays(0, 7, true))
        assertEquals("Planificaron el último día", plannedDays(1, 1, true))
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
        assertEquals(true, t.hourOver("2026-12-31", 0))
        assertEquals(false, t.hourOver("2026-12-29", 23 * 60))
        assertEquals(false, t.copy(done = true).hourOver("2026-12-31", 0))
        assertEquals(false, t.copy(startTime = null).hourOver("2026-12-31", 0))
    }

    @Test fun `the task being changed does not get in its own way`() {
        val t = Task("a", "Reunión", null, null, "day", "2026-12-30", "15:00", 90, null, false)
        assertEquals(listOf(900 until 990), listOf(t).taken("2026-12-30"))
        assertEquals(emptyList<IntRange>(), listOf(t).taken("2026-12-30", "a"))
        assertEquals(emptyList<IntRange>(), listOf(t, t.copy(id = "b", done = true)).taken("2026-12-31"))
    }
}
