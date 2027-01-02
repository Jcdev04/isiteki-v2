package app.isiteki

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.time.LocalDate

// Colors, type and pieces from docs/04-diseno.md and diseno/capturas. Nothing here decides anything.

object C {
    val bg = Color(0xFFECEFF5)
    val card = Color.White
    val ink = Color(0xFF111827)
    val soft = Color(0xFF4B5565)
    val hint = Color(0xFF5B6475)
    val line = Color(0xFFDDE2EA)
    val streakBg = Color(0xFFFFE7A3)
    val streakInk = Color(0xFF3D2600)
    val fresh = Color(0xFFE9EDFF)   // what was written just now, for a moment: of Teki, and of nothing else
    val done = Color(0xFF15803D)
    val doneBg = Color(0xFFD3F5DE)
    val doneInk = Color(0xFF14532D)
    val danger = Color(0xFFB42318)
    val dangerBg = Color(0xFFFDE7E4)
    val dangerInk = Color(0xFF8A1C12)
}

data class Tone(val strong: Color, val text: Color, val soft: Color)

fun tone(color: String?): Tone = when (color) {
    "blue" -> Tone(Color(0xFF1D4ED8), Color(0xFF1D4ED8), Color(0xFFDBE7FF))
    "orange" -> Tone(Color(0xFFC2410C), Color(0xFF9A3412), Color(0xFFFFE4CC))
    "green" -> Tone(Color(0xFF15803D), Color(0xFF166534), Color(0xFFD3F5DE))
    "purple" -> Tone(Color(0xFF6D28D9), Color(0xFF5B21B6), Color(0xFFE9DDFF))
    "pink" -> Tone(Color(0xFFBE185D), Color(0xFF9D174D), Color(0xFFFCE7F3))
    "teal" -> Tone(Color(0xFF0F766E), Color(0xFF115E59), Color(0xFFCCFBF1))
    "sky" -> Tone(Color(0xFF0284C7), Color(0xFF075985), Color(0xFFD8F1FF))
    "lime" -> Tone(Color(0xFF5E8C0A), Color(0xFF3F6212), Color(0xFFE8F7C8))
    "brown" -> Tone(Color(0xFF8A5A33), Color(0xFF6B4324), Color(0xFFF3E6DA))
    "fuchsia" -> Tone(Color(0xFFB01FC0), Color(0xFF86198F), Color(0xFFFBE2FF))
    else -> Tone(Color(0xFF4B5565), Color(0xFF4B5565), Color(0xFFE2E6EE))
}

// Plus Jakarta Sans (SIL Open Font License, see android/licenses). One
// variable file; the four weights the design uses.
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val Jakarta = FontFamily(
    listOf(500, 600, 700, 800).map { w ->
        androidx.compose.ui.text.font.Font(R.font.plus_jakarta_sans, FontWeight(w),
            variationSettings = androidx.compose.ui.text.font.FontVariation.Settings(androidx.compose.ui.text.font.FontVariation.weight(w)))
    }
)

object T {
    val screen = TextStyle(fontFamily = Jakarta, fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold, color = C.ink)
    val inner = TextStyle(fontFamily = Jakarta, fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold, color = C.ink)
    val first = TextStyle(fontFamily = Jakarta, fontSize = 25.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold, color = C.ink)
    val button = TextStyle(fontFamily = Jakarta, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    val row = TextStyle(fontFamily = Jakarta, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold, color = C.ink)
    val second = TextStyle(fontFamily = Jakarta, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, color = C.soft)
    val small = TextStyle(fontFamily = Jakarta, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, color = C.soft)
    val big = TextStyle(fontFamily = Jakarta, fontSize = 68.sp, lineHeight = 72.sp, fontWeight = FontWeight.ExtraBold, color = C.streakInk)
    val code = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = C.ink)
}

// Tabler icons, as strokes. Only the ones used.
object I {
    const val check = "M5 12l5 5l10 -10"
    const val flag = "M5 5a5 5 0 0 1 7 0a5 5 0 0 0 7 0v9a5 5 0 0 1 -7 0a5 5 0 0 0 -7 0v-9M5 21v-7"
    const val arrowUp = "M12 5v14M18 11l-6 -6M6 11l6 -6"
    const val close = "M18 6l-12 12M6 6l12 12"
    const val hourglass = "M6.5 7h11M6.5 17h11M6 20v-2a6 6 0 1 1 12 0v2a1 1 0 0 1 -1 1h-10a1 1 0 0 1 -1 -1M6 4v2a6 6 0 1 0 12 0v-2a1 1 0 0 0 -1 -1h-10a1 1 0 0 0 -1 1"
    const val plus = "M12 5v14M5 12h14"
    const val back = "M15 6l-6 6l6 6"
    const val next = "M9 6l6 6l-6 6"
    const val repeat = "M4 12v-3a3 3 0 0 1 3 -3h13M17 3l3 3l-3 3M20 12v3a3 3 0 0 1 -3 3h-13M7 21l-3 -3l3 -3"
    const val sliders = "M14 6m-2 0a2 2 0 1 0 4 0a2 2 0 1 0 -4 0M4 6h8M16 6h4M8 12m-2 0a2 2 0 1 0 4 0a2 2 0 1 0 -4 0M4 12h2M10 12h10M17 18m-2 0a2 2 0 1 0 4 0a2 2 0 1 0 -4 0M4 18h11M19 18h1"
    const val undo = "M9 14l-4 -4l4 -4M5 10h11a4 4 0 1 1 0 8h-1"
    const val down = "M6 9l6 6l6 -6"
    const val up = "M6 15l6 -6l6 6"
    const val sun = "M12 12m-4 0a4 4 0 1 0 8 0a4 4 0 1 0 -8 0M3 12h1M12 3v1M20 12h1M12 20v1M5.6 5.6l.7 .7M18.4 5.6l-.7 .7M17.7 17.7l.7 .7M6.3 17.7l-.7 .7"
    const val inbox = "M4 6a2 2 0 0 1 2 -2h12a2 2 0 0 1 2 2v12a2 2 0 0 1 -2 2h-12a2 2 0 0 1 -2 -2zM4 13h3l3 3h4l3 -3h3"
    const val flame = "M12 12c2 -2.96 0 -7 -1 -8c0 3.038 -1.773 4.741 -3 6c-1.226 1.26 -2 3.24 -2 5a6 6 0 1 0 12 0c0 -1.532 -1.056 -3.94 -2 -5c-1.786 3 -2.791 3 -4 2z"
    const val sunrise = "M3 17h1M20 17h1M5.6 10.6l.7 .7M18.4 10.6l-.7 .7M8 17a4 4 0 0 1 8 0M3 21h18M12 9v-6l3 3M9 6l3 -3"
    const val clock = "M3 12a9 9 0 1 0 18 0a9 9 0 0 0 -18 0M12 7v5l3 3"
    const val calendar = "M4 7a2 2 0 0 1 2 -2h12a2 2 0 0 1 2 2v12a2 2 0 0 1 -2 2h-12a2 2 0 0 1 -2 -2zM16 3v4M8 3v4M4 11h16"
    const val alarm = "M5 13a7 7 0 1 0 14 0a7 7 0 0 0 -14 0M12 10v3h2M7 4l-2.75 2M17 4l2.75 2"
    const val bell = "M10 5a2 2 0 1 1 4 0a7 7 0 0 1 4 6v3a4 4 0 0 0 2 3h-16a4 4 0 0 0 2 -3v-3a7 7 0 0 1 4 -6M9 17v1a3 3 0 0 0 6 0v-1"
    const val play = "M7 4v16l13 -8z"
    const val pause = "M8 5v14M16 5v14"
    const val target = "M12 12m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0M12 12m-5 0a5 5 0 1 0 10 0a5 5 0 1 0 -10 0M12 12m-9 0a9 9 0 1 0 18 0a9 9 0 1 0 -18 0"
    const val pencil = "M4 20h4l10.5 -10.5a2.828 2.828 0 1 0 -4 -4l-10.5 10.5v4M13.5 6.5l4 4"
    const val link = "M9 15l6 -6M11 6l.463 -.536a5 5 0 0 1 7.071 7.072l-.534 .464M13 18l-.397 .534a5.068 5.068 0 0 1 -7.127 0a4.972 4.972 0 0 1 0 -7.071l.524 -.463"
    const val users = "M9 7m-4 0a4 4 0 1 0 8 0a4 4 0 1 0 -8 0M3 21v-2a4 4 0 0 1 4 -4h4a4 4 0 0 1 4 4v2M16 3.13a4 4 0 0 1 0 7.75M21 21v-2a4 4 0 0 0 -3 -3.85"
    const val logout = "M14 8v-2a2 2 0 0 0 -2 -2h-7a2 2 0 0 0 -2 2v12a2 2 0 0 0 2 2h7a2 2 0 0 0 2 -2v-2M9 12h12l-3 -3M18 15l3 -3"
    const val key = "M16.555 3.843l3.602 3.602a2.877 2.877 0 0 1 0 4.069l-2.643 2.643a2.877 2.877 0 0 1 -4.069 0l-.301 -.301l-6.558 6.558a2 2 0 0 1 -1.239 .578l-.175 .008h-1.172a1 1 0 0 1 -.993 -.883l-.007 -.117v-1.172a2 2 0 0 1 .467 -1.284l.119 -.13l.414 -.414h2v-2h2v-2l2.144 -2.144l-.301 -.301a2.877 2.877 0 0 1 0 -4.069l2.643 -2.643a2.877 2.877 0 0 1 4.069 0zM15 9h.01"
    const val copy = "M7 9.667a2.667 2.667 0 0 1 2.667 -2.667h8.666a2.667 2.667 0 0 1 2.667 2.667v8.666a2.667 2.667 0 0 1 -2.667 2.667h-8.666a2.667 2.667 0 0 1 -2.667 -2.667zM4.012 16.737a2.005 2.005 0 0 1 -1.012 -1.737v-10c0 -1.1 .9 -2 2 -2h10c.75 0 1.158 .385 1.5 1"
    const val share = "M6 12m-3 0a3 3 0 1 0 6 0a3 3 0 1 0 -6 0M18 6m-3 0a3 3 0 1 0 6 0a3 3 0 1 0 -6 0M18 18m-3 0a3 3 0 1 0 6 0a3 3 0 1 0 -6 0M8.7 10.7l6.6 -3.4M8.7 13.3l6.6 3.4"
    const val userPlus = "M8 7a4 4 0 1 0 8 0a4 4 0 0 0 -8 0M16 19h6M19 16v6M6 21v-2a4 4 0 0 1 4 -4h4"
    const val ticket = "M15 5v2M15 11v2M15 17v2M5 5h14a2 2 0 0 1 2 2v3a2 2 0 0 0 0 4v3a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-3a2 2 0 0 0 0 -4v-3a2 2 0 0 1 2 -2"
    const val wifiOff = "M12 18h.01M9.172 15.172a4 4 0 0 1 5.656 0M6.343 12.343a7.963 7.963 0 0 1 3.864 -2.14m4.163 .155a7.965 7.965 0 0 1 3.287 2M3.515 9.515a12 12 0 0 1 3.544 -2.455m3.101 -.92a12 12 0 0 1 10.325 3.374M3 3l18 18"
    const val tag = "M7.5 7.5m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0M3 6v5.172a2 2 0 0 0 .586 1.414l7.71 7.71a2.41 2.41 0 0 0 3.408 0l5.592 -5.592a2.41 2.41 0 0 0 0 -3.408l-7.71 -7.71a2 2 0 0 0 -1.414 -.586h-5.172a3 3 0 0 0 -3 3z"
    const val briefcase = "M3 9a2 2 0 0 1 2 -2h14a2 2 0 0 1 2 2v9a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2zM8 7v-2a2 2 0 0 1 2 -2h4a2 2 0 0 1 2 2v2M12 12v.01M3 13a20 20 0 0 0 18 0"
    const val rocket = "M4 13a8 8 0 0 1 7 7a6 6 0 0 0 3 -5a9 9 0 0 0 6 -8a3 3 0 0 0 -3 -3a9 9 0 0 0 -8 6a6 6 0 0 0 -5 3M7 14a6 6 0 0 0 -3 6a6 6 0 0 0 6 -3M15 9m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0"
    const val coin = "M12 12m-9 0a9 9 0 1 0 18 0a9 9 0 1 0 -18 0M14.8 9a2 2 0 0 0 -1.8 -1h-2a2 2 0 1 0 0 4h2a2 2 0 1 1 0 4h-2a2 2 0 0 1 -1.8 -1M12 7v10"
    const val heart = "M19.5 12.572l-7.5 7.428l-7.5 -7.428a5 5 0 1 1 7.5 -6.566a5 5 0 1 1 7.5 6.572"
    const val home = "M5 12h-2l9 -9l9 9h-2M5 12v7a2 2 0 0 0 2 2h10a2 2 0 0 0 2 -2v-7M9 21v-6a2 2 0 0 1 2 -2h2a2 2 0 0 1 2 2v6"
    const val trash = "M4 7h16M10 11v6M14 11v6M5 7l1 12a2 2 0 0 0 2 2h8a2 2 0 0 0 2 -2l1 -12M9 7v-3a1 1 0 0 1 1 -1h4a1 1 0 0 1 1 1v3"
    const val dots = "M12 12m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0M12 19m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0M12 5m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0"
    const val book = "M3 19a9 9 0 0 1 9 0a9 9 0 0 1 9 0M3 6a9 9 0 0 1 9 0a9 9 0 0 1 9 0M3 6v13M12 6v13M21 6v13"

    fun area(icon: String?) = when (icon) {
        "briefcase" -> briefcase; "rocket" -> rocket; "coin" -> coin
        "heart" -> heart; "home" -> home; "book" -> book; "people" -> users
        "cap" -> "M22 9l-10 -4l-10 4l10 4l10 -4v6M6 10.6v5.4a6 3 0 0 0 12 0v-5.4"
        "growth" -> "M3 17l6 -6l4 4l8 -8M14 7h7v7"
        "pulse" -> "M19.5 12.572l-7.5 7.428l-7.5 -7.428a5 5 0 1 1 7.5 -6.566a5 5 0 1 1 7.5 6.572M7 11.5h2.5l1.5 -2.5l2 4.5l1.2 -2h2.8"
        "bulb" -> "M9 16a5 5 0 1 1 6 0a3.5 3.5 0 0 0 -1 3a2 2 0 0 1 -4 0a3.5 3.5 0 0 0 -1 -3M9.7 17h4.6M3 12h1M12 3v1M20 12h1M5.6 5.6l.7 .7M18.4 5.6l-.7 .7"
        "palette" -> "M12 21a9 9 0 0 1 0 -18c4.97 0 9 3.582 9 8c0 1.06 -.474 2.078 -1.318 2.828c-.844 .75 -1.989 1.172 -3.182 1.172h-2.5a2 2 0 0 0 -1 3.75a1.3 1.3 0 0 1 -1 2.25M8 11v.01M12 7.5v.01M16 11v.01"
        "music" -> "M3 17a3 3 0 1 0 6 0a3 3 0 0 0 -6 0M13 17a3 3 0 1 0 6 0a3 3 0 0 0 -6 0M9 17v-13h10v13M9 8h10"
        "star" -> "M12 17.75l-6.172 3.245l1.179 -6.873l-5 -4.867l6.9 -1l3.086 -6.253l3.086 6.253l6.9 1l-5 4.867l1.179 6.873z"
        "plane" -> "M16 10h4a2 2 0 0 1 0 4h-4l-4 7h-3l2 -7h-4l-2 2h-3l2 -4l-2 -4h3l2 2h4l-2 -7h3z"
        "code" -> "M6 4h12a3 3 0 0 1 3 3v10a3 3 0 0 1 -3 3h-12a3 3 0 0 1 -3 -3v-10a3 3 0 0 1 3 -3zM10 9l-3 3l3 3M14 9l3 3l-3 3"
        "dumbbell" -> "M7 6a1.5 1.5 0 0 1 3 0v12a1.5 1.5 0 0 1 -3 0zM14 6a1.5 1.5 0 0 1 3 0v12a1.5 1.5 0 0 1 -3 0zM10 12h4M7 8.5h-2a1 1 0 0 0 -1 1v5a1 1 0 0 0 1 1h2M17 8.5h2a1 1 0 0 1 1 1v5a1 1 0 0 1 -1 1h-2"
        "robot" -> "M8 8h8a4 4 0 0 1 4 4v3a4 4 0 0 1 -4 4h-8a4 4 0 0 1 -4 -4v-3a4 4 0 0 1 4 -4zM12 8v-3M12 3.5v.01M9 12.5v1.5M15 12.5v1.5M1.5 12.5v2M22.5 12.5v2"
        else -> tag   // one of a newer app
    }

    /** What is filled softly behind the line, so the icon of an area has body. */
    fun areaFill(icon: String?): String = when (icon) {
        "briefcase" -> "M5 7h14a2 2 0 0 1 2 2v9a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-9a2 2 0 0 1 2 -2z"
        "rocket" -> "M4 13a8 8 0 0 1 7 7a6 6 0 0 0 3 -5a9 9 0 0 0 6 -8a3 3 0 0 0 -3 -3a9 9 0 0 0 -8 6a6 6 0 0 0 -5 3z"
        "coin" -> "M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0z"
        "home" -> "M12 3l-9 9h2v7a2 2 0 0 0 2 2h10a2 2 0 0 0 2 -2v-7h2z"
        "book" -> "M3 6a9 9 0 0 1 9 0a9 9 0 0 1 9 0v13a9 9 0 0 0 -9 0a9 9 0 0 0 -9 0z"
        "cap" -> "M12 5l10 4l-4 1.6v5.4a6 3 0 0 1 -12 0v-5.4l-4 -1.6z"
        "growth" -> "M3 17l6 -6l4 4l8 -8v12a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2z"
        "heart", "pulse" -> heart + "z"
        "bulb" -> "M9 16a5 5 0 1 1 6 0a3.5 3.5 0 0 0 -1 3a2 2 0 0 1 -4 0a3.5 3.5 0 0 0 -1 -3z"
        "palette" -> "M12 21a9 9 0 0 1 0 -18c4.97 0 9 3.582 9 8c0 1.06 -.474 2.078 -1.318 2.828c-.844 .75 -1.989 1.172 -3.182 1.172h-2.5a2 2 0 0 0 -1 3.75a1.3 1.3 0 0 1 -1 2.25z"
        "music" -> "M3 17a3 3 0 1 0 6 0a3 3 0 0 0 -6 0M13 17a3 3 0 1 0 6 0a3 3 0 0 0 -6 0M9 4h10v4h-10z"
        "people" -> "M5 7a4 4 0 1 0 8 0a4 4 0 1 0 -8 0M3 21v-2a4 4 0 0 1 4 -4h4a4 4 0 0 1 4 4v2z"
        "star", "plane" -> area(icon)
        "code" -> "M6 4h12a3 3 0 0 1 3 3v10a3 3 0 0 1 -3 3h-12a3 3 0 0 1 -3 -3v-10a3 3 0 0 1 3 -3z"
        "dumbbell" -> "M7 6a1.5 1.5 0 0 1 3 0v12a1.5 1.5 0 0 1 -3 0zM14 6a1.5 1.5 0 0 1 3 0v12a1.5 1.5 0 0 1 -3 0z"
        "robot" -> "M8 8h8a4 4 0 0 1 4 4v3a4 4 0 0 1 -4 4h-8a4 4 0 0 1 -4 -4v-3a4 4 0 0 1 4 -4z"
        else -> ""
    }
}

/** Read once: every screen carries many, and reading them again at each change of tab is what makes it late. */
private val drawn = HashMap<String, androidx.compose.ui.graphics.Path>()
private fun pathOf(text: String) = drawn.getOrPut(text) { PathParser().parsePathString(text).toPath() }

@Composable
fun Icon(path: String, color: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
    val parsed = pathOf(path)
    Canvas(modifier.size(size)) {
        val k = this.size.width / 24f
        scale(k, k, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            drawPath(parsed, color, style = Stroke(width = 2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

/** The icon of an area: its line, over its own shape in a soft fill. */
@Composable
fun AreaIcon(icon: String?, color: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
    val body = pathOf(I.areaFill(icon))
    Icon(I.area(icon), color, size, modifier.drawBehind {
        val k = this.size.width / 24f
        scale(k, k, pivot = androidx.compose.ui.geometry.Offset.Zero) { drawPath(body, color, alpha = .24f) }
    })
}

@Composable
fun Card(modifier: Modifier = Modifier, big: Boolean = false, color: Color = C.card, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(if (big) 28.dp else 22.dp)
    Column(
        modifier.fillMaxWidth()
            .shadow(if (big) 8.dp else 1.dp, shape, ambientColor = Color(0x14000000), spotColor = Color(0x14000000))
            .clip(shape).background(color),
        content = content,
    )
}

@Composable
fun Divider() = Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(C.line))

/** Text with an icon before it, centered: what every button carries. */
@Composable
private fun ButtonLabel(text: String, icon: String?, color: Color, style: TextStyle) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) { Icon(icon, color, 22.dp); GapW(10.dp) }
        Text(text, Modifier.weight(1f, fill = false), style = style, color = color, textAlign = TextAlign.Center, maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}

/** The name of something that is only a drawing, for whoever listens to the screen. */
fun Modifier.named(name: String): Modifier = semantics { contentDescription = name }

/**
 * The main button: one per screen. Off, it still answers the touch when
 * there is something to say about why (`whyOff`).
 */
@Composable
fun MainButton(text: String, enabled: Boolean = true, color: Color = C.ink, icon: String? = null,
               modifier: Modifier = Modifier, whyOff: (() -> Unit)? = null, onClick: () -> Unit) {
    Box(
        modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp).clip(RoundedCornerShape(18.dp))
            .background(if (enabled) color else C.line)
            .clickable(enabled = enabled || whyOff != null) { if (enabled) onClick() else whyOff?.invoke() }.padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) { ButtonLabel(text, icon, if (enabled) Color.White else C.soft, T.button) }
}

/**
 * A white button: the second way out. On a white sheet it carries a thin edge
 * to be seen; on the gray background (`edge = false`) white is enough. Red if something is lost.
 */
@Composable
fun EdgeButton(text: String, color: Color = C.ink, icon: String? = null, modifier: Modifier = Modifier, edge: Boolean = true, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp).clip(shape).background(C.card)
            .then(if (edge) Modifier.border(2.dp, if (color == C.ink) C.line else color, shape) else Modifier).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) { ButtonLabel(text, icon, color, T.button) }
}

/** Secondary button and chips. Off: lighter, and the touch only says why. */
@Composable
fun Chip(text: String, selected: Boolean = false, modifier: Modifier = Modifier, icon: String? = null,
         enabled: Boolean = true, color: Color = C.bg, pad: Dp = 14.dp, onClick: () -> Unit) {
    val ink = if (selected) Color.White else if (enabled) C.ink else C.hint.copy(alpha = 0.6f)
    Box(
        modifier.defaultMinSize(minHeight = 48.dp).clip(RoundedCornerShape(14.dp))
            .background(if (selected) C.ink else if (enabled) color else color.copy(alpha = 0.6f))
            .clickable(onClick = onClick).padding(horizontal = pad),
        contentAlignment = Alignment.Center,
    ) { ButtonLabel(text, icon, ink, T.second.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp)) }
}

/** Text only. Red if it deletes. */
@Composable
fun Quiet(text: String, color: Color = C.ink, modifier: Modifier = Modifier, icon: String? = null, onClick: () -> Unit) {
    Box(modifier.defaultMinSize(minHeight = 48.dp).clickable(onClick = onClick).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text, style = T.second, fontWeight = FontWeight.Bold, color = color, textAlign = TextAlign.Center)
            if (icon != null) { GapW(6.dp); Icon(icon, color, 20.dp) }
        }
    }
}

/** "Ver 7 más ⌄": a quiet line, centered, that unfolds something here. */
@Composable
fun Unfold(text: String, open: Boolean, onClick: () -> Unit) =
    Quiet(text, C.soft, Modifier.fillMaxWidth(), if (open) I.up else I.down, onClick)

/** A person, as a dark circle with their initial. */
@Composable
fun Avatar(name: String, size: Dp = 44.dp, letters: Int = 1, modifier: Modifier = Modifier) {
    Box(modifier.size(size).clip(CircleShape).background(C.ink), contentAlignment = Alignment.Center) {
        Text(name.trim().take(letters).replaceFirstChar { it.uppercase() }.ifEmpty { "?" }, style = T.row, color = Color.White,
            fontSize = (size.value * 0.38f).sp)
    }
}

/** A round mark: done (green check) or waiting (yellow clock). */
@Composable
fun StateMark(done: Boolean) {
    Box(Modifier.size(36.dp).clip(CircleShape).background(if (done) C.done else C.streakBg), contentAlignment = Alignment.Center) {
        Icon(if (done) I.check else I.clock, if (done) Color.White else C.streakInk, 20.dp)
    }
}

/** The party of a goal met: some paper falls over the screen and it is over. It takes no touches. */
@Composable
fun Confetti(onEnd: () -> Unit) {
    val t = remember { androidx.compose.animation.core.Animatable(0f) }
    val pieces = remember { kotlin.random.Random(System.nanoTime()).let { r -> List(70) { FloatArray(6) { r.nextFloat() } } } }
    val colors = remember { listOf(C.done, Color(0xFFF59E0B), Color(0xFF1D4ED8), Color(0xFFBE185D), Color(0xFF6D28D9)) }
    androidx.compose.runtime.LaunchedEffect(Unit) { t.animateTo(1f, tween(2200, easing = androidx.compose.animation.core.LinearEasing)); onEnd() }
    Canvas(Modifier.fillMaxSize()) {
        val w = 9.dp.toPx()
        pieces.forEachIndexed { i, p ->
            val at = (t.value * 1.5f - p[0] * 0.5f).coerceIn(0f, 1f)   // each one leaves at its own moment
            if (at > 0f && at < 1f) {
                val x = size.width * p[1] + kotlin.math.sin(at * 9f + p[2] * 6f) * 22.dp.toPx()
                val y = -w + (size.height * (0.55f + 0.45f * p[3])) * at * (0.6f + 0.4f * at)
                rotate(360f * (p[4] * 2f - 1f) * at * 2f, androidx.compose.ui.geometry.Offset(x, y)) {
                    drawRect(colors[i % colors.size].copy(alpha = 1f - at * at), androidx.compose.ui.geometry.Offset(x - w / 2, y - w / 4), androidx.compose.ui.geometry.Size(w, w * (0.4f + 0.5f * p[5])))
                }
            }
        }
    }
}

/** The circle of a task: its edge says the priority. Touched, it fills and its check grows (150 ms) before the row leaves. */
@Composable
fun Checkbox(priority: Int, done: Boolean, name: String, onClick: () -> Unit) {
    val quick = androidx.compose.animation.core.tween<Float>(150)
    val full by androidx.compose.animation.core.animateFloatAsState(if (done) 1f else 0f, quick, label = "check")
    val color = androidx.compose.ui.graphics.lerp(priorityColor(priority), C.done, full)
    Box(Modifier.size(48.dp).named(if (priority < 4 && !done) "$name. Prioridad ${priorityName(priority).lowercase()}" else name).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Box(Modifier.size(26.dp).clip(CircleShape).background(androidx.compose.ui.graphics.lerp(priorityFill(priority), C.done, full)).border(2.5.dp, color, CircleShape), contentAlignment = Alignment.Center) {
            if (full > 0f) Icon(I.check, Color.White, 18.dp, Modifier.scale(full))
        }
    }
}

/** The keyboard is open: what is not the list nor the field gives them its room. */
val LocalWriting = androidx.compose.runtime.compositionLocalOf { false }

/** What the app has to say on every screen (no connection, an alarm that cannot ring): it goes under the title. */
val LocalBanner = androidx.compose.runtime.compositionLocalOf<@Composable () -> Unit> { {} }

/**
 * What tells one screen from another at a glance: the color behind it, its
 * accent, and Teki doing something else in each. The accent is only for what
 * says where you are: never a row nor a circle, where colors mean areas and priorities.
 */
enum class Place(val bg: Color, val accent: Color, val art: Int? = null) {
    Hoy(C.bg, Color(0xFF3447C9), R.drawable.teki_hoy),
    Inbox(Color(0xFFF0ECF8), Color(0xFF6B3FC4), R.drawable.teki_inbox),
    Semana(Color(0xFFE4F1F4), Color(0xFF0B6E83), R.drawable.teki_semana),
    Habitos(Color(0xFFEAF4E4), Color(0xFF3A7420)),
    Racha(Color(0xFFF8F1DE), Color(0xFF8A5A00), R.drawable.teki_racha),
    Day(Color(0xFFEEF5F6), Color(0xFF0B6E83)),
    Other(C.bg, C.ink),
}

/** The drawings, kept once read: coming back to a screen never waits for one. `warm` reads them all before they are asked for. */
object Art {
    private val read = java.util.concurrent.ConcurrentHashMap<Int, androidx.compose.ui.graphics.ImageBitmap>()
    fun of(c: android.content.Context, id: Int) = read.getOrPut(id) { android.graphics.BitmapFactory.decodeResource(c.resources, id).asImageBitmap() }
    fun warm(c: android.content.Context) { kotlin.concurrent.thread(priority = Thread.MIN_PRIORITY) { (Place.entries.mapNotNull { it.art } + listOf(R.drawable.teki_listo, R.drawable.teki_libre, R.drawable.teki_vacio)).forEach { of(c, it) } } }
}

/** One of them. Only a drawing: whoever listens to the screen is told by the words beside it. */
@Composable
private fun Drawing(id: Int, size: Dp) = androidx.compose.foundation.Image(Art.of(androidx.compose.ui.platform.LocalContext.current, id), null, Modifier.size(size))

/** Teki with nothing to do yet: a screen that is empty says it with a drawing, not with a void. */
@Composable
fun Empty(art: Int, title: String, text: String) {
    if (LocalWriting.current) return   // the keyboard needs the room
    Column(Modifier.fillMaxWidth().padding(top = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Drawing(art, 180.dp)
        Gap(8.dp)
        Text(title, style = T.first, textAlign = TextAlign.Center)
        Gap(4.dp)
        Text(text, Modifier.padding(horizontal = 24.dp), style = T.second.copy(fontSize = 16.sp, lineHeight = 22.sp), textAlign = TextAlign.Center)
    }
}

/** `art`: the drawing of this screen. It leaves while writing, and with big letters: the words go first. `under`: what goes in the place of `sub`. */
@Composable
fun Header(title: String, sub: String? = null, onBack: (() -> Unit)? = null, art: Int? = null, under: (@Composable () -> Unit)? = null, trailing: @Composable () -> Unit = {}) {
    Column {
        HeaderRow(title, sub, onBack, art.takeIf { !LocalWriting.current && LocalDensity.current.fontScale <= 1.15f }, under, trailing)
        LocalBanner.current()
    }
}

@Composable
private fun HeaderRow(title: String, sub: String?, onBack: (() -> Unit)?, art: Int?, under: (@Composable () -> Unit)?, trailing: @Composable () -> Unit) {
    val narrow = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 380
    Row(if (art != null) Modifier.fillMaxWidth().defaultMinSize(minHeight = 96.dp).padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 4.dp)
        else Modifier.fillMaxWidth().padding(start = if (onBack != null) 4.dp else 16.dp, end = 12.dp, top = 12.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (art != null) { androidx.compose.animation.Crossfade(art, animationSpec = tween(200), label = "art") { Drawing(it, if (narrow) 68.dp else 88.dp) }; GapW() }
        if (onBack != null) {
            Box(Modifier.size(48.dp).named("Atrás").clickable(onClick = onBack), contentAlignment = Alignment.Center) { Icon(I.back, C.ink) }
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = if (onBack != null) T.inner else T.screen, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (under != null) under()
            else if (sub != null) Text(sub, style = T.second, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        trailing()
    }
}

/** A row of a settings list: icon in a gray square, name, value, and the arrow. */
@Composable
fun SettingRow(icon: String, text: String, value: String? = null, color: Color = C.ink, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().defaultMinSize(minHeight = 64.dp).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(C.bg), contentAlignment = Alignment.Center) { Icon(icon, color, 22.dp) }
        GapW(14.dp)
        Text(text, Modifier.weight(1f), style = T.row, color = color)
        if (value != null) { Text(value, style = T.second, maxLines = 1); GapW(8.dp) }
        Icon(I.next, C.soft, 20.dp)
    }
}

/** A soft red box: something did not happen. */
@Composable
fun Warning(text: String, icon: String? = null, content: @Composable ColumnScope.() -> Unit = {}) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(C.dangerBg).padding(14.dp)) {
        if (icon != null) { Icon(icon, C.dangerInk, 22.dp); GapW(10.dp) }
        Column(Modifier.weight(1f)) {
            Text(text, style = T.second, color = C.dangerInk, fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

/** How far to a side a row has to go. A part of a narrow screen; never a long trip on a tablet. */
fun awayAt(width: Float, most: Float): Float = minOf(width * 0.4f, most)

/**
 * A row that moves with the finger: to the left it is deleted, to the right it
 * is focused on. Behind it, what will happen; it turns strong when letting go
 * is enough. Only how far it went counts: a quick graze while scrolling comes
 * back. `onAway` false: it could not go, and it comes back too.
 */
@Composable
fun SwipeRow(enabled: Boolean, onAway: () -> Boolean, onFocus: () -> Unit, content: @Composable () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val most = with(LocalDensity.current) { 160.dp.toPx() }
    var x by remember { mutableFloatStateOf(0f) }
    var width by remember { mutableIntStateOf(0) }
    var settling by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val side by remember { derivedStateOf { if (x < 0f) -1 else if (x > 0f) 1 else 0 } }
    val enough by remember(most) { derivedStateOf { width > 0 && kotlin.math.abs(x) >= awayAt(width.toFloat(), most) } }
    Box(Modifier.onSizeChanged { width = it.width }.clipToBounds().draggable(
        rememberDraggableState { d ->
            val before = enough
            x = (x + d).coerceIn(-width.toFloat(), width.toFloat())
            if (enough && !before) haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
        },
        Orientation.Horizontal, enabled = enabled,
        onDragStarted = { settling?.cancel() },
        onDragStopped = {
            val to = if (enough && x < 0f && onAway()) -width.toFloat() else 0f
            if (enough && x > 0f) onFocus()
            settling = scope.launch {
                animate(x, to, animationSpec = tween(180)) { v, _ -> x = v }
                if (to < 0f) { kotlinx.coroutines.delay(400); x = 0f }   // still here: it could not be deleted, and it is seen again
            }
        },
    )) {
        if (side < 0) Row(Modifier.matchParentSize().background(if (enough) C.danger else C.dangerBg).padding(horizontal = 20.dp), Arrangement.End, Alignment.CenterVertically) {
            val ink = if (enough) Color.White else C.dangerInk
            Text("Eliminar", style = T.second, fontWeight = FontWeight.Bold, color = ink); GapW(); Icon(I.trash, ink, 22.dp)
        }
        if (side > 0) Row(Modifier.matchParentSize().background(if (enough) C.ink else C.line).padding(horizontal = 20.dp), Arrangement.Start, Alignment.CenterVertically) {
            val ink = if (enough) Color.White else C.ink
            Icon(I.play, ink, 22.dp); GapW(); Text("Enfocarme", style = T.second, fontWeight = FontWeight.Bold, color = ink)
        }
        Box(Modifier.offset { androidx.compose.ui.unit.IntOffset(x.toInt(), 0) }.background(C.card)) { content() }
    }
}

@OptIn(ExperimentalFoundationApi::class)
fun Modifier.tap(onHold: (() -> Unit)? = null, onClick: () -> Unit): Modifier = combinedClickable(onLongClickLabel = if (onHold != null) "Más opciones" else null, onLongClick = onHold ?: onClick, onClick = onClick)

@Composable
fun Gap(h: Dp = 12.dp) = Spacer(Modifier.height(h))

@Composable
fun GapW(w: Dp = 8.dp) = Spacer(Modifier.width(w))

/** "09:00" → "9:00 am". */
fun clock(hhmm: String): String {
    val (h, m) = hhmm.split(":").map { it.toInt() }
    val h12 = if (h % 12 == 0) 12 else h % 12
    return "$h12:${m.toString().padStart(2, '0')} ${if (h < 12) "am" else "pm"}"
}

/** A priority is a color, like a traffic light: red, orange, yellow. 4 is the usual one: it says nothing. */
fun priorityColor(p: Int): Color = when (p) { 1 -> Color(0xFFDC2626); 2 -> Color(0xFFEA580C); 3 -> Color(0xFFCA8A04); else -> C.soft }
/** Inside its circle: what makes it seen from far. */
fun priorityFill(p: Int): Color = when (p) { 1 -> Color(0xFFFCA5A5); 2 -> Color(0xFFFDBA74); 3 -> Color(0xFFFDE047); else -> C.card }
/** The same circle the task carries, where it is only said. */
@Composable
fun PriorityDot(p: Int, size: Dp = 18.dp, modifier: Modifier = Modifier) = Box(modifier.size(size).clip(CircleShape).background(priorityFill(p)).border(if (size < 14.dp) 1.5.dp else 2.5.dp, priorityColor(p), CircleShape))
/** Its name, where it is chosen and for whoever listens to the screen. */
fun priorityName(p: Int): String = when (p) { 1 -> "Urgente"; 2 -> "Alta"; 3 -> "Media"; else -> "Normal" }

/** Minutes of the day → "9:00 am". */
fun clockAt(minutes: Int) = clock("%02d:%02d".format(minutes / 60 % 24, minutes % 60))

private val weekdays = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
private val months = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")

/** "Mié 23". */
fun shortDay(day: String): String = LocalDate.parse(day).let { "${weekdays[it.dayOfWeek.value - 1]} ${it.dayOfMonth}" }

private val longMonths = listOf("enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre")

/** "domingo 27 de diciembre". */
fun longDate(day: String): String = "${dayName(day)} de ${longMonths[LocalDate.parse(day).monthValue - 1]}"

/** "21 – 27 de diciembre", "28 de diciembre – 3 de enero". */
fun weekRange(monday: LocalDate): String = monday.plusDays(6).let { end ->
    val last = "${end.dayOfMonth} de ${longMonths[end.monthValue - 1]}"
    if (end.month == monday.month) "${monday.dayOfMonth} – $last" else "${monday.dayOfMonth} de ${longMonths[monday.monthValue - 1]} – $last"
}

/** "28 dic – 3 ene": the same, where there is little room. */
fun shortRange(monday: LocalDate): String = monday.plusDays(6).let { end ->
    "${monday.dayOfMonth}${if (end.month == monday.month) "" else " " + months[monday.monthValue - 1]} – ${end.dayOfMonth} ${months[end.monthValue - 1]}"
}

/** Which week it is, from this one: said with words, since all of them look the same. */
fun weekName(shift: Int): String = when {
    shift == 0 -> "Esta semana"
    shift == -1 -> "La pasada"
    shift == 1 -> "La próxima"
    shift < 0 -> "Hace ${-shift} semanas"
    else -> "En $shift semanas"
}

/** "Mié 23 dic". */
fun headerDate(day: String): String = LocalDate.parse(day).let { "${shortDay(day)} ${months[it.monthValue - 1]}" }

/** "Hoy", "Mañana", "Jue 31 dic". */
fun dayLabel(day: String, today: LocalDate): String = when (day) { today.toString() -> "Hoy"; today.plusDays(1).toString() -> "Mañana"; else -> headerDate(day) }

val rowArrangement = Arrangement.spacedBy(8.dp)
