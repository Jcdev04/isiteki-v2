package app.isiteki

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MorningRulesTest {
    private fun chosen(rings: Boolean) = """{"id":"a","title":"Secreta","place":"day","day":"2027-01-05","position":1,"rings":$rings}"""

    /** What `home` answers, only with what the morning looks at. */
    private fun home(confirmed: Boolean = true, rest: Boolean = false, chosen: String = chosen(false), began: Boolean = false,
                     night: String = "cumplida", partner: Boolean = true, streak: Int = 18) = JSONObject("""{"today":"2027-01-05",
        "summary":{"today_plan":{"confirmation":{"confirmed":$confirmed,"rest":$rest},"chosen":[$chosen],"began":$began},
                   "streak":{"streak":$streak,"has_partner":$partner,"partner_name":"Julio","days":[{"day":"2027-01-06","status":"pendiente"},{"day":"2027-01-05","status":"$night"}]}}}""")

    private fun rings(h: JSONObject) = MorningRules.rings(MorningRules.dawn(h))
    private fun prize(h: JSONObject) = MorningRules.prize(MorningRules.dawn(h))

    @Test fun `it rings on a day with its plan, and says the prize of last night`() {
        assertTrue(rings(home()))
        assertEquals("Anoche los dos cumplieron. ¡18 días juntos!", prize(home()))
        assertEquals("Anoche los dos cumplieron. ¡Primer día juntos!", prize(home(streak = 1)))
        assertEquals("Anoche dejaste listo tu día. ¡18 días seguidos!", prize(home(partner = false)))
        assertEquals("Tu plan de hoy está listo. ¿Empezamos?", MorningRules.words(MorningRules.dawn(home())))
    }

    @Test fun `it keeps quiet when there is nothing to call for`() {
        assertFalse("rest", rings(home(rest = true, chosen = "")))
        assertFalse("the day already began", rings(home(began = true)))
        assertFalse("every chosen one rings by itself", rings(home(chosen = chosen(true))))
        assertTrue("one of them does not", rings(home(chosen = chosen(true) + "," + chosen(false))))
    }

    @Test fun `a night that was missing is not a prize, and nobody is pointed at`() {
        assertNull(prize(home(night = "salvada")))
        assertNull(prize(home(night = "reiniciada", streak = 0)))
        assertTrue(rings(home(confirmed = false, chosen = "", night = "salvada")))
        assertEquals("Una tarea basta para arrancar. ¿Empezamos?", MorningRules.words(MorningRules.dawn(home(confirmed = false, chosen = ""))))
    }

    @Test fun `without an answer it rings all the same, and promises nothing`() {
        assertTrue(MorningRules.rings(null))
        assertNull(MorningRules.prize(null))
        assertEquals("Una tarea basta para arrancar. ¿Empezamos?", MorningRules.words(null))
    }

    @Test fun `never a name nor a task, it is read over the lock`() {
        val d = MorningRules.dawn(home())
        val said = MorningRules.prize(d) + MorningRules.words(d)
        assertFalse("Julio" in said || "Secreta" in said)
    }
}
