package app.isiteki

import org.json.JSONArray
import org.json.JSONObject

/** Where a queue keeps its text. `write` says whether it was really saved. */
interface Slot {
    fun read(key: String): String?
    fun write(key: String, value: String): Boolean
}

/** A capture the service did not accept, kept so the person can correct it. */
data class Rejected(val id: String, val title: String, val day: String?, val reason: String)

/**
 * The captures of one person that wait for the service. Nothing here
 * touches Android, so it has its own tests (CaptureQueueTest).
 *
 * - A capture is in the line only if the phone really saved it.
 * - It leaves the line only when the service answered about it.
 * - One the service rejected is not lost: it moves to "rejected".
 * - Without a known person there is no queue at all.
 */
class CaptureQueue(private val slot: Slot, userId: String) {
    val usable = userId.isNotEmpty()
    private val waitingKey = "items_$userId"
    private val rejectedKey = "rejected_$userId"

    private fun list(key: String): List<JSONObject> {
        if (!usable) return emptyList()
        val a = JSONArray(slot.read(key) ?: "[]")
        return (0 until a.length()).map { a.getJSONObject(it) }
    }

    private fun save(key: String, items: List<JSONObject>): Boolean {
        if (!usable) return false
        val a = JSONArray()
        items.forEach { a.put(it) }
        return slot.write(key, a.toString())
    }

    @Synchronized fun waiting(): List<JSONObject> = list(waitingKey)

    @Synchronized fun rejected(): List<Rejected> = list(rejectedKey).map {
        val item = it.getJSONArray("items").getJSONObject(0)
        Rejected(it.getString("request_id"), item.optString("title"), if (item.isNull("day")) null else item.optString("day"), it.optString("reason"))
    }

    /** False: it was not saved, so it is not in the line. */
    @Synchronized fun add(args: JSONObject): Boolean = save(waitingKey, list(waitingKey) + args)

    /** The service saved this one. Only this one leaves, found by its request id. */
    @Synchronized fun sent(requestId: String): Boolean =
        save(waitingKey, list(waitingKey).filter { it.getString("request_id") != requestId })

    /** The service said no. It leaves the line, so the next ones go on, and is kept with the reason. */
    @Synchronized fun reject(requestId: String, reason: String): Boolean {
        val item = list(waitingKey).firstOrNull { it.getString("request_id") == requestId } ?: return true
        val kept = JSONObject(item.toString()).put("reason", reason)
        if (!save(rejectedKey, list(rejectedKey) + kept)) return false   // not kept: it stays in the line
        return sent(requestId)
    }

    /** The person corrected or discarded a rejected one. */
    @Synchronized fun drop(requestId: String): Boolean =
        save(rejectedKey, list(rejectedKey).filter { it.getString("request_id") != requestId })
}
