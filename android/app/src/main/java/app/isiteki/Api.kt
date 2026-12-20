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

/** No connection, or the service did not answer. */
class Offline(cause: Throwable) : IOException(cause)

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

    private fun saveSession(json: JSONObject) {
        prefs.edit()
            .putString("access", json.getString("access_token"))
            .putString("refresh", json.getString("refresh_token"))
            .putLong("expires", System.currentTimeMillis() + json.optLong("expires_in", 3600) * 1000)
            .putString("email", json.optJSONObject("user")?.optString("email") ?: email)
            .apply()
    }

    fun signOut() = prefs.edit().clear().apply()

    /** Google gives an id token; the service turns it into a session. */
    suspend fun signInWithGoogle(idToken: String) =
        saveSession(post("/auth/v1/token?grant_type=id_token", JSONObject().put("provider", "google").put("id_token", idToken), null))

    /** Only for the local test accounts (debug builds). */
    suspend fun signInLocal(email: String, password: String) =
        saveSession(post("/auth/v1/token?grant_type=password", JSONObject().put("email", email).put("password", password), null))

    private suspend fun token(): String {
        val expires = prefs.getLong("expires", 0)
        if (System.currentTimeMillis() < expires - 60_000) return prefs.getString("access", "")!!
        val refresh = prefs.getString("refresh", null) ?: throw SignedOut()
        try {
            saveSession(post("/auth/v1/token?grant_type=refresh_token", JSONObject().put("refresh_token", refresh), null))
        } catch (e: HttpError) {
            signOut()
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

    private class HttpError(val status: Int, body: String) : IOException("HTTP $status $body")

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
            val status = try { conn.responseCode } catch (e: IOException) { throw Offline(e) }
            val text = (if (status < 400) conn.inputStream else conn.errorStream)?.bufferedReader()?.use { it.readText() } ?: ""
            if (status >= 400) throw HttpError(status, text.take(200))
            text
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
