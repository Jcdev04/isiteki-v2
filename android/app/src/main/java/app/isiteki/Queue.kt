package app.isiteki

import org.json.JSONArray
import org.json.JSONObject

/**
 * The service answered with an HTTP error to a capture. True: it is this
 * capture it cannot take (bad data, too big, a conflict), and sending it again
 * would fail forever. Any other error is about the service or the session, so
 * the capture waits.
 */
fun refusesCapture(status: Int) = status == 400 || status == 409 || status == 413 || status == 422

/** Where a queue keeps its text. `write` says whether it was really saved. */
interface Slot {
    fun read(key: String): String?
    fun write(key: String, value: String): Boolean
}

/** A capture the service did not accept, kept so the person can correct it. */
data class Rejected(val id: String, val title: String, val day: String?, val reason: String) {
    /** All that was written (hour, priority...), so correcting the text loses nothing. */
    var item: JSONObject = JSONObject(); internal set

    /** As it was written, to correct it whole. An area that is no longer there is left out: it would be refused again, and nothing on screen would say why. */
    fun asTask(areas: List<Area>) = Task(id, title, null, item.str("area_id")?.takeIf { a -> areas.any { it.id == a } }, if (day == null) "inbox" else "day", day, item.str("start_time"),
        if (item.isNull("duration_min")) null else item.optInt("duration_min"), null, false, rings = !item.isNull("start_time") && item.optBoolean("rings", true), priority = item.optInt("priority", 4))
}

/**
 * The captures of one person that wait for the service. Nothing here
 * touches Android, so it has its own tests (CaptureQueueTest).
 *
 * - A capture is in the line only if the phone really saved it.
 * - It leaves the line only when the service answered about it.
 * - One the service rejected is not lost: it moves to "rejected".
 * - Without a known person there is no queue at all.
 * - Everything is one single text, so every change is one single write:
 *   it either happened whole or did not happen.
 */
class CaptureQueue(private val slot: Slot, val owner: String) {
    val usable = owner.isNotEmpty()
    private val key = "queue_$owner"

    private class Both(val waiting: List<JSONObject>, val rejected: List<JSONObject>)

    private fun array(text: String?): List<JSONObject> {
        val a = JSONArray(text ?: "[]")
        return (0 until a.length()).map { a.getJSONObject(it) }
    }

    private fun read(): Both {
        if (!usable) return Both(emptyList(), emptyList())
        val text = slot.read(key)
        // A version before this one kept two texts. They are read until the first write.
            ?: return Both(array(slot.read("items_$owner")), array(slot.read("rejected_$owner")))
        val o = JSONObject(text)
        return Both(array(o.getJSONArray("waiting").toString()), array(o.getJSONArray("rejected").toString()))
    }

    private fun write(waiting: List<JSONObject>, rejected: List<JSONObject>): Boolean {
        if (!usable) return false
        val w = JSONArray(); waiting.forEach { w.put(it) }
        val r = JSONArray(); rejected.forEach { r.put(it) }
        return slot.write(key, JSONObject().put("waiting", w).put("rejected", r).toString())
    }

    private fun JSONObject.id() = getString("request_id")

    @Synchronized fun waiting(): List<JSONObject> = read().waiting

    @Synchronized fun rejected(): List<Rejected> = read().rejected.map {
        val item = it.getJSONArray("items").getJSONObject(0)
        Rejected(it.id(), item.optString("title"), if (item.isNull("day")) null else item.optString("day"), it.optString("reason")).apply { this.item = item }
    }

    /** All or none: a list pasted whole is never kept by halves. False: nothing was saved, so nothing is in the line. */
    @Synchronized fun addAll(all: List<JSONObject>): Boolean = read().let { write(it.waiting + all, it.rejected) }

    /** The service saved this one. Only this one leaves, found by its request id. */
    @Synchronized fun sent(requestId: String): Boolean = read().let { write(it.waiting.filter { w -> w.id() != requestId }, it.rejected) }

    /** Its area was deleted meanwhile: the task goes on without it. Same request id: the refusal is not remembered. False: it had none. */
    @Synchronized fun withoutArea(requestId: String): Boolean {
        val now = read()
        if (now.waiting.none { it.id() == requestId && !it.getJSONArray("items").getJSONObject(0).isNull("area_id") }) return false
        return write(now.waiting.map { w -> if (w.id() != requestId) w else JSONObject(w.toString()).apply { getJSONArray("items").getJSONObject(0).remove("area_id") } }, now.rejected)
    }

    /** The service said no. It leaves the line, so the next ones go on, and is kept with the reason. */
    @Synchronized fun reject(requestId: String, reason: String): Boolean {
        val now = read()
        val item = now.waiting.firstOrNull { it.id() == requestId } ?: return true
        return write(now.waiting.filter { it.id() != requestId }, now.rejected + JSONObject(item.toString()).put("reason", reason))
    }

    /** The person corrected a rejected one: the new text enters the line and the old one leaves, both or neither. */
    @Synchronized fun fix(requestId: String, args: JSONObject): Boolean =
        read().let { write(it.waiting + args, it.rejected.filter { r -> r.id() != requestId }) }

    /** The person discarded a rejected one. */
    @Synchronized fun drop(requestId: String): Boolean = read().let { write(it.waiting, it.rejected.filter { r -> r.id() != requestId }) }
}
