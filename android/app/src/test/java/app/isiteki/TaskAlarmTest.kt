package app.isiteki

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

/** Which alarms stay in the phone after each change, and when they ring. */
class TaskAlarmTest {
    private val lima = ZoneId.of("America/Lima")
    private fun at(h: Int, m: Int, day: Int = 22) = LocalDateTime.of(2026, 12, day, h, m).atZone(lima).toInstant().toEpochMilli()
    private fun task(id: String, start: String?, day: String? = "2026-12-22", title: String = id) =
        Task(id, title, null, null, "day", day, start, 60, null, false, rings = true)
    private fun ring(id: String, start: String, at: Long, unanswered: Int = 0) = TaskRing(id, id, "2026-12-22", start, at, unanswered)

    @Test fun `a new one rings at its hour, in the zone of the service`() =
        assertEquals(listOf(ring("a", "15:00", at(15, 0))), TaskAlarmRules.merge(emptyList(), listOf(task("a", "15:00")), lima, at(10, 0)))
    @Test fun `an hour that already passed does not ring`() =
        assertEquals(0L, TaskAlarmRules.merge(emptyList(), listOf(task("a", "09:00")), lima, at(10, 0)).single().at)
    @Test fun `noted by Claude for an hour that passed while the phone was not looking rings now, not hours later`() {
        fun late(start: String) = TaskAlarmRules.merge(emptyList(), listOf(task("a", start)), lima, at(15, 5), TaskAlarmRules.LATE).single().at
        assertEquals(at(15, 5), late("15:00"))
        assertEquals(0L, late("14:30"))
        val seen = ring("a", "15:00", 0)
        assertEquals(listOf(seen), TaskAlarmRules.merge(listOf(seen), listOf(task("a", "15:00")), lima, at(15, 5), TaskAlarmRules.LATE))
    }
    @Test fun `completed, deleted or without alarm goes`() =
        assertEquals(listOf("b"), TaskAlarmRules.merge(listOf(ring("a", "15:00", at(15, 0)), ring("b", "16:00", at(16, 0))), listOf(task("b", "16:00")), lima, at(10, 0)).map { it.id })
    @Test fun `moved of hour or of day rings at the new one`() {
        val kept = listOf(ring("a", "15:00", at(15, 0)))
        assertEquals(at(17, 0), TaskAlarmRules.merge(kept, listOf(task("a", "17:00")), lima, at(10, 0)).single().at)
        assertEquals(at(15, 0, 24), TaskAlarmRules.merge(kept, listOf(task("a", "15:00", "2026-12-24")), lima, at(10, 0)).single().at)
    }
    @Test fun `opening the app does not lose the ten minutes, nor rings again what was answered`() {
        val waiting = ring("a", "15:00", at(15, 10), 1)
        assertEquals(listOf(waiting), TaskAlarmRules.merge(listOf(waiting), listOf(task("a", "15:00")), lima, at(15, 5)))
        val over = ring("a", "15:00", 0, 6)
        assertEquals(listOf(over), TaskAlarmRules.merge(listOf(over), listOf(task("a", "15:00")), lima, at(16, 5)))
    }
    @Test fun `a changed title is the one that rings`() =
        assertEquals("Banco nuevo", TaskAlarmRules.merge(listOf(ring("a", "15:00", at(15, 0))), listOf(task("a", "15:00", title = "Banco nuevo")), lima, at(10, 0)).single().title)
    @Test fun `not answered, it comes back every 10 minutes and then stops`() {
        var r = ring("a", "15:00", at(15, 0)); val rings = mutableListOf<Long>()
        while (r.at > 0) { rings += r.at; r = TaskAlarmRules.rang(r, r.at, lima) }
        assertEquals((0..2).map { at(15, 0) + it * 600_000L }, rings)
    }
    @Test fun `ten minutes more starts the count again`() =
        assertEquals(ring("a", "15:00", at(15, 40), 0), TaskAlarmRules.snoozed(ring("a", "15:00", at(15, 30), 4), at(15, 30), lima))
    @Test fun `understood, it is quiet for good, and reading the service again does not wake it`() {
        val r = TaskAlarmRules.answered(ring("a", "15:00", at(15, 10), 1))
        assertEquals(ring("a", "15:00", 0), r)
        assertEquals(listOf(r), TaskAlarmRules.merge(listOf(r), listOf(task("a", "15:00")), lima, at(15, 1), TaskAlarmRules.LATE))
    }
    @Test fun `it never comes back on the next day`() {
        assertEquals(0L, TaskAlarmRules.rang(ring("a", "23:50", at(23, 50)), at(23, 55), lima).at)
        assertEquals(0L, TaskAlarmRules.snoozed(ring("a", "23:50", 0), at(23, 50), lima).at)
    }
    @Test fun `a change saved here moves only its own alarm`() {
        val kept = listOf(ring("a", "15:00", at(15, 0)), ring("b", "16:00", at(16, 10), 1))
        assertEquals(listOf(kept[1], ring("a", "17:00", at(17, 0))), TaskAlarmRules.changed(kept, setOf("a"), listOf(task("a", "17:00")), lima, at(10, 0)))
        assertEquals(listOf(kept[1]), TaskAlarmRules.changed(kept, setOf("a"), emptyList(), lima, at(10, 0)))
    }
    @Test fun `an hour already past, put here, stays silent also when the service is read after`() {
        val put = TaskAlarmRules.changed(emptyList(), setOf("a"), listOf(task("a", "09:55")), lima, at(10, 0))
        assertEquals(0L, put.single().at)
        assertEquals(0L, TaskAlarmRules.merge(put, listOf(task("a", "09:55")), lima, at(10, 1), TaskAlarmRules.LATE).single().at)
    }
    @Test fun `one ring is taken one time, and only at its hour`() {
        val r = ring("a", "15:00", at(15, 0))
        assertEquals(false, TaskAlarmRules.due(r, at(14, 59)))
        assertEquals(true, TaskAlarmRules.due(r, at(15, 0)))
        assertEquals(false, TaskAlarmRules.due(TaskAlarmRules.rang(r, at(15, 0), lima), at(15, 0)))
        assertEquals(false, TaskAlarmRules.due(ring("a", "15:00", 0), at(15, 0)))
    }
    @Test fun `taken but never shown, it comes back in a minute, and the count does not move`() {
        val last = ring("a", "15:00", at(15, 50), 5)
        val taken = TaskAlarmRules.taken(last, at(15, 50))
        assertEquals(ring("a", "15:00", at(15, 51), 5), taken)
        assertEquals(false, TaskAlarmRules.due(taken, at(15, 50)))
        assertEquals(true, TaskAlarmRules.due(taken, at(15, 51)))
        assertEquals(listOf(taken), TaskAlarmRules.merge(listOf(taken), listOf(task("a", "15:00")), lima, at(15, 50), TaskAlarmRules.LATE))
    }
    @Test fun `it looks every 15 minutes by day and every hour at night, without passing 6 am`() {
        fun wait(h: Int, m: Int) = TaskAlarmRules.wait(java.time.LocalTime.of(h, m)) / 60_000
        assertEquals(listOf(15L, 15L, 55L, 5L, 60L, 60L, 60L, 30L, 15L), listOf(wait(6, 0), wait(22, 59), wait(23, 0), wait(23, 50), wait(23, 55), wait(0, 0), wait(5, 0), wait(5, 30), wait(5, 55)))
    }

    @Test fun `done here and not sent yet, the service naming it does not bring it back`() {
        val named = TaskAlarmRules.expected(listOf(task("a", "15:00"), task("b", "16:00")), emptyList(), setOf("a"))
        assertEquals(listOf("b"), TaskAlarmRules.merge(emptyList(), named, lima, at(14, 45), TaskAlarmRules.LATE).map { it.id })
    }
    @Test fun `written without connection it rings, and a reading that does not know it leaves it`() {
        val w = TaskAlarmRules.WAITING + "r1"
        val kept = TaskAlarmRules.merge(emptyList(), listOf(task(w, "15:00")), lima, at(14, 0))
        assertEquals(at(15, 0), kept.single().at)
        val named = TaskAlarmRules.expected(listOf(task("b", "16:00")), listOf(task(w, "15:00")), emptySet())
        assertEquals(setOf("b", w), TaskAlarmRules.merge(kept, named, lima, at(14, 15), TaskAlarmRules.LATE).map { it.id }.toSet())
    }
    @Test fun `saved by the service with its answer lost, it rings one single time`() {
        val w = task(TaskAlarmRules.WAITING + "1", "15:00", title = "Dentista")
        val real = task("real", "15:00", title = "Dentista")
        val kept = TaskAlarmRules.merge(emptyList(), listOf(w), lima, at(10, 0))
        // The next reading brings it with its real id, while it still waits here.
        val read = TaskAlarmRules.merge(TaskAlarmRules.known(kept, listOf(w), listOf(real)), TaskAlarmRules.expected(listOf(real), listOf(w), emptySet()), lima, at(10, 5))
        assertEquals(listOf("real"), read.map { it.id })
        // And what still waits does not put it back.
        assertEquals(emptyList<Task>(), TaskAlarmRules.unknown(read, listOf(w)))
        // One that was already answered stays answered.
        val answered = TaskAlarmRules.known(kept.map { TaskAlarmRules.answered(it) }, listOf(w), listOf(real))
        assertEquals(listOf("real" to 0L), answered.map { it.id to it.at })
        // Another hour is another task.
        assertEquals(2, TaskAlarmRules.expected(listOf(task("other", "16:00", title = "Dentista")), listOf(w), emptySet()).size)
    }
    @Test fun `once sent it goes on where it was, one single time`() {
        val w = TaskAlarmRules.WAITING + "r1"
        val answered = ring(w, "15:00", 0)
        val renamed = TaskAlarmRules.renamed(listOf(answered), w, "a")
        assertEquals(listOf("a" to 0L), renamed.map { it.id to it.at })
        assertEquals(0L, TaskAlarmRules.merge(renamed, listOf(task("a", "15:00", title = w)), lima, at(15, 5), TaskAlarmRules.LATE).single().at)
        assertEquals(1, TaskAlarmRules.renamed(listOf(answered, ring("a", "15:00", 5)), w, "a").size)
    }
    @Test fun `at night the phone looks every hour, and what passed meanwhile still rings`() {
        val now = at(23, 58)
        assertEquals(now, TaskAlarmRules.merge(emptyList(), listOf(task("a", "23:10")), lima, now, TaskAlarmRules.late(java.time.LocalTime.of(23, 58))).single().at)
        assertEquals(TaskAlarmRules.LATE, TaskAlarmRules.late(java.time.LocalTime.of(15, 0)))
    }
}
