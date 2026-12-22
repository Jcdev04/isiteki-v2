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
        assertEquals((0..5).map { at(15, 0) + it * 600_000L }, rings)
    }
    @Test fun `ten minutes more starts the count again`() =
        assertEquals(ring("a", "15:00", at(15, 40), 0), TaskAlarmRules.snoozed(ring("a", "15:00", at(15, 30), 4), at(15, 30), lima))
    @Test fun `it never comes back on the next day`() {
        assertEquals(0L, TaskAlarmRules.rang(ring("a", "23:50", at(23, 50)), at(23, 55), lima).at)
        assertEquals(0L, TaskAlarmRules.snoozed(ring("a", "23:50", 0), at(23, 50), lima).at)
    }
}