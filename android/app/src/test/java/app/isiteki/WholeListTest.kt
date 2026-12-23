package app.isiteki

import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class WholeListTest {
    private fun page(ids: IntRange, total: Int, next: Int?) = JSONObject()
        .put("items", JSONArray(ids.map { JSONObject().put("id", "t$it") })).put("total", total)
        .put("next_cursor", next?.toString() ?: JSONObject.NULL)
    private fun ids(o: JSONObject) = o.getJSONArray("items").objects().map { it.getString("id") }

    @Test fun `a list of more than one page comes whole and in order`() = runBlocking {
        val asked = mutableListOf<String?>()
        val all = wholeList { c -> asked += c; when (c) { null -> page(1..50, 120, 50); "50" -> page(51..100, 120, 100); else -> page(101..120, 120, null) } }
        assertEquals((1..120).map { "t$it" }, ids(all))
        assertEquals(listOf(null, "50", "100"), asked)
    }

    @Test fun `one page is asked once, also when empty`() = runBlocking {
        var times = 0
        assertEquals(emptyList<String>(), ids(wholeList { times++; page(IntRange.EMPTY, 0, null) }))
        assertEquals(1, times)
    }

    @Test fun `if one leaves between two pages it is asked again and none is missing`() = runBlocking {
        var asked = 0
        // First time: t1 leaves after the first page, so t5 slips into the part already read.
        val all = wholeList { c -> asked++; when (asked) { 1 -> page(1..4, 6, 4); 2 -> page(6..6, 5, null); else -> if (c == null) page(2..5, 5, 4) else page(6..6, 5, null) } }
        assertEquals((2..6).map { "t$it" }, ids(all))
        assertEquals(4, asked)
    }

    @Test fun `a list that never stays still is not asked for ever`() = runBlocking {
        var asked = 0
        wholeList { asked++; page(1..1, 9, null) }
        assertEquals(3, asked)
    }

    @Test fun `a task that moved between two pages is not repeated`() = runBlocking {
        assertEquals((1..6).map { "t$it" }, ids(wholeList { c -> if (c == null) page(1..4, 6, 4) else page(4..6, 6, null) }))
    }
}