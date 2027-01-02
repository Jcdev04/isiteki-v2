package app.isiteki

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.withLock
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
 * The person who asked is no longer the one signed in. What was asked is
 * dropped in silence: its answer belongs to nobody on this screen.
 */
class Stale : java.util.concurrent.CancellationException("another session")

/**
 * Talks to the service. The app has no rules of its own: every action is
 * one call to `isiteki(op, args)`, the same rules Claude uses.
 */
class Api private constructor(context: Context) {
    companion object {
        @Volatile private var one: Api? = null
        /** One for the whole app. The screens and the alarm share it, so there is one single idea of who is signed in. */
        fun get(context: Context): Api = one ?: synchronized(this) { one ?: Api(context.applicationContext).also { one = it } }
    }

    private val app = context.applicationContext
    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    private val base = BuildConfig.SUPABASE_URL
    private val anon = BuildConfig.SUPABASE_ANON_KEY

    val signedIn: Boolean get() = prefs.getString("refresh", null) != null
    val email: String get() = prefs.getString("email", "") ?: ""
    /** Whose session this is. A session saved by an older version did not keep it: then it is read from the token itself. */
    val userId: String get() {
        val saved = prefs.getString("user_id", "") ?: ""
        if (saved.isNotEmpty()) return saved
        val access = prefs.getString("access", null) ?: return ""
        return runCatching {
            val body = android.util.Base64.decode(access.split(".")[1], android.util.Base64.URL_SAFE or android.util.Base64.NO_PADDING)
            JSONObject(String(body)).getString("sub")
        }.getOrDefault("")
    }

    // Grows each time someone signs out. An answer that started before is
    // from the previous person and is thrown away.
    @Volatile private var generation = 0
    private val lock = Any()
    private val refreshing = kotlinx.coroutines.sync.Mutex()

    /** Which session is open now. Whoever starts something notes it, and checks it again before using the answer. */
    val session: Int get() = generation

    // Checking the session and saving are one single step: credentials of
    // someone who already left can never be written back.
    private fun saveSession(json: JSONObject, startedIn: Int) = synchronized(lock) {
        if (startedIn != generation) throw Stale()
        prefs.edit()
            .putString("user_id", json.optJSONObject("user")?.optString("id") ?: userId)
            .putString("access", json.getString("access_token"))
            .putString("refresh", json.getString("refresh_token"))
            .putLong("expires", System.currentTimeMillis() + json.optLong("expires_in", 3600) * 1000)
            .putString("email", json.optJSONObject("user")?.optString("email") ?: email)
            .commit()
        Unit
    }

    fun signOut() {
        synchronized(lock) {
            generation++
            // If the disk refuses, memory is still cleared: nobody stays signed in on this screen.
            if (!prefs.edit().clear().commit()) prefs.edit().clear().apply()
        }
    }

    /** Closing what is left of a session that ended, in one step with nobody coming in meanwhile. */
    fun ifSignedOut(close: () -> Unit) = synchronized(lock) { if (!signedIn) close() }

    /** Google gives an id token; the service turns it into a session. */
    suspend fun signInWithGoogle(idToken: String) =
        generation.let { g -> saveSession(post("/auth/v1/token?grant_type=id_token", JSONObject().put("provider", "google").put("id_token", idToken), null), g) }

    /** Email and password. The app itself never offers it: only the debug build does, for local test accounts. */
    suspend fun signInWithPassword(email: String, password: String) =
        generation.let { g -> saveSession(post("/auth/v1/token?grant_type=password", JSONObject().put("email", email).put("password", password), null), g) }

    /** The token of session `g`, renewed if needed. One renewal at a time. Never the token of another session. */
    private suspend fun token(g: Int): String = refreshing.withLock {
        val (access, refresh) = synchronized(lock) {
            if (g != generation) throw Stale()
            val fresh = System.currentTimeMillis() < prefs.getLong("expires", 0) - 60_000
            (if (fresh) prefs.getString("access", null) else null) to prefs.getString("refresh", null)
        }
        if (access != null) return@withLock access
        if (refresh == null) throw SignedOut()
        try {
            saveSession(post("/auth/v1/token?grant_type=refresh_token", JSONObject().put("refresh_token", refresh), null), g)
        } catch (e: HttpError) {
            // Only a clear "no" from the service ends the session. A passing
            // failure (the service is down, a bad gateway) arrives as Offline.
            synchronized(lock) { if (g != generation) throw Stale() }
            if (e.status !in setOf(400, 401, 403)) throw Offline(e)
            signOut()
            // Whoever asked, and even if nobody waits for the answer any more: that person's alarms, notices and screen are closed.
            android.os.Handler(android.os.Looper.getMainLooper()).post { PlanAlarm.sessionEnded(app) }
            throw SignedOut()
        }
        synchronized(lock) {
            if (g != generation) throw Stale()
            prefs.getString("access", "")!!
        }
    }

    /** One operation of the service. Writes get a request id so a retry never repeats them. */
    suspend fun call(op: String, args: JSONObject = JSONObject(), write: Boolean = false): JSONObject {
        val g = generation
        if (write && !args.has("request_id")) args.put("request_id", UUID.randomUUID().toString())
        val body = JSONObject().put("op", op).put("args", args)
        val answer = renewingOnce(g) { post("/rest/v1/rpc/isiteki", body, it) }
        if (g != generation) throw Stale()   // the person changed while it travelled
        return answer
    }

    /**
     * For an alarm that is about to ring: the phone gives it about 10 seconds,
     * and a bad connection can take longer. Null: no answer in time.
     */
    fun askQuickly(seconds: Long = 6, ask: suspend () -> JSONObject): JSONObject? {
        val answer = java.util.concurrent.CompletableFuture<JSONObject?>()
        kotlin.concurrent.thread {
            try { answer.complete(kotlinx.coroutines.runBlocking { ask() }) } catch (e: Throwable) { answer.completeExceptionally(e) }
        }
        return try {
            answer.get(seconds, java.util.concurrent.TimeUnit.SECONDS)
        } catch (e: java.util.concurrent.TimeoutException) {
            android.util.Log.w("isiteki", "no answer in $seconds s")
            null
        } catch (e: java.util.concurrent.ExecutionException) {
            when (val why = e.cause) { is SignedOut -> throw why; is java.util.concurrent.CancellationException -> throw why
                else -> { android.util.Log.w("isiteki", "no answer: ${why?.javaClass?.simpleName}"); null } }
        }
    }

    suspend fun newKey(): String {
        val g = generation
        val key = renewingOnce(g) { postRaw("/rest/v1/rpc/isiteki_new_key", JSONObject(), it) }.trim('"')
        if (g != generation) throw Stale()
        return key
    }

    /**
     * The phone may think a token is still good when the service does not
     * (the phone slept, its clock moved). A 401 means the service did not
     * even look at the request: renew the session once and ask again. If the
     * renewal is refused, the session is over (SignedOut).
     */
    private suspend fun <R> renewingOnce(g: Int, send: suspend (String) -> R): R =
        try {
            send(token(g))
        } catch (e: HttpError) {
            if (e.status != 401) throw e
            synchronized(lock) {
                if (g != generation) throw Stale()
                prefs.edit().putLong("expires", 0).commit()
            }
            send(token(g))
        }

    val connectorUrl: String get() = "$base/functions/v1/mcp"

    private suspend fun post(path: String, body: JSONObject, bearer: String?): JSONObject {
        val text = postRaw(path, body, bearer)
        // Half an answer is no answer: the service may have done it, we do not know.
        return try { JSONObject(text) } catch (e: org.json.JSONException) { throw Offline(e, sent = true) }
    }

    // The body is not kept: it may carry personal data and would end up in logs.
    class HttpError(val status: Int) : IOException("HTTP $status")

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
            // The service is down or busy: the same as a lost answer, never "it said no".
            if (status >= 500 || status == 429) throw Offline(IOException("HTTP $status"), sent = true)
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
    val position: Int?, val done: Boolean, val group: Int = 0, val rings: Boolean = false,
    val priority: Int = 4, val deleted: Boolean = false,
    /** Written in this phone and still not sent: it is seen, but cannot be changed yet. */
    val waiting: Boolean = false,
    /** One of the plan of its day, also once it is done. */
    val chosen: Boolean = false,
    /** The day and the hour it was finished, by the clock of the person. Only in the history. */
    val doneOn: String? = null, val doneAt: String? = null,
)

data class Area(val id: String, val name: String, val color: String, val icon: String)

fun JSONObject.str(name: String): String? = if (isNull(name)) null else getString(name)

fun JSONObject.toTask() = Task(
    id = getString("id"), title = getString("title"), area = str("area"), areaId = str("area_id"),
    place = getString("place"), day = str("day"), startTime = str("start_time"),
    durationMin = if (isNull("duration_min")) null else getInt("duration_min"),
    position = if (isNull("position")) null else getInt("position"),
    done = optBoolean("done"), group = optInt("group"), rings = optBoolean("rings"),
    priority = optInt("priority", 4),   // a service or a kept copy from before priorities: the usual one
    deleted = optBoolean("deleted"), chosen = optBoolean("chosen"), doneOn = str("done_on"), doneAt = str("done_at"),
)

fun JSONArray?.tasks(): List<Task> = if (this == null) emptyList() else (0 until length()).map { getJSONObject(it).toTask() }

/**
 * Asks for a list page by page and gives it back as one answer. If something
 * changes between two pages a task may come twice, and is kept once, or be
 * skipped: then the list is asked for again from the start, up to three times.
 */
suspend fun wholeList(page: suspend (cursor: String?) -> JSONObject): JSONObject {
    repeat(2) { val (list, still) = pagesOf(page); if (still) return list }
    return pagesOf(page).first
}

/** The list, and whether it had the same total from the first page to the last. */
private suspend fun pagesOf(page: suspend (cursor: String?) -> JSONObject): Pair<JSONObject, Boolean> {
    var still = true
    val first = page(null)
    val items = LinkedHashMap<String, JSONObject>()
    var answer = first
    while (true) {
        answer.optJSONArray("items").objects().forEach { items.putIfAbsent(it.getString("id"), it) }
        val next = if (answer.has("next_cursor")) answer.str("next_cursor") else null
        if (next == null) break
        answer = page(next)
        if (answer.optInt("total") != first.optInt("total")) still = false
    }
    if (items.size != first.optInt("total")) still = false
    return first.put("items", JSONArray(items.values.toList())) to still
}

fun JSONArray?.objects(): List<JSONObject> = if (this == null) emptyList() else (0 until length()).map { getJSONObject(it) }
