package app.isiteki

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * No connection, or the service did not answer. `sent` tells whether the
 * request may have reached the service (the answer was lost) or never left.
 */
class Offline(cause: Throwable, val sent: Boolean = false) : IOException(cause)

/** The session ended and could not be renewed. */
class SignedOut : IOException("signed out")

/**
 * Talks to the service. The app has no rules of its own: every action is
 * one call to `isiteki(op, args)`, the same rules Claude uses.
 */
class Api(context: Context) {
    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    private val base = BuildConfig.SUPABASE_URL
    private val anon = BuildConfig.SUPABASE_ANON_KEY

    val signedIn: Boolean get() = prefs.getString("refresh", null) != null
    val email: String get() = prefs.getString("email", "") ?: ""
    val userId: String get() = prefs.getString("user_id", "") ?: ""

    // Grows each time someone signs out. An answer that started before is
    // from the previous person and is thrown away.
    @Volatile private var generation = 0

    private fun saveSession(json: JSONObject, startedIn: Int) {
        if (startedIn != generation) throw SignedOut()
        prefs.edit()
            .putString("user_id", json.optJSONObject("user")?.optString("id") ?: userId)
            .putString("access", json.getString("access_token"))
            .putString("refresh", json.getString("refresh_token"))
            .putLong("expires", System.currentTimeMillis() + json.optLong("expires_in", 3600) * 1000)
            .putString("email", json.optJSONObject("user")?.optString("email") ?: email)
            .apply()
    }

    fun signOut() {
        generation++
        prefs.edit().clear().apply()
    }

    /** Google gives an id token; the service turns it into a session. */
    suspend fun signInWithGoogle(idToken: String) =
        generation.let { g -> saveSession(post("/auth/v1/token?grant_type=id_token", JSONObject().put("provider", "google").put("id_token", idToken), null), g) }

    /** Email and password. The app itself never offers it: only the debug build does, for local test accounts. */
    suspend fun signInWithPassword(email: String, password: String) =
        generation.let { g -> saveSession(post("/auth/v1/token?grant_type=password", JSONObject().put("email", email).put("password", password), null), g) }

    private suspend fun token(): String {
        val expires = prefs.getLong("expires", 0)
        if (System.currentTimeMillis() < expires - 60_000) return prefs.getString("access", "")!!
        val refresh = prefs.getString("refresh", null) ?: throw SignedOut()
        val g = generation
        try {
            saveSession(post("/auth/v1/token?grant_type=refresh_token", JSONObject().put("refresh_token", refresh), null), g)
        } catch (e: HttpError) {
            // Only a clear "no" from the service ends the session. A passing
            // failure (the service is down, a bad gateway) does not.
            if (e.status !in 400..499 || e.status == 429) throw Offline(e)
            if (g == generation) signOut()
            throw SignedOut()
        }
        return prefs.getString("access", "")!!
    }

    /** One operation of the service. Writes get a request id so a retry never repeats them. */
    suspend fun call(op: String, args: JSONObject = JSONObject(), write: Boolean = false): JSONObject {
        if (write && !args.has("request_id")) args.put("request_id", UUID.randomUUID().toString())
        return post("/rest/v1/rpc/isiteki", JSONObject().put("op", op).put("args", args), token())
    }

    suspend fun newKey(): String = postRaw("/rest/v1/rpc/isiteki_new_key", JSONObject(), token()).trim('"')

    val connectorUrl: String get() = "$base/functions/v1/mcp"

    private suspend fun post(path: String, body: JSONObject, bearer: String?): JSONObject =
        JSONObject(postRaw(path, body, bearer))

    // The body is not kept: it may carry personal data and would end up in logs.
    private class HttpError(val status: Int) : IOException("HTTP $status")

    private suspend fun postRaw(path: String, body: JSONObject, bearer: String?): String = withContext(Dispatchers.IO) {
        val conn = try {
            (URL(base + path).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("apikey", anon)
                setRequestProperty("Authorization", "Bearer ${bearer ?: anon}")
                outputStream.use { it.write(body.toString().toByteArray()) }
            }
        } catch (e: IOException) {
            throw Offline(e)
        }
        try {
            // From here the request left: if the answer is lost, the service may have done it.
            val status = try { conn.responseCode } catch (e: IOException) { throw Offline(e, sent = true) }
            if (status >= 400) throw HttpError(status)
            try { conn.inputStream.bufferedReader().use { it.readText() } } catch (e: IOException) { throw Offline(e, sent = true) }
        } finally {
            conn.disconnect()
        }
    }
}

// ---------------------------------------------------------------- data

data class Task(
    val id: String, val title: String, val area: String?, val areaId: String?,
    val place: String, val day: String?, val startTime: String?, val durationMin: Int?,
    val position: Int?, val done: Boolean, val group: Int = 0,
)

data class Area(val id: String, val name: String, val color: String, val icon: String, val isWork: Boolean)

fun JSONObject.str(name: String): String? = if (isNull(name)) null else getString(name)

fun JSONObject.toTask() = Task(
    id = getString("id"), title = getString("title"), area = str("area"), areaId = str("area_id"),
    place = getString("place"), day = str("day"), startTime = str("start_time"),
    durationMin = if (isNull("duration_min")) null else getInt("duration_min"),
    position = if (isNull("position")) null else getInt("position"),
    done = optBoolean("done"), group = optInt("group"),
)

fun JSONArray?.tasks(): List<Task> = if (this == null) emptyList() else (0 until length()).map { getJSONObject(it).toTask() }

fun JSONArray?.objects(): List<JSONObject> = if (this == null) emptyList() else (0 until length()).map { getJSONObject(it) }
