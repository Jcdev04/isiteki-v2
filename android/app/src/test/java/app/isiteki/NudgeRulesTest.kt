package app.isiteki

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class NudgeRulesTest {
    private val pending = Evening(confirmed = false, hasPartner = true, partnerConfirmed = false, noted = 2, least = 3, streak = 5)
    private fun title(which: Nudge, e: Evening) = NudgeRules.words(which, e)?.title

    @Test fun `says how many are missing`() {
        assertEquals("¿Qué harás mañana?", title(Nudge.First, pending.copy(noted = 0)))
        assertEquals("Te faltan 2 tareas para mañana", title(Nudge.First, pending.copy(noted = 1)))
        assertEquals("Te falta 1 tarea para mañana", title(Nudge.Second, pending))
        assertEquals("Mañana ya tiene sus tareas", title(Nudge.Second, pending.copy(noted = 7)))
    }

    @Test fun `a streak of nothing is not mentioned`() {
        assertTrue(NudgeRules.words(Nudge.First, pending)!!.text.endsWith("Van 5 días de racha."))
        assertTrue(NudgeRules.words(Nudge.First, pending.copy(streak = 1))!!.text.endsWith("Van 1 día de racha."))
        assertFalse("racha" in NudgeRules.words(Nudge.First, pending.copy(streak = 0))!!.text)
    }

    @Test fun `the last life is said, only with a streak to lose`() {
        assertTrue(NudgeRules.words(Nudge.Second, pending.copy(lastLife = true))!!.text.endsWith("Van 5 días de racha. Es la última vida."))
        assertFalse("vida" in NudgeRules.words(Nudge.Second, pending)!!.text)
        assertFalse("vida" in NudgeRules.words(Nudge.Second, pending.copy(streak = 0, lastLife = true))!!.text)
    }

    @Test fun `confirmed, nothing asks for the plan`() {
        assertNull(title(Nudge.First, pending.copy(confirmed = true)))
        assertNull(title(Nudge.Second, pending.copy(confirmed = true)))
    }

    @Test fun `the one of the partner comes only when they are the one missing`() {
        assertEquals("Ya cumpliste. Falta tu compañero.", title(Nudge.Partner, pending.copy(confirmed = true)))
        assertNull(title(Nudge.Partner, pending))
        assertNull(title(Nudge.Partner, pending.copy(confirmed = true, partnerConfirmed = true)))
        assertNull(title(Nudge.Partner, pending.copy(confirmed = true, hasPartner = false)))
    }

    @Test fun `late or of another day it says nothing`() {
        val due = LocalDateTime.parse("2026-12-30T20:00")
        assertTrue(NudgeRules.stillGood(due, due.plusMinutes(5)))
        assertFalse(NudgeRules.stillGood(due, due.plusMinutes(90)))
        assertFalse(NudgeRules.stillGood(due, due.minusMinutes(1)))
        assertFalse(NudgeRules.stillGood(LocalDateTime.parse("2026-12-30T23:50"), LocalDateTime.parse("2026-12-31T00:05")))
    }

    @Test fun `one that nobody heard is said once, if it still helps`() {
        val now = LocalDateTime.parse("2026-12-30T20:10")
        assertTrue(NudgeRules.owed("2026-12-30T20:00", null, now))
        assertTrue(NudgeRules.owed("2026-12-30T20:00", "2026-12-29T20:00", now))
        assertFalse(NudgeRules.owed("2026-12-30T20:00", "2026-12-30T20:00", now))   // already said
        assertFalse(NudgeRules.owed("2026-12-30T18:00", null, now))
        assertFalse(NudgeRules.owed("2026-12-31T18:00", null, now))
        assertFalse(NudgeRules.owed(null, null, now))
    }

    @Test fun `from the hour of the alarm on, only the alarm asks`() {
        assertTrue(NudgeRules.useful(Nudge.Second, 20 * 60, 21 * 60 + 30))
        assertFalse(NudgeRules.useful(Nudge.Second, 20 * 60, 20 * 60))
        assertTrue(NudgeRules.useful(Nudge.Partner, 21 * 60, 20 * 60))
    }
}
