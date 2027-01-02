package app.isiteki

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime

// The habits (spec 23), without Android: it has its own tests (HabitRulesTest). What is asked each day and the days that
// are over are counted by the service. Here only today is counted again, so a mark is seen at once and without connection.

/** How it went. Not marked is null. */
enum class Did(val code: String) { Full("full"), Half("half") }
fun did(code: String?): Did? = Did.entries.firstOrNull { it.code == code }

/** One habit on one day, as it was asked that day. */
data class Habit(val id: String, val name: String, val icon: String, val color: String, val plan: Boolean, val goal: String, val minimum: String, val did: Did? = null)

/** One habit as it is from now on: what "Mis hábitos" changes. `starts`: if its last change is for another day. `days`: 1 is Monday. */
data class HabitSetup(val habit: Habit, val days: Set<Int>, val active: Boolean, val remind: String, val remindAt: String?, val starts: String?) {
    fun on(day: LocalDate) = active && day.dayOfWeek.value in days && (starts == null || starts <= day.toString())
}

/** How one day went, counted. */
data class HabitDay(val day: String, val of: Int, val full: Int, val half: Int) {
    val share: Float get() = if (of == 0) 0f else (full + half * 0.5f) / of
}
fun percent(share: Float) = Math.round(share * 100)
fun List<Habit>.counted(day: String) = HabitDay(day, size, count { it.did == Did.Full }, count { it.did == Did.Half })

/** Everything the service says of the habits. `day`: which one it called today. */
data class Habits(val day: String, val today: List<Habit>, val days: List<HabitDay>, val firstDay: String?, val all: List<HabitSetup>)

private fun JSONObject.habit() = Habit(getString("id"), getString("name"), getString("icon"), getString("color"), optString("kind") == "plan", getString("goal"), optString("minimum"), did(str("mark")))
fun JSONArray?.habits(): List<Habit> = objects().map { it.habit() }
fun JSONArray?.habitDays(): List<HabitDay> = objects().map { HabitDay(it.getString("day"), it.getInt("of"), it.getInt("full"), it.getInt("half")) }
fun JSONObject.toHabits(day: String) = Habits(day, optJSONArray("today").habits(), optJSONArray("days").habitDays(), str("first_day"), optJSONArray("all").objects().map { o ->
    HabitSetup(o.put("mark", JSONObject.NULL).habit(), o.getJSONArray("days").let { d -> (0 until d.length()).map { d.getInt(it) }.toSet() }, o.getBoolean("active"), o.getString("remind"), o.str("remind_at"), o.str("starts"))
})

/** What is asked on a day the service has not spoken of yet: it began without connection. */
fun Habits.askedOn(day: String): List<Habit> = if (day == this.day) today else LocalDate.parse(day).let { d -> all.filter { it.on(d) }.map { it.habit } }

/** A mark made here. One for each habit and day: the last word takes the place of the one that waited. */
fun markOf(id: String, day: String, did: Did?, request: String) = JSONObject().put("id", id).put("day", day).put("mark", did?.code ?: "none").put("request_id", request)
fun List<JSONObject>.marked(m: JSONObject) = filter { it.getString("id") != m.getString("id") || it.getString("day") != m.getString("day") } + m

/** The habits of a day with what still waits to be sent. */
fun List<Habit>.with(waiting: List<JSONObject>, day: String): List<Habit> = map { h ->
    waiting.firstOrNull { it.getString("id") == h.id && it.getString("day") == day }?.let { h.copy(did = did(it.getString("mark"))) } ?: h
}

/** Yesterday can still be marked until noon: whoever reads at 12:20 am does not lose the day. */
fun canMark(day: String, today: LocalDate, minute: Int) = day == today.toString() || day == today.minusDays(1).toString() && minute < 12 * 60

/** The average of the days that are over, in the `span` that ends at `to`, and how many they are. Null: none yet. */
fun List<HabitDay>.average(to: LocalDate, span: Int, today: LocalDate): Pair<Int, Int>? =
    filter { it.of > 0 && it.day < today.toString() && it.day <= to.toString() && it.day > to.minusDays(span.toLong()).toString() }
        .takeIf { it.isNotEmpty() }?.let { list -> percent(list.map { it.share }.average().toFloat()) to list.size }

/** What is drawn: every day with something to do. Today only once there is something done: a zero at ten in the morning says nothing. */
fun List<HabitDay>.drawn(to: LocalDate, span: Int, today: LocalDate): List<HabitDay> =
    filter { it.of > 0 && it.day <= to.toString() && it.day > to.minusDays(span.toLong()).toString() && (it.day != today.toString() || it.full + it.half > 0) }.sortedBy { it.day }

/** How many circles go in one line: six at most, and if some are left out, the last place says how many. */
fun circlesShown(count: Int, places: Int): Int = if (count <= minOf(places, 6)) count else minOf(places - 1, 6).coerceAtLeast(1)

/** "Todos los días", "Lun a vie", "Lun, Mié". */
fun daysText(days: Set<Int>): String = when (days) {
    (1..7).toSet() -> "Todos los días"
    (1..5).toSet() -> "Lun a vie"
    setOf(6, 7) -> "Fines de semana"
    else -> days.sorted().joinToString { listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")[it - 1] }
}

/** When its notice sounds next. Null: never. `done`: today it is already whole, so not today. */
fun HabitSetup.nextNotice(now: LocalDateTime, done: Boolean): LocalDateTime? {
    val at = remindAt?.takeIf { remind != "none" && active }?.let { java.time.LocalTime.parse(it) } ?: return null
    return (0L..14L).map { now.toLocalDate().plusDays(it).atTime(at) }.firstOrNull { it.isAfter(now) && on(it.toLocalDate()) && !(done && it.toLocalDate() == now.toLocalDate()) }
}

/** An icon of a habit: its name for the service, how it is called, and the other words it is looked for with. */
data class HabitIcon(val key: String, val label: String, val words: String = "")
val HABIT_ICONS = listOf(
    HabitIcon("moon", "Luna", "sueño dormir descanso noche acostarme"), HabitIcon("focus", "Foco", "concentración enfoque estudio trabajo profundo"),
    HabitIcon("book", "Libro", "leer lectura estudiar"), HabitIcon("dumbbell", "Pesa", "moverme ejercicio gimnasio entrenar fuerza"),
    HabitIcon("wallet", "Billetera", "dinero gastos plata finanzas ahorro"), HabitIcon("calendar", "Calendario", "plan planear agenda mañana"),
    HabitIcon("mic", "Micrófono", "cantar canto voz hablar"), HabitIcon("music", "Música", "guitarra piano tocar instrumento"),
    HabitIcon("water", "Gota", "agua tomar hidratarme beber"), HabitIcon("run", "Correr", "caminar trotar pasos moverme"),
    HabitIcon("calm", "Calma", "meditar yoga respirar orar rezar estirar"), HabitIcon("pill", "Pastilla", "medicina remedio vitaminas"),
    HabitIcon("teeth", "Diente", "dientes cepillarme hilo dental"), HabitIcon("food", "Comida", "comer cocinar desayuno dieta saludable"),
    HabitIcon("plant", "Planta", "regar jardín plantas"), HabitIcon("language", "Idiomas", "inglés idioma practicar traducir"),
    HabitIcon("pencil", "Lápiz", "escribir diario notas dibujar"), HabitIcon("ban", "Evitar", "dejar no fumar sin celular redes azúcar"),
    HabitIcon("heart", "Corazón", "pareja familia amor cariño"), HabitIcon("pulse", "Latido", "salud cuidarme presión"),
    HabitIcon("bulb", "Foco de idea", "ideas pensar aprender"), HabitIcon("palette", "Paleta", "arte pintar crear dibujar"),
    HabitIcon("code", "Código", "programar proyecto software"), HabitIcon("home", "Casa", "hogar limpiar ordenar tender cama"),
    HabitIcon("people", "Personas", "amigos familia llamar"), HabitIcon("coin", "Moneda", "ahorrar dinero plata"),
    HabitIcon("sun", "Sol", "mañana despertar temprano luz"), HabitIcon("star", "Estrella", "otro favorito"),
)

private fun plainText(t: String) = java.text.Normalizer.normalize(t.trim().lowercase(), java.text.Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")
/** The ones that answer to what was written, by any of their words. Nothing written: all. */
fun iconsFor(text: String): List<HabitIcon> = plainText(text).let { q -> if (q.isEmpty()) HABIT_ICONS else HABIT_ICONS.filter { i -> plainText(i.label + " " + i.words).split(' ').any { it.startsWith(q) } } }

/** The emoji written in the same field, whole even if it is made of several. Null: they are words. */
fun emojiIn(text: String): String? {
    val t = text.trim()
    if (t.isEmpty() || t.codePointAt(0).let { it < 0x203C || Character.isLetterOrDigit(it) }) return null
    val cut = java.text.BreakIterator.getCharacterInstance().apply { setText(t) }
    return t.substring(0, cut.next()).takeIf { it.length <= 32 }
}
/** It is drawn with letters, not with a line. */
fun isEmoji(icon: String) = icon.isNotEmpty() && icon.codePointAt(0) >= 0x203C
