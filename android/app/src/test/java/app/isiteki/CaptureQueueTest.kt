package app.isiteki

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CaptureQueueTest {
    /** A phone's storage that can be told to fail. */
    private class Memory : Slot {
        val map = HashMap<String, String>()
        var broken = false
        override fun read(key: String) = map[key]
        override fun write(key: String, value: String): Boolean { if (broken) return false; map[key] = value; return true }
    }

    private fun capture(id: String, title: String, day: String? = null): JSONObject {
        val item = JSONObject().put("title", title)
        if (day != null) item.put("day", day)
        return JSONObject().put("items", JSONArray().put(item)).put("request_id", id)
    }
    private fun ids(q: CaptureQueue) = q.waiting().map { it.getString("request_id") }

    @Test fun `what is added waits in order`() {
        val q = CaptureQueue(Memory(), "ana")
        assertTrue(q.add(capture("1", "uno")))
        assertTrue(q.add(capture("2", "dos")))
        assertEquals(listOf("1", "2"), ids(q))
    }

    @Test fun `it survives closing the app`() {
        val phone = Memory()
        CaptureQueue(phone, "ana").add(capture("1", "uno"))
        assertEquals(listOf("1"), ids(CaptureQueue(phone, "ana")))
    }

    @Test fun `if the phone cannot save it says so and nothing is added`() {
        val phone = Memory()
        val q = CaptureQueue(phone, "ana")
        q.add(capture("1", "uno"))
        phone.broken = true
        assertFalse(q.add(capture("2", "dos")))
        phone.broken = false
        assertEquals(listOf("1"), ids(q))
    }

    @Test fun `only the answered one leaves, a newer one stays`() {
        val q = CaptureQueue(Memory(), "ana")
        q.add(capture("1", "uno"))
        q.add(capture("2", "dos"))      // written while "1" was on its way
        assertTrue(q.sent("1"))
        assertEquals(listOf("2"), ids(q))
    }

    @Test fun `one with no answer is sent again with the same request id, also after closing the app`() {
        val phone = Memory()
        val q = CaptureQueue(phone, "ana")
        q.add(capture("1", "uno"))
        val firstTry = q.waiting()[0].getString("request_id")      // sent, the answer was lost: nothing is removed
        val afterReopening = CaptureQueue(phone, "ana").waiting()
        assertEquals(1, afterReopening.size)
        assertEquals(firstTry, afterReopening[0].getString("request_id"))
    }

    @Test fun `correcting is one single write, the new one in and the old one out`() {
        val phone = Memory()
        val q = CaptureQueue(phone, "ana")
        q.add(capture("1", "malo"))
        q.reject("1", "no")
        assertTrue(q.fix("1", capture("2", "bueno")))
        assertEquals(listOf("2"), ids(q))
        assertTrue(q.rejected().isEmpty())
    }

    @Test fun `if correcting cannot be saved nothing changes, no copy and no loss`() {
        val phone = Memory()
        val q = CaptureQueue(phone, "ana")
        q.add(capture("1", "malo"))
        q.reject("1", "no")
        phone.broken = true
        assertFalse(q.fix("1", capture("2", "bueno")))
        phone.broken = false
        assertTrue(ids(q).isEmpty())
        assertEquals(listOf("1"), q.rejected().map { it.id })
    }

    @Test fun `what the version before kept in two texts is still read`() {
        val phone = Memory()
        phone.map["items_ana"] = JSONArray().put(capture("1", "uno")).toString()
        phone.map["rejected_ana"] = JSONArray().put(capture("2", "dos").put("reason", "no")).toString()
        val q = CaptureQueue(phone, "ana")
        assertEquals(listOf("1"), ids(q))
        assertEquals(listOf("2"), q.rejected().map { it.id })
        assertTrue(q.add(capture("3", "tres")))
        assertEquals(listOf("1", "3"), ids(q))
        assertEquals(listOf("2"), q.rejected().map { it.id })
    }

    @Test fun `a rejected one is kept with its reason and does not block the next`() {
        val q = CaptureQueue(Memory(), "ana")
        q.add(capture("1", "muy largo", day = "2026-12-20"))
        q.add(capture("2", "dos"))
        assertTrue(q.reject("1", "El título es muy largo."))
        assertEquals(listOf("2"), ids(q))
        assertEquals(listOf(Rejected("1", "muy largo", "2026-12-20", "El título es muy largo.")), q.rejected())
    }

    @Test fun `one whose area was deleted goes on without it, in its place`() {
        val phone = Memory(); val q = CaptureQueue(phone, "ana")
        val a = capture("a", "Uno").apply { getJSONArray("items").getJSONObject(0).put("area_id", "x").put("priority", 2) }
        q.addAll(listOf(a, capture("b", "Dos")))
        assertEquals(true, q.withoutArea("a"))
        assertEquals(listOf("a", "b"), ids(q))
        val item = q.waiting()[0].getJSONArray("items").getJSONObject(0)
        assertEquals(true, item.isNull("area_id")); assertEquals(2, item.getInt("priority"))
        assertEquals(false, q.withoutArea("a"))   // refused again, it is for something else
        assertEquals(false, q.withoutArea("b"))
    }

    @Test fun `only an error about the capture itself takes it out of the line`() {
        listOf(400, 409, 413, 422).forEach { assertTrue("$it", refusesCapture(it)) }
        // The session, the permissions, a missing function or a busy service: the capture is fine and waits.
        listOf(401, 403, 404, 408, 429, 500, 503).forEach { assertFalse("$it", refusesCapture(it)) }
    }

    @Test fun `a rejected one that cannot be kept stays in the line`() {
        val phone = Memory()
        val q = CaptureQueue(phone, "ana")
        q.add(capture("1", "uno"))
        phone.broken = true
        assertFalse(q.reject("1", "no"))
        phone.broken = false
        assertEquals(listOf("1"), ids(q))
        assertTrue(q.rejected().isEmpty())
    }

    @Test fun `a corrected or discarded one leaves the rejected list`() {
        val q = CaptureQueue(Memory(), "ana")
        q.add(capture("1", "uno"))
        q.reject("1", "no")
        assertTrue(q.drop("1"))
        assertTrue(q.rejected().isEmpty())
    }

    @Test fun `each person has their own queue on the same phone`() {
        val phone = Memory()
        CaptureQueue(phone, "ana").add(capture("1", "de ana"))
        val beto = CaptureQueue(phone, "beto")
        assertTrue(beto.waiting().isEmpty())
        beto.add(capture("2", "de beto"))
        assertEquals(listOf("1"), ids(CaptureQueue(phone, "ana")))
        assertEquals(listOf("2"), ids(beto))
    }

    @Test fun `without a known person there is no queue`() {
        val phone = Memory()
        val q = CaptureQueue(phone, "")
        assertFalse(q.usable)
        assertFalse(q.add(capture("1", "uno")))
        assertTrue(q.waiting().isEmpty())
        assertTrue(phone.map.isEmpty())
    }

    @Test fun `a queue from an older version, with no owner, is never sent as someone's`() {
        val phone = Memory()
        phone.map["items"] = JSONArray().put(capture("9", "vieja")).toString()
        assertTrue(CaptureQueue(phone, "ana").waiting().isEmpty())
        assertTrue(phone.map.containsKey("items"))   // and it is not deleted either
    }

    @Test fun `a pasted list enters whole or not at all`() {
        val phone = Memory()
        val q = CaptureQueue(phone, "ana")
        assertTrue(q.addAll(listOf(capture("1", "uno"), capture("2", "dos"))))
        assertEquals(listOf("1", "2"), ids(q))
        phone.broken = true
        assertFalse(q.addAll(listOf(capture("3", "tres"), capture("4", "cuatro"))))
        phone.broken = false
        assertEquals(listOf("1", "2"), ids(q))
    }

    @Test fun `a rejected one keeps everything that was written`() {
        val q = CaptureQueue(Memory(), "ana")
        val args = capture("1", "uno", "2026-12-28")
        args.getJSONArray("items").getJSONObject(0).put("start_time", "15:00").put("priority", 1)
        q.add(args)
        q.reject("1", "no")
        assertEquals("15:00", q.rejected().single().item.getString("start_time"))
        assertEquals(1, q.rejected().single().item.getInt("priority"))
    }

    @Test fun `a rejected one is corrected whole, without an area that is gone`() {
        val q = CaptureQueue(Memory(), "ana")
        val args = capture("1", "uno", "2026-12-28")
        args.getJSONArray("items").getJSONObject(0).put("start_time", "15:00").put("duration_min", 40).put("priority", 2).put("area_id", "a1").put("rings", false)
        q.add(args)
        q.reject("1", "no")
        val area = Area("a1", "Trabajo", "blue", "briefcase")
        val t = q.rejected().single().asTask(listOf(area))
        assertEquals(listOf<Any?>("uno", "2026-12-28", "15:00", 40, 2, "a1", false), listOf(t.title, t.day, t.startTime, t.durationMin, t.priority, t.areaId, t.rings))
        assertEquals(null, q.rejected().single().asTask(emptyList()).areaId)
        q.add(capture("2", "suelta")); q.reject("2", "no")
        val bare = q.rejected().last().asTask(listOf(area))
        assertEquals(listOf<Any?>("inbox", null, null, null, 4, null, false), listOf(bare.place, bare.day, bare.startTime, bare.durationMin, bare.priority, bare.areaId, bare.rings))
    }
}

private fun CaptureQueue.add(args: org.json.JSONObject) = addAll(listOf(args))
