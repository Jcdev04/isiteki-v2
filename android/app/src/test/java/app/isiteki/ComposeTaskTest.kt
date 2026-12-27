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
        assertNull(c("Pan", Picked(noDay = true), "2026-12-27").day)
    }

    @Test fun `an hour alone is for the next time it comes`() {
        assertEquals("2026-12-27", c("Cita 3pm").day)
        assertEquals("2026-12-28", c("Cita 9am").day)
        assertEquals("2026-12-28", c("Cita 9am", standing = "2026-12-27").day)
        assertEquals("2026-12-31", c("Cita 9am", standing = "2026-12-31").day)
        assertEquals("2026-12-27", c("Cita 3pm", Picked(noDay = true), "2026-12-27").day)   // an hour needs a day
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

    @Test fun `the rest`() {
        val t = c("Leer 15:00 p2", Picked(priority = 1, areaId = "w"))
        assertEquals(NewTask("Leer", "2026-12-27", "15:00", null, 1, "w"), t)
        assertEquals(4, c("Leer").priority)
    }
}
