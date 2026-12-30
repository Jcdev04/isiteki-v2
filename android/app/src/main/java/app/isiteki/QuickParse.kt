package app.isiteki

import java.text.Normalizer
import java.time.LocalDate

// Reads "Comprar regalo mañana 3pm 30min p1 #personal". Nothing here touches
// Android: it has its own tests (QuickParseTest). What is in doubt is not
// guessed: it stays as text.

enum class Mark { Day, Time, Duration, Priority, Area }

/** Something recognized: where it is in the text, and its key to turn it back into plain text. */
data class Found(val kind: Mark, val start: Int, val end: Int, val key: String)

data class Quick(
    val title: String,
    val day: LocalDate? = null,
    val time: Int? = null,          // minutes of the day
    val duration: Int? = null,
    val priority: Int? = null,
    val areaId: String? = null,
    val found: List<Found> = emptyList(),
)

private val MONTHS = listOf("enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre")
private val WEEK = listOf("lunes", "martes", "miercoles", "jueves", "viernes", "sabado", "domingo")

/** Lowercase and without accents, letter by letter: every position stays the same as in the text. */
private fun plain(text: String) = buildString {
    for (c in text) append(Normalizer.normalize(c.toString(), Normalizer.Form.NFD).first().lowercaseChar())
}

private const val B = """(?<![\p{L}\d#/:.,])"""       // nothing glued before
private const val E = """(?![\p{L}\d]|[/:.,]\d)"""     // nor after
private const val EVERY = """(?<!los )(?<!cada )(?<!todos )(?<!pasado )"""   // "los viernes", "el viernes pasado" are not a date
private const val TO = """(?:para )?(?:el )?(?:este |proximo )?"""
private const val MONTH = """(enero|ene|febrero|feb|marzo|mar|abril|abr|mayo|may|junio|jun|julio|jul|agosto|ago|septiembre|setiembre|sept|sep|set|octubre|oct|noviembre|nov|diciembre|dic)"""

private val AFTER_TOMORROW = Regex("""$B(?:para )?pasado manana$E""")
private val NEAR = Regex("""$B(?<!la )(?<!esta )(?<!cada )(?<!pasado )(?:para )?(hoy|manana)$E""")
private val WEEKDAY = Regex("""$B$EVERY$TO(lunes|martes|miercoles|jueves|viernes|sabado|domingo)$E(?! pasado)(?: (\d{1,2})$E(?! ?(?:am|pm|a\.m|p\.m|h|min|de )))?""")
private val LONG_DATE = Regex("""$B$TO(?:(?:lunes|martes|miercoles|jueves|viernes|sabado|domingo) )?(\d{1,2}) (?:de )?$MONTH$E(?: (?:del? )?(20\d\d)$E)?""")
private val SHORT_DATE = Regex("""$B(para el |el )?(\d{1,2})/(\d{1,2})(?:/(20\d\d|\d\d))?$E""")

private val HALF = """(?: ?(am|pm|a\.m\.?|p\.m\.?)| de la (manana|tarde|noche))"""
private val HOUR_12 = Regex("""$B(?:a las? )?(\d{1,2})(?::(\d\d))?$HALF(?![\p{L}\d])""")
private val HOUR_24 = Regex("""$B(?:a las? )?(\d\d):(\d\d)$E""")
private val NOON = Regex("""$B(?:al )?mediodia$E""")

private const val FOR = """(?<!en )(?<!cada )(?:por |durante )?"""
private val MINUTES = Regex("""$B$FOR(\d{1,3}) ?(?:min|mins|minutos?)$E""")
private val HOURS = Regex("""$B$FOR(\d{1,2}) ?(?:horas?|hrs?|hs|h)(?: y (media)| ?(\d\d)(?: ?min)?)?$E""")
private val HALF_HOUR = Regex("""$B$FOR(?:una )?(media hora|hora y media)$E""")

private val PRIORITY = Regex("""${B}p([1-4])$E""")

/**
 * `off` are the keys of what the person turned back into text. If everything
 * written was recognized there would be no title: then it is all text.
 */
fun parseQuick(text: String, today: LocalDate, areas: List<Pair<String, String>> = emptyList(), off: Set<String> = emptySet()): Quick {
    val s = plain(text)
    val found = mutableListOf<Found>()

    /** The first one that means something, is not turned off, and does not step on another. */
    fun <V : Any> first(kind: Mark, vararg looks: Pair<Regex, (MatchResult) -> V?>): V? =
        looks.flatMap { (r, read) -> r.findAll(s).map { it to read } }.let { all ->
            // Turned back into text, whole: "08:30 pm" does not leave "08:30" behind to be read as another hour.
            val text = all.filter { "$kind:${it.first.value.trim()}" in off }.map { it.first.range }
            all.filter { (m, _) -> text.none { m.range.first <= it.last && it.first <= m.range.last } }
        }.sortedWith(compareBy({ it.first.range.first }, { -it.first.value.length }))
            .firstNotNullOfOrNull { (m, read) ->
                val start = m.range.first
                val end = m.range.last + 1
                val key = "$kind:${m.value.trim()}"
                if (found.any { start < it.end && it.start < end }) null
                else read(m)?.also { found += Found(kind, start, end, key) }
            }

    val duration = first(Mark.Duration,
        MINUTES to { m -> m.groupValues[1].toInt().takeIf { it > 0 } },
        HOURS to { m -> (m.groupValues[1].toInt() * 60 + (if (m.groupValues[2].isNotEmpty()) 30 else m.groupValues[3].toIntOrNull() ?: 0)).takeIf { it > 0 } },
        HALF_HOUR to { m -> if (m.groupValues[1] == "media hora") 30 else 90 },
    )?.let { ((it + 14) / 15 * 15).coerceAtMost(24 * 60) }   // the service counts in quarters of an hour

    val time = first(Mark.Time,
        HOUR_12 to { m ->
            val h = m.groupValues[1].toInt()
            val min = m.groupValues[2].toIntOrNull() ?: 0
            val part = m.groupValues[4]
            val late = m.groupValues[3].startsWith("p") || part == "tarde" || part == "noche"
            // "12 de la noche" may be either end of the day: not guessed.
            if (h !in 1..12 || min > 59 || (h == 12 && part == "noche")) null
            else (h % 12 + (if (late) 12 else 0)) * 60 + min
        },
        HOUR_24 to { m ->
            val h = m.groupValues[1].toInt()
            val min = m.groupValues[2].toInt()
            // "10:30" may be the morning or the night. "09:30" and "15:00" can only be one.
            if (h > 23 || min > 59 || h in 10..12) null else h * 60 + min
        },
        NOON to { 12 * 60 },
    )

    fun date(y: Int, m: Int, d: Int) = runCatching { LocalDate.of(y, m, d) }.getOrNull()
    /** Without a year: this one, or the next if it already passed. */
    fun coming(m: Int, d: Int) = date(today.year, m, d)?.takeIf { !it.isBefore(today) } ?: date(today.year + 1, m, d)
    val day = first(Mark.Day,
        AFTER_TOMORROW to { today.plusDays(2) },
        NEAR to { m -> if (m.groupValues[1] == "hoy") today else today.plusDays(1) },
        LONG_DATE to { m ->
            val name = m.groupValues[2].let { if (it.startsWith("set")) "sep" else it.take(3) }
            val month = MONTHS.indexOfFirst { it.startsWith(name) } + 1
            val d = m.groupValues[1].toInt()
            m.groupValues[3].toIntOrNull()?.let { date(it, month, d)?.takeIf { x -> !x.isBefore(today) } } ?: if (m.groupValues[3].isEmpty()) coming(month, d) else null
        },
        SHORT_DATE to { m ->
            val (el, d, mo, y) = m.destructured
            if (el.isEmpty() && y.isEmpty() && "$d/$mo" in listOf("1/2", "1/3", "1/4", "2/3", "3/4", "1/8", "3/8", "5/8", "7/8")) null   // "1/2 kilo", "tornillos 3/8"
            else if (y.isEmpty()) coming(mo.toInt(), d.toInt())
            else date(if (y.length == 2) 2000 + y.toInt() else y.toInt(), mo.toInt(), d.toInt())?.takeIf { !it.isBefore(today) }
        },
        WEEKDAY to { m ->
            val want = WEEK.indexOf(m.groupValues[1]) + 1
            // Said on a Friday, "viernes" is the next one: for today there is "hoy".
            val next = (1L..7L).map { today.plusDays(it) }.first { it.dayOfWeek.value == want }
            val number = m.groupValues[2].toIntOrNull()
            if (number == null) next else (0L..62L).map { today.plusDays(it) }.firstOrNull { it.dayOfMonth == number && it.dayOfWeek.value == want }
        },
    )

    val priority = first(Mark.Priority, PRIORITY to { m -> m.groupValues[1].toInt() })

    // The longest name first: "#casa nueva" before "#casa".
    val areaId = areas.sortedByDescending { it.second.length }.firstNotNullOfOrNull { (id, name) ->
        val n = Regex.escape(plain(name.trim()))
        first(Mark.Area, Regex("""(?<!\S)#$n$E""") to { _ -> id })
    }

    val left = StringBuilder()
    var at = 0
    for (f in found.sortedBy { it.start }) { left.append(text, at, f.start).append(' '); at = f.end }
    left.append(text, at, text.length)
    val title = left.replace(Regex("""\s+"""), " ").replace(Regex(""" +([,.;:])"""), "$1").trim(' ', ',', ';', '-')
    if (title.isEmpty()) return Quick(text.trim())
    return Quick(title, day, time, duration, priority, areaId, found.sortedBy { it.start })
}

/** One line, one task. A list copied from elsewhere loses its bullets and its numbers. */
fun quickLines(text: String): List<String> {
    val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
    if (lines.size < 2) return lines
    return lines.map { it.replace(Regex("""^(?:[-*•·–]\s+|\[[ xX]?]\s*|\d{1,2}[.)]\s+)+"""), "").trim() }.filter { it.isNotEmpty() }
}
