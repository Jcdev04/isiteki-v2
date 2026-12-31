package app.isiteki

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class AlarmTimesTest {
    private fun at(h: Int, m: Int, day: Int = 19) = LocalDateTime.of(2026, 12, day, h, m)

    @Test fun `before the hour it rings today`() = assertEquals(at(21, 30), AlarmTimes.next(at(10, 0), 21, 30))
    @Test fun `at the hour itself it rings tomorrow`() = assertEquals(at(21, 30, 20), AlarmTimes.next(at(21, 30), 21, 30))
    @Test fun `after the hour it rings tomorrow`() = assertEquals(at(21, 30, 20), AlarmTimes.next(at(23, 59), 21, 30))
    @Test fun `the last day of the year rolls over`() =
        assertEquals(LocalDateTime.of(2027, 1, 1, 21, 30), AlarmTimes.next(LocalDateTime.of(2026, 12, 31, 22, 0), 21, 30))

    @Test fun `asked for later, it rings again in 30 minutes`() = assertEquals(at(22, 0), AlarmTimes.repeat(at(21, 30)))
    @Test fun `asked for the next morning, on a screen left open, it does not ring`() {
        assertEquals(at(22, 10), AlarmTimes.later(at(21, 40), "2026-12-20"))
        assertNull(AlarmTimes.later(at(7, 0, 20), "2026-12-20"))
        assertNull(AlarmTimes.later(at(23, 20), "2026-12-20"))
    }
    @Test fun `the last repeat is exactly at 11 30 pm`() = assertEquals(at(23, 30), AlarmTimes.repeat(at(23, 0)))
    @Test fun `no repeat past 11 30 pm`() = assertNull(AlarmTimes.repeat(at(23, 1)))
    @Test fun `no repeat across midnight`() = assertNull(AlarmTimes.repeat(at(23, 45)))

    @Test fun `seconds do not take away the last repeat`() =
        assertEquals(at(23, 30), AlarmTimes.repeat(LocalDateTime.of(2026, 12, 19, 23, 0, 1)))

    private val today = java.time.LocalDate.of(2026, 12, 19)
    @Test fun `without connection the day is tomorrow by the service's date`() =
        assertEquals("2026-12-20", AlarmTimes.withoutConnection(today, null, false).first)
    @Test fun `without connection it stays silent if that day was confirmed`() =
        assertTrue(AlarmTimes.withoutConnection(today, "2026-12-20", true).second)
    @Test fun `without connection it rings if the last thing known is of another day`() =
        assertFalse(AlarmTimes.withoutConnection(today, "2026-12-19", true).second)
    @Test fun `without connection it rings if nothing is known`() =
        assertFalse(AlarmTimes.withoutConnection(today, null, false).second)

    @Test fun `off at the hour and on again the same day it was missed`() = assertTrue(AlarmTimes.missed(at(21, 30), at(21, 45), 21, 30))
    @Test fun `on again before the hour nothing was missed`() = assertFalse(AlarmTimes.missed(at(21, 30), at(21, 0), 21, 30))
    @Test fun `on again the next day it is too late to ring`() = assertFalse(AlarmTimes.missed(at(21, 30), at(0, 5, 20), 21, 30))
    @Test fun `off for more than a day it still rings the night it comes back`() = assertTrue(AlarmTimes.missed(at(21, 30), at(22, 0, 20), 21, 30))

    @Test fun `snooze is offered early`() = assertTrue(AlarmTimes.canSnooze(at(21, 30)))
    @Test fun `snooze is not offered from 11 30 pm`() = assertFalse(AlarmTimes.canSnooze(at(23, 30)))
}
