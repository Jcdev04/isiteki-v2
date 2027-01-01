package app.isiteki

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupTest {
    private fun need(id: String, ok: Boolean) = Setup.Need(id, id, emptyList(), emptyList(), ok)

    @Test fun `asks by itself only for what is missing and was not left for later`() {
        assertTrue(Setup.asks(listOf(need("notices", true), need("full", false)), emptySet()))
        assertFalse(Setup.asks(listOf(need("notices", true), need("full", true)), emptySet()))
        assertFalse(Setup.asks(listOf(need("full", false)), setOf("full")))
        // Another one that goes missing afterwards is asked for.
        assertTrue(Setup.asks(listOf(need("notices", false), need("full", false)), setOf("full")))
    }
}
