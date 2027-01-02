package app.isiteki

import android.content.Context

/** How the app talks when the person is about to give in. */
enum class Voice(val label: String) { Duro("Duro"), Suave("Suave"), Nada("Sin frases") }

/**
 * What is said, and when. Only in doubt, never as decoration, and always next
 * to something to touch. Hard on the act, never on the person (PhrasesTest).
 */
enum class Moment(val hard: List<String>, val soft: List<String>) {
    /** Three in the afternoon and nothing done. */
    Start(
        listOf("No necesitas ganas. Necesitas 5 minutos.", "Un día te vas a morir. Hoy no es un ensayo.", "Las ganas llegan después de empezar, no antes.",
            "El día se va igual, lo uses o no.", "Lo que hoy dejas, mañana pesa el doble."),
        listOf("Empieza pequeño. Cinco minutos bastan.", "No tiene que salir perfecto. Solo empezar.", "Una sola cosa hoy ya cuenta.")),
    /** Touched "Dejarlo" with time left. */
    Stop(
        listOf("Lo difícil era empezar, y ya lo hiciste.", "En una hora vas a desear haber seguido.", "La incomodidad se va en minutos. Lo pendiente se queda.",
            "Tu tiempo se acaba, no solo el de este bloque.", "La vida que quieres se parece a estos minutos."),
        listOf("Ya llevas un buen tramo. ¿Un poco más?", "Respira. Lo que falta es corto.", "Puedes parar. También puedes terminar.")),
    /** The rest is over. */
    Back(
        listOf("Cinco minutos eran cinco minutos. Vuelve.", "Nadie va a venir a hacerlo por ti.", "Se acabó el descanso. La meta no se mueve sola.",
            "Vas a morir. Que no sea con esto pendiente.", "Aquí es donde la mayoría lo deja."),
        listOf("Listo el descanso. Seguimos.", "Un bloque más y ves cómo va.", "Vuelve con calma.")),
    /** The hour of a task came. */
    Hour(
        listOf("Dijiste que a esta hora. Es esta hora.", "Disciplina es hacerlo cuando no quieres.", "La hora llegó. Las excusas también.", "Menos pensarlo. Empieza."),
        listOf("Es buen momento para empezar.", "Lo planeaste para ahora.", "Solo el primer paso.")),
}

object Phrases {
    private fun prefs(c: Context) = c.getSharedPreferences("focus_settings", Context.MODE_PRIVATE)
    fun voice(c: Context) = Voice.entries.firstOrNull { it.name == prefs(c).getString("voice", null) } ?: Voice.Duro
    fun choose(c: Context, v: Voice) = prefs(c).edit().putString("voice", v.name).apply()

    /** The same one for the same seed, so it does not change while it is being read. Null: this person wants none. */
    fun pick(moment: Moment, voice: Voice, seed: Long): String? = when (voice) {
        Voice.Duro -> moment.hard; Voice.Suave -> moment.soft; Voice.Nada -> null
    }?.let { it[Math.floorMod(seed, it.size.toLong()).toInt()] }

    fun of(c: Context, moment: Moment, seed: Long) = pick(moment, voice(c), seed)
}
