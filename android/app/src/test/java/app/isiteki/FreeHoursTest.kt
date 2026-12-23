package app.isiteki

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The hours "¿Cuándo?" offers: only free stretches where the whole duration fits. */
class FreeHoursTest {
    private fun task(start: String, minutes: Int?) =
        Task("t$start", "tarea", null, null, "day", "2026-12-26", start, minutes, null, false)

    private fun at(h: Int, m: Int = 0) = h * 60 + m

    @Test fun anEmptyDayOffersMorningAndAfternoon() {
        val slots = freeSlots(emptyList(), 0)
        assertEquals(listOf(at(9), at(15)), suggestedHours(slots, 60, at(9)))
    }

    @Test fun todayStartsFromNow() {
        // 10:46 → from 11:00; 3:00 pm is taken until 4:30 pm.
        val slots = freeSlots(listOf(task("15:00", 90)), at(11))
        assertEquals(listOf(at(11), at(16, 30)), suggestedHours(slots, 60, at(11)))
    }

    @Test fun twoMorningGapsStillLeaveTheAfternoon() {
        // Busy 10–11 and 12–3 pm: 9:00 and 11:00 are free, but the second choice is 3:00 pm.
        val slots = freeSlots(listOf(task("10:00", 60), task("12:00", 180)), at(9))
        assertEquals(listOf(at(9), at(15)), suggestedHours(slots, 60, at(9)))
    }

    @Test fun withNoAfternoonTheNextFreeOne() {
        // From 4:00 pm: 4:00 and then the next free stretch after the 5–6 pm task.
        val slots = freeSlots(listOf(task("17:00", 60)), at(16))
        assertEquals(listOf(at(16), at(18)), suggestedHours(slots, 60, at(16)))
    }

    @Test fun aGapTooShortIsSkipped() {
        // Free 10:00–10:30 only fits half an hour: two hours go after 11:00.
        val busy = listOf(task("09:00", 60), task("10:30", 30))
        val slots = freeSlots(busy, at(9))
        assertEquals(at(11), firstFit(slots, 120, at(9)))
        assertEquals(at(10), firstFit(slots, 30, at(9)))
    }

    @Test fun withoutDurationATaskCountsOneHour() {
        val slots = freeSlots(listOf(task("09:00", null)), at(9))
        assertEquals(at(10), firstFit(slots, 30, at(9)))
    }

    @Test fun nothingPastMidnight() {
        val slots = freeSlots(listOf(task("21:00", 120)), at(21))
        assertEquals(at(23), firstFit(slots, 60, at(21)))
        assertNull(firstFit(slots, 90, at(21)))
        assertEquals(emptyList<Int>(), suggestedHours(slots, 90, at(21)))
    }

    @Test fun overlappingTasksDoNotOpenAFalseGap() {
        // 9:00–11:00 and 10:00–10:30: the second ends inside the first.
        val slots = freeSlots(listOf(task("09:00", 120), task("10:00", 30)), at(9))
        assertEquals(at(11), firstFit(slots, 30, at(9)))
    }
}
