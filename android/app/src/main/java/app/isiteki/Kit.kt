package app.isiteki

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Colors, type and pieces from docs/04-diseno.md. Nothing here decides anything.

object C {
    val bg = Color(0xFFECEFF5)
    val card = Color.White
    val ink = Color(0xFF111827)
    val soft = Color(0xFF4B5565)
    val hint = Color(0xFF5B6475)
    val line = Color(0xFFDDE2EA)
    val streakBg = Color(0xFFFFE7A3)
    val streakInk = Color(0xFF3D2600)
    val done = Color(0xFF15803D)
    val doneBg = Color(0xFFD3F5DE)
    val doneInk = Color(0xFF14532D)
    val danger = Color(0xFFB42318)
}

data class Tone(val strong: Color, val text: Color, val soft: Color)

fun tone(color: String?): Tone = when (color) {
    "blue" -> Tone(Color(0xFF1D4ED8), Color(0xFF1D4ED8), Color(0xFFDBE7FF))
    "orange" -> Tone(Color(0xFFC2410C), Color(0xFF9A3412), Color(0xFFFFE4CC))
    "green" -> Tone(Color(0xFF15803D), Color(0xFF166534), Color(0xFFD3F5DE))
    "purple" -> Tone(Color(0xFF6D28D9), Color(0xFF5B21B6), Color(0xFFE9DDFF))
    "pink" -> Tone(Color(0xFFBE185D), Color(0xFF9D174D), Color(0xFFFCE7F3))
    "teal" -> Tone(Color(0xFF0F766E), Color(0xFF115E59), Color(0xFFCCFBF1))
    else -> Tone(Color(0xFF4B5565), Color(0xFF4B5565), Color(0xFFE2E6EE))
}

// Plus Jakarta Sans (SIL Open Font License, see android/licenses). One
// variable file; the four weights the design uses.
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val Jakarta = androidx.compose.ui.text.font.FontFamily(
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
    val small = TextStyle(fontFamily = Jakarta, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium, color = C.soft)
}

// Tabler icons, as strokes. Only the ones used.
object I {
    const val check = "M5 12l5 5l10 -10"
    const val plus = "M12 5v14M5 12h14"
    const val back = "M15 6l-6 6l6 6"
    const val next = "M9 6l6 6l-6 6"
    const val close = "M18 6l-12 12M6 6l12 12"
    const val dots = "M12 12m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0M12 5m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0M12 19m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0"
    const val sun = "M12 12m-4 0a4 4 0 1 0 8 0a4 4 0 1 0 -8 0M3 12h1M12 3v1M20 12h1M12 20v1M5.6 5.6l.7 .7M18.4 5.6l-.7 .7M17.7 17.7l.7 .7M6.3 17.7l-.7 .7"
    const val inbox = "M4 6a2 2 0 0 1 2 -2h12a2 2 0 0 1 2 2v12a2 2 0 0 1 -2 2h-12a2 2 0 0 1 -2 -2zM4 13h3l3 3h4l3 -3h3"
    const val flame = "M12 12c2 -2.96 0 -7 -1 -8c0 3.038 -1.773 4.741 -3 6c-1.226 1.26 -2 3.24 -2 5a6 6 0 1 0 12 0c0 -1.532 -1.056 -3.94 -2 -5c-1.786 3 -2.791 3 -4 2z"
    const val sunrise = "M3 17h1M20 17h1M5.6 10.6l.7 .7M18.4 10.6l-.7 .7M8 17a4 4 0 0 1 8 0M3 21h18M12 9v-6l3 3M9 6l3 -3"
    const val tag = "M7.5 7.5m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0M3 6v5.172a2 2 0 0 0 .586 1.414l7.71 7.71a2.41 2.41 0 0 0 3.408 0l5.592 -5.592a2.41 2.41 0 0 0 0 -3.408l-7.71 -7.71a2 2 0 0 0 -1.414 -.586h-5.172a3 3 0 0 0 -3 3z"
    const val briefcase = "M3 9a2 2 0 0 1 2 -2h14a2 2 0 0 1 2 2v9a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2zM8 7v-2a2 2 0 0 1 2 -2h4a2 2 0 0 1 2 2v2M12 12v.01M3 13a20 20 0 0 0 18 0"
    const val rocket = "M4 13a8 8 0 0 1 7 7a6 6 0 0 0 3 -5a9 9 0 0 0 6 -8a3 3 0 0 0 -3 -3a9 9 0 0 0 -8 6a6 6 0 0 0 -5 3M7 14a6 6 0 0 0 -3 6a6 6 0 0 0 6 -3M15 9m-1 0a1 1 0 1 0 2 0a1 1 0 1 0 -2 0"
    const val coin = "M12 12m-9 0a9 9 0 1 0 18 0a9 9 0 1 0 -18 0M14.8 9a2 2 0 0 0 -1.8 -1h-2a2 2 0 1 0 0 4h2a2 2 0 1 1 0 4h-2a2 2 0 0 1 -1.8 -1M12 7v10"
    const val heart = "M19.5 12.572l-7.5 7.428l-7.5 -7.428a5 5 0 1 1 7.5 -6.566a5 5 0 1 1 7.5 6.572"
    const val home = "M5 12h-2l9 -9l9 9h-2M5 12v7a2 2 0 0 0 2 2h10a2 2 0 0 0 2 -2v-7M9 21v-6a2 2 0 0 1 2 -2h2a2 2 0 0 1 2 2v6"
    const val book = "M3 19a9 9 0 0 1 9 0a9 9 0 0 1 9 0M3 6a9 9 0 0 1 9 0a9 9 0 0 1 9 0M3 6v13M12 6v13M21 6v13"

    fun area(icon: String?) = when (icon) {
        "briefcase" -> briefcase; "rocket" -> rocket; "coin" -> coin
        "heart" -> heart; "home" -> home; "book" -> book; else -> tag
    }
}

@Composable
fun Icon(path: String, color: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
    val parsed = remember(path) { PathParser().parsePathString(path).toPath() }
    Canvas(modifier.size(size)) {
        val k = this.size.width / 24f
        scale(k, k, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            drawPath(parsed, color, style = Stroke(width = 2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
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

/** The main button: one per screen. */
@Composable
fun MainButton(text: String, enabled: Boolean = true, color: Color = C.ink, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(18.dp))
            .background(if (enabled) color else C.line)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = T.button, color = if (enabled) Color.White else C.soft) }
}

/** Secondary button and chips. */
@Composable
fun Chip(text: String, selected: Boolean = false, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.defaultMinSize(minHeight = 48.dp).clip(RoundedCornerShape(14.dp))
            .background(if (selected) C.ink else C.bg).clickable(onClick = onClick).padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = T.second, fontWeight = FontWeight.Bold, color = if (selected) Color.White else C.ink, maxLines = 1) }
}

/** Text only. Red if it deletes. */
@Composable
fun Quiet(text: String, color: Color = C.ink, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.defaultMinSize(minHeight = 48.dp).clickable(onClick = onClick).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
        Text(text, style = T.second, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun AreaBadge(area: Area?, size: Dp = 40.dp, modifier: Modifier = Modifier) {
    val t = tone(area?.color)
    Box(modifier.size(size).clip(RoundedCornerShape(13.dp)).background(t.soft), contentAlignment = Alignment.Center) {
        Icon(I.area(area?.icon), t.text, 22.dp)
    }
}

@Composable
fun Checkbox(color: Color, enabled: Boolean, onClick: () -> Unit) {
    Box(Modifier.size(48.dp).clickable(enabled = enabled, onClick = onClick), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(26.dp).clip(RoundedCornerShape(10.dp)).background(if (enabled) color else C.line)
                .padding(2.dp).clip(RoundedCornerShape(8.dp)).background(C.card)
        )
    }
}

@Composable
fun Header(title: String, sub: String? = null, onBack: (() -> Unit)? = null, trailing: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(start = if (onBack != null) 4.dp else 16.dp, end = 12.dp, top = 12.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            Box(Modifier.size(48.dp).clickable(onClick = onBack), contentAlignment = Alignment.Center) { Icon(I.back, C.ink) }
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = if (onBack != null) T.inner else T.screen, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (sub != null) Text(sub, style = T.second)
        }
        trailing()
    }
}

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

fun Task.whenText(): String {
    val start = startTime ?: return "Sin hora"
    val d = durationMin ?: return clock(start)
    val (h, m) = start.split(":").map { it.toInt() }
    val end = h * 60 + m + d
    return "${clock(start)}–${clock("${end / 60 % 24}:${end % 60}")}"
}

val rowArrangement = Arrangement.spacedBy(8.dp)
