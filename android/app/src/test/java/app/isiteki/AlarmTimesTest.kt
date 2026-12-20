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

    @Test fun `not answered rings again in 30 minutes`() = assertEquals(at(22, 0), AlarmTimes.repeat(at(21, 30)))
    @Test fun `the last repeat is exactly at 11 30 pm`() = assertEquals(at(23, 30), AlarmTimes.repeat(at(23, 0)))
    @Test fun `no repeat past 11 30 pm`() = assertNull(AlarmTimes.repeat(at(23, 1)))
    @Test fun `no repeat across midnight`() = assertNull(AlarmTimes.repeat(at(23, 45)))

    @Test fun `snooze is offered early`() = assertTrue(AlarmTimes.canSnooze(at(21, 30)))
    @Test fun `snooze is not offered from 11 30 pm`() = assertFalse(AlarmTimes.canSnooze(at(23, 30)))
}
