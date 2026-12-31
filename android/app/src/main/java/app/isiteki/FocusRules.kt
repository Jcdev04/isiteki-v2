package app.isiteki

import org.json.JSONObject

enum class Phase { Work, Rest, Ready }

/**
 * One focus session as every device sees it. It says when its part ends, not
 * how much is left: the clock does the counting, with the app open or closed.
 * `endsAt`: the end of this part; in Ready, when it began to wait. Null while
 * paused, and then `leftSec` has what was left.
 */
data class Focus(
    val id: String, val taskId: String?, val title: String, val startedAt: Long,
    val phase: Phase, val round: Int, val phaseMin: Int, val workMin: Int, val restMin: Int,
    val endsAt: Long?, val leftSec: Int? = null, val workedSec: Int = 0, val revision: Int = 0, val ended: Boolean = false,
) {
    val paused get() = leftSec != null
    /** One stretch of time counted down, without parts nor rests: "Entrenar, 60 min". */
    val timer get() = restMin == FocusRules.NO_REST
    /** Waiting after the small start, not after a rest: no whole part was worked yet. */
    val justBegun get() = !timer && phase == Phase.Ready && workedSec < workMin * 60
}

/** The pomodoro. Pure rules with their own tests (FocusRulesTest): nothing here touches Android nor looks at the clock. */
object FocusRules {
    const val MIN = 60_000L
    /** To begin when there is no will to: after it, the person decides. */
    const val SMALL = 5
    /** The service asks for a rest of at least 1, and no pomodoro has one so short: 1 says there is none. */
    const val NO_REST = 1
    /** What the service takes, and what "un rato más" adds. */
    const val LONGEST = 180
    const val MORE = 10
    /** Every fourth part rests three times as long. */
    const val LONG_EVERY = 4
    /** Nobody came back: once more, and later the session closes by itself. */
    const val NUDGE = 3 * MIN
    const val GIVE_UP = 30 * MIN

    /** Really on that task now: not paused, resting, nor left waiting. Then its alarm says nothing new. */
    fun workingOn(f: Focus, task: String, now: Long) = at(f, now).let { it.taskId == task && !it.paused && it.phase == Phase.Work }

    /** The same moment of the same session. The title may be the newer one of the service, and the seconds come rounded. */
    fun same(a: Focus, b: Focus) = a.id == b.id && a.revision == b.revision && a.phase == b.phase && a.round == b.round && a.leftSec == b.leftSec &&
        a.ended == b.ended && (a.endsAt ?: 0) / 1000 == (b.endsAt ?: 0) / 1000

    fun start(id: String, taskId: String?, title: String, now: Long, work: Int, rest: Int, first: Int = work) =
        Focus(id, taskId, title, now, Phase.Work, 1, first, work, rest, now + first * MIN)

    fun timer(id: String, taskId: String?, title: String, now: Long, min: Int) = min.coerceIn(1, LONGEST).let { start(id, taskId, title, now, it, NO_REST) }

    fun left(f: Focus, now: Long): Long = f.leftSec?.let { it * 1000L } ?: if (f.phase == Phase.Ready) 0 else (f.endsAt!! - now).coerceIn(0, f.phaseMin * MIN)

    /** Really worked, in seconds: no rests, no pauses. */
    fun worked(f: Focus, now: Long): Int = f.workedSec + if (f.phase == Phase.Work && !f.ended) (f.phaseMin * 60 - (left(f, now) + 999) / 1000).toInt() else 0

    /** Where the session is now. Whoever computes it, and whenever, gets the same: each part starts when the one before ended. */
    fun at(f: Focus, now: Long): Focus {
        val end = f.endsAt ?: return f
        if (f.ended) return f
        if (f.phase == Phase.Ready) return if (now >= end + GIVE_UP) f.copy(ended = true, revision = f.revision + 1) else f
        if (now < end) return f
        val next = f.copy(revision = f.revision + 1)
        return at(when {
            f.phase == Phase.Rest -> next.copy(phase = Phase.Ready)
            f.timer || f.phaseMin < f.workMin -> next.copy(phase = Phase.Ready, workedSec = f.workedSec + f.phaseMin * 60)   // the small one: straight to "¿Sigues?". And a countdown: it is over
            else -> (if (f.round % LONG_EVERY == 0) f.restMin * 3 else f.restMin).let { rest ->
                next.copy(phase = Phase.Rest, phaseMin = rest, endsAt = end + rest * MIN, workedSec = f.workedSec + f.phaseMin * 60)
            }
        }, now)
    }

    fun pause(f: Focus, now: Long): Focus = if (f.paused || f.phase == Phase.Ready || f.ended) f else
        f.copy(leftSec = ((left(f, now) + 999) / 1000).toInt(), endsAt = null, revision = f.revision + 1)
    fun resume(f: Focus, now: Long): Focus = f.leftSec?.takeIf { !f.ended }?.let { f.copy(endsAt = now + it * 1000L, leftSec = null, revision = f.revision + 1) } ?: f
    /** The next part of work: after resting, or without waiting for the rest to end. */
    fun next(f: Focus, now: Long): Focus = if (f.phase == Phase.Work || f.ended) f else
        (if (f.timer) MORE else f.workMin).let { f.copy(phase = Phase.Work, round = f.round + 1, phaseMin = it, endsAt = now + it * MIN, leftSec = null, revision = f.revision + 1) }
    fun finish(f: Focus, now: Long): Focus = if (f.ended) f else
        f.copy(ended = true, workedSec = worked(f, now), endsAt = f.endsAt ?: now, leftSec = null, revision = f.revision + 1)

    /** When the phone has to wake up for it. Null: nothing to wait for. */
    fun wake(f: Focus, now: Long): Long? = when {
        f.ended || f.endsAt == null -> null
        f.phase != Phase.Ready -> f.endsAt
        now < f.endsAt + NUDGE -> f.endsAt + NUDGE
        else -> f.endsAt + GIVE_UP
    }

    /** In what it is, in a word or two. */
    fun word(f: Focus) = when {
        f.phase == Phase.Rest -> "Descansa"
        f.phase == Phase.Ready -> if (f.timer) "Terminó el tiempo" else if (f.justBegun) "Ya empezaste" else "Vuelve"
        f.paused -> "En pausa"
        f.timer -> "Cuenta regresiva"
        else -> "Bloque ${f.round}"
    }
    /** The button that goes on, when a part ended. */
    fun nextWord(f: Focus) = if (f.timer) "$MORE min más" else if (f.justBegun) "Seguir ${f.workMin} min" else "Otro bloque"

    /** "24:07". Never shows 0 while something is left. */
    fun face(leftMs: Long): String = ((leftMs + 999) / 1000).let { "%d:%02d".format(it / 60, it % 60) }
}

fun Focus.toJson(): JSONObject = JSONObject().put("id", id).put("title", title).put("started_at", startedAt).put("phase", phase.name.lowercase()).put("round", round)
    .put("phase_min", phaseMin).put("work_min", workMin).put("rest_min", restMin).put("worked_sec", workedSec).put("revision", revision).apply {
        if (taskId != null) put("task_id", taskId)
        if (endsAt != null) put("ends_at", endsAt)
        if (leftSec != null) put("left_sec", leftSec)
        if (ended) put("ended", true)
    }

/** A device with an older app gives a countdown a rest of a minute. Here that is already the question of the end. */
fun JSONObject.toFocus(): Focus = read().let { f ->
    if (f.timer && f.phase == Phase.Rest && f.endsAt != null) f.copy(phase = Phase.Ready, phaseMin = f.workMin, endsAt = f.endsAt - f.phaseMin * FocusRules.MIN) else f
}

private fun JSONObject.read(): Focus = Focus(getString("id"), str("task_id"), optString("title", "Enfoque"), getLong("started_at"),
    Phase.entries.first { it.name.lowercase() == getString("phase") }, getInt("round"), getInt("phase_min"), getInt("work_min"), getInt("rest_min"),
    if (isNull("ends_at")) null else getLong("ends_at"), if (isNull("left_sec")) null else getInt("left_sec"), getInt("worked_sec"), getInt("revision"), optBoolean("ended"))
