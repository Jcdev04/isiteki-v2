package app.isiteki

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The pomodoro by the clock: what it says must not depend on when somebody looks. */
class FocusRulesTest {
    private val min = FocusRules.MIN
    private val f = FocusRules.start("a", "t", "Demo", 0, 25, 5)

    @Test fun `25 of work, 5 of rest, and then it waits`() {
        assertEquals("25:00", FocusRules.face(FocusRules.left(f, 0)))
        assertEquals("0:01", FocusRules.face(FocusRules.left(f, 25 * min - 1)))
        val rest = FocusRules.at(f, 25 * min)
        assertEquals(listOf(Phase.Rest, 5, 30 * min, 1500), listOf(rest.phase, rest.phaseMin, rest.endsAt, rest.workedSec))
        val ready = FocusRules.at(rest, 30 * min)
        assertEquals(Phase.Ready to 1500, ready.phase to FocusRules.worked(ready, 40 * min))
    }
    @Test fun `looked at late or step by step, it is the same`() =
        assertEquals(FocusRules.at(FocusRules.at(FocusRules.at(f, 25 * min), 27 * min), 31 * min), FocusRules.at(f, 31 * min))
    @Test fun `nobody comes back, it wakes once more and then closes, with only what was worked`() {
        val ready = FocusRules.at(f, 30 * min)
        assertEquals(33 * min, FocusRules.wake(ready, 30 * min))
        assertEquals(60 * min, FocusRules.wake(ready, 33 * min))
        val over = FocusRules.at(f, 60 * min)
        assertEquals(true to 1500, over.ended to over.workedSec)
        assertNull(FocusRules.wake(over, 60 * min))
    }
    @Test fun `a pause stops the clock, and does not count`() {
        val p = FocusRules.pause(f, 10 * min)
        assertEquals(15 * min, FocusRules.left(p, 90 * min))
        assertEquals(p, FocusRules.at(p, 90 * min))
        assertEquals(600, FocusRules.worked(p, 90 * min))
        assertNull(FocusRules.wake(p, 90 * min))
        val on = FocusRules.resume(p, 90 * min)
        assertEquals(105 * min, on.endsAt)
        assertEquals(p, FocusRules.pause(p, 95 * min))   // touched twice
        assertEquals(on, FocusRules.resume(on, 95 * min))
    }
    @Test fun `the next part, also without finishing the rest, and every fourth rests longer`() {
        var s = f; var t = 0L
        repeat(3) { t = s.endsAt!!; s = FocusRules.next(FocusRules.at(s, t), t) }
        assertEquals(4, s.round)
        assertEquals(15, FocusRules.at(s, s.endsAt!!).phaseMin)
        assertEquals(f, FocusRules.next(f, min))   // working already
    }
    @Test fun `the small one asks whether to go on, and goes on with a whole one`() {
        val s = FocusRules.at(FocusRules.start("a", "t", "Demo", 0, 25, 5, FocusRules.SMALL), 5 * min)
        assertEquals(Phase.Ready to 300, s.phase to s.workedSec)
        assertEquals(25, FocusRules.next(s, 6 * min).phaseMin)
        assertEquals(true to false, s.justBegun to FocusRules.at(f, 31 * min).justBegun)   // after a rest it is not a beginning
    }
    @Test fun `a countdown goes in one go, and at the end it asks`() {
        val c = FocusRules.timer("a", "t", "Entrenar", 0, 60)
        assertEquals(listOf(true, "Cuenta regresiva", 60 * min), listOf(c.timer, FocusRules.word(c), FocusRules.left(c, 0)))
        val over = FocusRules.at(c, 60 * min)
        assertEquals(listOf(Phase.Ready, 3600, false, "Terminó el tiempo"), listOf(over.phase, over.workedSec, over.justBegun, FocusRules.word(over)))
        val more = FocusRules.next(over, 62 * min)
        assertEquals(listOf(Phase.Work, 10, 72 * min), listOf(more.phase, more.phaseMin, more.endsAt))
        assertEquals(Phase.Ready to 4200, FocusRules.at(more, 72 * min).let { it.phase to it.workedSec })   // and asks again, without resting
        assertEquals(180, FocusRules.timer("a", "t", "Viaje", 0, 600).phaseMin)   // the longest the service takes
        assertEquals(c, c.toJson().toFocus())
    }
    @Test fun `an older app rests after a countdown, and here it is the same end`() {
        val over = FocusRules.at(FocusRules.timer("a", "t", "Entrenar", 0, 60), 60 * min)
        val old = over.copy(phase = Phase.Rest, phaseMin = 1, endsAt = 61 * min)   // as version 0.4.0 leaves it in the service
        assertEquals(over, old.toJson().toFocus())
        val rest = FocusRules.at(f, 25 * min)
        assertEquals(rest, rest.toJson().toFocus())   // a real rest stays a rest
    }
    @Test fun `no pomodoro is taken for a countdown`() = listOf(25 to 5, 50 to 10, 15 to 3).forEach { (w, r) -> assertEquals(false, FocusRules.start("a", "t", "Demo", 0, w, r).timer) }
    @Test fun `left halfway, it keeps what was worked`() {
        assertEquals(720, FocusRules.finish(f, 12 * min).workedSec)
        assertEquals(1500, FocusRules.finish(FocusRules.at(f, 27 * min), 27 * min).workedSec)
    }
    @Test fun `every change raises its number, and it survives being kept`() {
        val all = listOf(f, FocusRules.pause(f, min), FocusRules.resume(FocusRules.pause(f, min), 2 * min), FocusRules.at(f, 31 * min), FocusRules.finish(f, min))
        assertEquals(listOf(0, 1, 2, 2, 1), all.map { it.revision })
        all.forEach { assertEquals(it, it.toJson().toFocus()) }
        assertTrue(all.all { (it.endsAt == null) != (it.leftSec == null) })   // what the service asks for
    }
    @Test fun `a phone whose clock went back never shows more than the part`() =
        assertEquals(25 * min, FocusRules.left(f, -60 * min))
    @Test fun `another device paused the same moment first, and it is seen as different`() {
        val here = FocusRules.pause(f, 10 * min)
        assertTrue(FocusRules.same(here, here.toJson().toFocus().copy(title = "renamed")))
        assertEquals(false, FocusRules.same(here, FocusRules.pause(f, 12 * min)))
    }
    @Test fun `only really working on a task its alarm is not needed`() {
        assertTrue(FocusRules.workingOn(f, "t", 10 * min))
        assertEquals(false, FocusRules.workingOn(f, "other", 10 * min))
        assertEquals(false, FocusRules.workingOn(FocusRules.pause(f, 10 * min), "t", 11 * min))
        assertEquals(false, FocusRules.workingOn(f, "t", 31 * min))
        assertEquals(false, FocusRules.workingOn(f, "t", 27 * min))   // resting: it has to sound
    }
}

/** Hard on the act, never on the person. */
class PhrasesTest {
    @Test fun `no phrase says what the person is, nor throws the past at them`() {
        val no = listOf("eres", "nunca", "siempre", "fallaste", "fracas", "inútil", "vago", "flojo", "culpa", "vergüenza", "otra vez")
        Moment.entries.flatMap { it.hard + it.soft }.forEach { p -> no.forEach { assertTrue("$p: $it", Regex("\\b$it").find(p.lowercase()) == null) }; assertTrue(p, p.length <= 70) }
    }
    @Test fun `the same seed says the same, and who wants none gets none`() {
        assertEquals(Phrases.pick(Moment.Stop, Voice.Duro, 7), Phrases.pick(Moment.Stop, Voice.Duro, 7))
        assertTrue(Phrases.pick(Moment.Stop, Voice.Suave, -3) in Moment.Stop.soft)
        assertNull(Phrases.pick(Moment.Stop, Voice.Nada, 7))
    }
}
