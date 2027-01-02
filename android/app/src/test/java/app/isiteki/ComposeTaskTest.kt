package app.isiteki

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ComposeTaskTest {
    private val today = LocalDate.of(2026, 12, 27)
    private val noon = 12 * 60
    private fun c(text: String, picked: Picked = Picked(), standing: String? = null) =
        compose(parseQuick(text, today), picked, standing, today, noon)

    @Test fun `the screen gives the date, the text wins, the button wins over both`() {
        assertNull(c("Pan").day)
        assertEquals("2026-12-27", c("Pan", standing = "2026-12-27").day)
        assertEquals("2026-12-28", c("Pan mañana", standing = "2026-12-27").day)
        assertEquals("2026-12-31", c("Pan mañana", Picked(day = "2026-12-31"), "2026-12-27").day)
        assertNull(c("Pan", Picked(gone = setOf(Mark.Day)), "2026-12-27").day)
    }

    @Test fun `an hour alone is for the next time it comes`() {
        assertEquals("2026-12-27", c("Cita 3pm").day)
        assertEquals("2026-12-28", c("Cita 9am").day)
        assertEquals("2026-12-28", c("Cita 9am", standing = "2026-12-27").day)
        assertEquals("2026-12-31", c("Cita 9am", standing = "2026-12-31").day)
        assertEquals("2026-12-27", c("Cita 3pm", Picked(gone = setOf(Mark.Day)), "2026-12-27").day)   // an hour needs a day
        assertEquals("2026-12-27", c("Cita hoy 9am").day)   // said so: today, even if it passed
    }

    @Test fun `a stretch never goes past midnight`() {
        assertEquals(60, c("Leer 10pm 1h").durationMin)
        assertEquals(30, c("Leer 11:30pm 2h").durationMin)
        assertEquals(15, c("Leer 11:40pm").durationMin)
        assertNull(c("Leer 3pm").durationMin)   // the service puts the usual hour
        assertEquals(45, c("Leer 45min").durationMin)
        assertNull(c("Leer 45min").day)
    }

    @Test fun `editing keeps what nobody touched`() {
        val was = Task("a", "Pan", null, "w", "day", "2026-12-20", "15:00", 45, null, false, priority = 2)
        fun e(text: String, picked: Picked = Picked()) = compose(parseQuick(text, today), picked, null, today, noon, was)
        assertEquals(NewTask("Pan", "2026-12-20", "15:00", 45, 2, "w"), e("Pan"))
        assertEquals(NewTask("Leche", "2026-12-28", "15:00", 45, 1, "w"), e("Leche mañana p1"))
        assertEquals(NewTask("Pan", "2026-12-20", null, 45, 2, "w"), e("Pan", Picked(gone = setOf(Mark.Time))))
        assertEquals(NewTask("Pan", null, null, 45, 4, null), e("Pan", Picked(gone = setOf(Mark.Time, Mark.Day, Mark.Priority, Mark.Area))))
        assertEquals("16:00", e("Pan", Picked(time = 16 * 60, gone = setOf(Mark.Time))).startTime)   // taken away, then put again
    }

    @Test fun `the title of a task that exists is only its title`() {
        val title = "Preparar mañana la reunión del viernes p1"
        val off = allOff(title, today, emptyList())
        assertEquals(title, parseQuick(title, today, emptyList(), off).title)
        assertEquals(15 * 60, parseQuick("$title 3pm", today, emptyList(), off).time)
        assertEquals(emptySet<String>(), allOff("Pan", today, emptyList()))
    }

    @Test fun `the day that came with the hour goes away with it`() {
        val w = Writing()
        w.picked = w.withHour(725, "2026-12-27")
        w.remove(Mark.Time, emptyList())
        assertNull(w.picked.day)
        w.picked = w.withHour(725, "2026-12-27")
        w.picked = w.withHour(540, null)
        assertEquals(540 to null, w.picked.time to w.picked.day)
        w.picked = w.withHour(725, "2026-12-27")
        w.withDay("2026-12-27")   // now it was chosen
        w.remove(Mark.Time, emptyList())
        assertEquals("2026-12-27", w.picked.day)
        w.picked = w.withHour(725, "2026-12-27")   // chosen before the hour: the same
        w.picked = w.withHour(730, "2026-12-27")
        w.remove(Mark.Time, emptyList())
        assertEquals("2026-12-27", w.picked.day)
    }

    @Test fun `the rest`() {
        val t = c("Leer 15:00 p2", Picked(priority = 1, areaId = "w"))
        assertEquals(NewTask("Leer", "2026-12-27", "15:00", null, 1, "w"), t)
        assertEquals(4, c("Leer").priority)
    }
}
