package app.isiteki

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class HabitRulesTest {
    private val today = LocalDate.parse("2027-01-02")   // a Saturday
    private fun h(id: String, did: Did? = null) = Habit(id, id, "star", "blue", false, "x", "", did)
    private fun setup(days: Set<Int> = (1..7).toSet(), active: Boolean = true, remind: String = "soft", at: String? = "20:00", starts: String? = null) = HabitSetup(h("a"), days, active, remind, at, starts)

    @Test fun `a part is worth half`() {
        val list = listOf(h("a", Did.Full), h("b", Did.Full), h("c", Did.Half), h("d"), h("e"), h("f"))
        assertEquals(42, percent(list.counted("2027-01-02").share))
        assertEquals(50, percent(list.map { if (it.id == "c") it.copy(did = Did.Full) else it }.counted("2027-01-02").share))
        assertEquals(64, percent((List(4) { h("$it", Did.Full) } + h("x", Did.Half) + h("y") + h("z")).counted("x").share))   // the screen of Jesús
        assertEquals(0, percent(emptyList<Habit>().counted("x").share))
    }

    @Test fun `the last word of each day is the one that waits`() {
        val line = listOf<JSONObject>().marked(markOf("a", "2027-01-02", Did.Full, "1")).marked(markOf("b", "2027-01-02", Did.Half, "2")).marked(markOf("a", "2027-01-02", null, "3")).marked(markOf("a", "2027-01-01", Did.Full, "4"))
        assertEquals(listOf("2", "3", "4"), line.map { it.getString("request_id") })
        assertEquals(listOf(null, Did.Half, Did.Full), listOf(h("a", Did.Full), h("b"), h("c", Did.Full)).with(line, "2027-01-02").map { it.did })
        assertEquals(Did.Full, listOf(h("a")).with(line, "2027-01-01")[0].did)
    }

    @Test fun `yesterday can be marked until noon`() {
        assertEquals(listOf(true, true, false, false, false), listOf("2027-01-02" to 1400, "2027-01-01" to 20, "2027-01-01" to 720, "2026-12-31" to 20, "2027-01-03" to 20).map { (d, m) -> canMark(d, today, m) })
    }

    @Test fun `the average is of the days that are over`() {
        val days = listOf(HabitDay("2026-12-01", 2, 2, 0), HabitDay("2026-12-27", 2, 2, 0), HabitDay("2026-12-31", 2, 0, 0), HabitDay("2027-01-01", 4, 1, 2), HabitDay("2027-01-02", 2, 2, 0))
        assertEquals(50 to 3, days.average(today, 7, today))   // 100, 0 and 50; not today, nor the one of a month ago
        assertEquals(null, days.average(LocalDate.parse("2026-11-20"), 30, today))
        assertEquals(listOf("2026-12-27", "2026-12-31", "2027-01-01", "2027-01-02"), days.drawn(today, 7, today).map { it.day })
        assertEquals("2027-01-01", days.map { if (it.day == "2027-01-02") it.copy(full = 0) else it }.drawn(today, 7, today).last().day)   // nothing done yet: not drawn
        assertEquals(1, days.drawn(today, 30, today).count { it.day < "2026-12-28" })
    }

    @Test fun `one line, and how many are left out`() {
        assertEquals(listOf(0, 1, 6, 6, 6, 6), listOf(0, 1, 6, 7, 8, 20).map { circlesShown(it, 7) })
        assertEquals(listOf(5, 5, 5), listOf(6, 7, 20).map { circlesShown(it, 6) }.let { listOf(circlesShown(5, 6), it[1], it[2]) })
        assertEquals(6, circlesShown(6, 6))
        assertEquals(6, circlesShown(7, 12))   // a wide screen does not fill itself with circles
        assertEquals(2, circlesShown(6, 3))
    }

    @Test fun `a day that began without connection`() {
        val all = listOf(setup(), setup(days = setOf(1)), setup(active = false), setup(starts = "2027-01-03"))
        val habits = Habits("2027-01-01", listOf(h("a", Did.Full)), emptyList(), null, all)
        assertEquals(Did.Full, habits.askedOn("2027-01-01")[0].did)
        assertEquals(listOf<Did?>(null), habits.askedOn("2027-01-02").map { it.did })   // the same one, and not done yet
        assertEquals(2, habits.askedOn("2027-01-03").size)
    }

    @Test fun `when its notice sounds`() {
        val now = LocalDateTime.parse("2027-01-02T19:00:00")
        assertEquals("2027-01-02T20:00", setup().nextNotice(now, false).toString())
        assertEquals("2027-01-03T20:00", setup().nextNotice(now, true).toString())
        assertEquals("2027-01-03T20:00", setup().nextNotice(now.plusHours(1), false).toString())
        assertEquals("2027-01-04T20:00", setup(days = setOf(1)).nextNotice(now, false).toString())
        assertEquals("2027-01-03T20:00", setup(starts = "2027-01-03").nextNotice(now, false).toString())
        assertEquals(listOf(null, null, null), listOf(setup(active = false), setup(remind = "none"), setup(at = null)).map { it.nextNotice(now, false) })
    }

    @Test fun `the days in few words`() {
        assertEquals(listOf("Todos los días", "Lun a vie", "Fines de semana", "Lun, Mié"), listOf((1..7).toSet(), (1..5).toSet(), setOf(6, 7), setOf(3, 1)).map(::daysText))
    }

    @Test fun `an icon by any of its words, or an emoji`() {
        assertEquals("moon", iconsFor("dormir").first().key)
        assertEquals("language", iconsFor("Ingles").first().key)
        assertEquals(HABIT_ICONS.size, iconsFor(" ").size)
        assertEquals(emptyList<HabitIcon>(), iconsFor("zzz"))
        assertEquals("🎤", emojiIn(" 🎤 cantar"))
        assertEquals(listOf(null, null, null), listOf("leer", "", "5").map(::emojiIn))
        assertEquals(listOf(true, true, false), listOf("🎤", "☀️", "moon").map(::isEmoji))
        assertEquals(HABIT_ICONS.size, HABIT_ICONS.map { it.key }.toSet().size)
    }

    @Test fun `what the service says is read whole`() {
        val o = JSONObject("""{"today":[{"id":"a","name":"Plan","icon":"calendar","color":"blue","kind":"plan","goal":"x","minimum":"","mark":"full"}],"days":[{"day":"2027-01-02","of":1,"full":1,"half":0,"pct":100}],"first_day":null,
            "all":[{"id":"a","name":"Plan","icon":"calendar","color":"blue","kind":"plan","goal":"x","minimum":"","days":[1,7],"active":true,"remind":"none","remind_at":null,"starts":null}]}""").toHabits("2027-01-02")
        assertEquals(Habit("a", "Plan", "calendar", "blue", true, "x", "", Did.Full), o.today[0])
        assertEquals(setOf(1, 7), o.all[0].days)
        assertEquals(null, o.all[0].remindAt)
        assertEquals(1f, o.days[0].share)
    }
}
