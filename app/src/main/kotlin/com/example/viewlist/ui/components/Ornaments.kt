package com.example.viewlist.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.viewlist.ui.theme.AirCyan
import com.example.viewlist.ui.theme.Gold
import com.example.viewlist.ui.theme.MoonCream
import com.example.viewlist.ui.theme.SakuraPetal
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ═══════════════════════════════════════════════════════════════════════════
//  Small hand-drawn motifs shared by every screen:
//   • star / sparkle      — Sakura's Star Wand, Sailor Moon's starlight
//   • crescent            — Sailor Moon
//   • sakura blossom      — Cardcaptor Sakura
//   • wind swirl / emblem — Avatar air nomads (Aang)
//   • magic circle        — Clow / Sakura card circles, Frieren's spell rings
// ═══════════════════════════════════════════════════════════════════════════

fun DrawScope.drawStar(center: Offset, outerRadius: Float, color: Color, alpha: Float = 1f) {
    val inner = outerRadius * 0.4f
    val path = Path()
    for (i in 0 until 10) {
        val angle = (i * PI / 5 - PI / 2).toFloat()
        val r = if (i % 2 == 0) outerRadius else inner
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color.copy(alpha = alpha))
}

/** Four-point twinkle with concave sides. */
fun DrawScope.drawSparkle(center: Offset, radius: Float, color: Color, alpha: Float = 1f) {
    val k = radius * 0.14f
    val (cx, cy) = center
    val path = Path().apply {
        moveTo(cx, cy - radius)
        quadraticBezierTo(cx + k, cy - k, cx + radius, cy)
        quadraticBezierTo(cx + k, cy + k, cx, cy + radius)
        quadraticBezierTo(cx - k, cy + k, cx - radius, cy)
        quadraticBezierTo(cx - k, cy - k, cx, cy - radius)
        close()
    }
    drawCircle(
        brush  = Brush.radialGradient(
            listOf(color.copy(alpha = alpha * 0.35f), Color.Transparent),
            center = center, radius = radius * 0.9f,
        ),
        radius = radius * 0.9f, center = center,
    )
    drawPath(path, color = color.copy(alpha = alpha))
}

fun DrawScope.drawCrescent(center: Offset, radius: Float, color: Color, alpha: Float = 1f, glow: Boolean = true) {
    if (glow) {
        drawCircle(
            brush  = Brush.radialGradient(
                listOf(color.copy(alpha = alpha * 0.28f), Color.Transparent),
                center = center, radius = radius * 2.1f,
            ),
            radius = radius * 2.1f, center = center,
        )
    }
    val disc = Path().apply {
        addOval(androidx.compose.ui.geometry.Rect(center, radius))
    }
    val bite = Path().apply {
        addOval(androidx.compose.ui.geometry.Rect(center + Offset(radius * 0.42f, -radius * 0.26f), radius * 0.86f))
    }
    val moon = Path().apply { op(disc, bite, PathOperation.Difference) }
    drawPath(moon, color = color.copy(alpha = alpha))
}

/** One notched sakura petal pointing up from [center]. */
private fun petalPath(center: Offset, r: Float): Path = Path().apply {
    val (cx, cy) = center
    moveTo(cx, cy)
    cubicTo(cx - r * 0.55f, cy - r * 0.25f, cx - r * 0.52f, cy - r * 0.85f, cx - r * 0.14f, cy - r)
    lineTo(cx, cy - r * 0.80f)
    lineTo(cx + r * 0.14f, cy - r)
    cubicTo(cx + r * 0.52f, cy - r * 0.85f, cx + r * 0.55f, cy - r * 0.25f, cx, cy)
    close()
}

fun DrawScope.drawPetal(center: Offset, radius: Float, rotation: Float, color: Color, alpha: Float = 1f) {
    rotate(rotation, pivot = center) {
        drawPath(petalPath(center + Offset(0f, radius * 0.5f), radius), color = color.copy(alpha = alpha))
    }
}

fun DrawScope.drawBlossom(center: Offset, radius: Float, color: Color, alpha: Float = 1f, rotation: Float = 0f) {
    val petal = petalPath(center, radius)
    for (i in 0 until 5) {
        rotate(rotation + i * 72f, pivot = center) {
            drawPath(petal, color = color.copy(alpha = alpha))
        }
    }
    drawCircle(color = Gold.copy(alpha = alpha), radius = radius * 0.16f, center = center)
}

/** A gust: a straight-ish tail that curls into an inward spiral. */
fun DrawScope.drawWindSwirl(
    center: Offset,
    radius: Float,
    tail: Float,
    color: Color,
    alpha: Float = 1f,
    strokeWidth: Float = radius * 0.22f,
) {
    val path = Path()
    path.moveTo(center.x - tail, center.y + radius)
    path.lineTo(center.x, center.y + radius)
    val steps = 48
    for (i in 1..steps) {
        val t = i / steps.toFloat()
        val angle = PI / 2 - t * 2.1 * PI
        val r = radius * (1f - 0.78f * t)
        path.lineTo(center.x + r * cos(angle).toFloat(), center.y + r * sin(angle).toFloat())
    }
    drawPath(
        path, color = color.copy(alpha = alpha),
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
    )
}

/** Ring with three wind arms spiralling out of the centre (air nomad–style emblem). */
fun DrawScope.drawAirEmblem(center: Offset, radius: Float, color: Color, alpha: Float = 1f, rotation: Float = 0f) {
    val stroke = Stroke(width = radius * 0.11f, cap = StrokeCap.Round)
    drawCircle(color = color.copy(alpha = alpha), radius = radius, center = center, style = stroke)
    for (k in 0 until 3) {
        val base = rotation * PI / 180 + k * 2 * PI / 3
        val arm = Path()
        val steps = 32
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val angle = base + t * 1.25 * PI
            val r = radius * 0.80f * t
            val x = center.x + r * cos(angle).toFloat()
            val y = center.y + r * sin(angle).toFloat()
            if (i == 0) arm.moveTo(x, y) else arm.lineTo(x, y)
        }
        drawPath(arm, color = color.copy(alpha = alpha), style = stroke)
    }
}

/** Card-style magic circle: double ring, tick marks, a five-point star, sun & moon glyphs. */
fun DrawScope.drawMagicCircle(center: Offset, radius: Float, color: Color, alpha: Float = 1f, rotation: Float = 0f) {
    val c = color.copy(alpha = alpha)
    val thin = Stroke(width = radius * 0.018f)
    val inner = radius * 0.84f
    rotate(rotation, pivot = center) {
        drawCircle(c, radius, center, style = Stroke(width = radius * 0.03f))
        drawCircle(c, inner, center, style = thin)
        for (i in 0 until 36) {
            val a = i * 2 * PI / 36
            val r1 = if (i % 3 == 0) inner else radius * 0.90f
            drawLine(
                c,
                Offset(center.x + r1 * cos(a).toFloat(), center.y + r1 * sin(a).toFloat()),
                Offset(center.x + radius * 0.97f * cos(a).toFloat(), center.y + radius * 0.97f * sin(a).toFloat()),
                strokeWidth = radius * 0.014f,
            )
        }
        // Five-point star inscribed in the inner ring
        val star = Path()
        for (i in 0..5) {
            val a = -PI / 2 + (i * 2 % 5) * 2 * PI / 5
            val x = center.x + inner * cos(a).toFloat()
            val y = center.y + inner * sin(a).toFloat()
            if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
        }
        drawPath(star, c, style = thin)
        drawCircle(c, inner * 0.38f, center, style = thin)
        // Sun (top) and moon (bottom) glyphs between the rings' star points
        val glyphR = radius * 0.07f
        drawCircle(c, glyphR, Offset(center.x, center.y - inner * 0.62f))
        drawCrescent(Offset(center.x, center.y + inner * 0.62f), glyphR * 1.2f, color, alpha, glow = false)
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  Composables
// ═══════════════════════════════════════════════════════════════════════════

/** Little symbol per category: blossom, star, wind, crescent, sparkle (null → magic circle). */
@Composable
fun CategoryEmblem(category: String?, color: Color, modifier: Modifier = Modifier, alpha: Float = 1f) {
    Canvas(modifier) {
        val r = size.minDimension / 2f
        val c = center
        when (category) {
            "Аніме"      -> drawBlossom(c, r * 0.95f, color, alpha)
            "Фільм"      -> drawStar(c, r, color, alpha)
            "Мультфільм" -> drawWindSwirl(c + Offset(r * 0.3f, -r * 0.1f), r * 0.62f, r * 0.9f, color, alpha)
            "Серіал"     -> drawCrescent(c, r * 0.85f, color, alpha, glow = false)
            "Інше"       -> drawSparkle(c, r, color, alpha)
            else         -> drawMagicCircle(c, r * 0.95f, color, alpha)
        }
    }
}

/** Gilded hairline that fades at both ends, with a twinkle in the middle. */
@Composable
fun OrnamentDivider(modifier: Modifier = Modifier, color: Color = Gold, alpha: Float = 0.55f) {
    Canvas(modifier.fillMaxWidth().height(14.dp)) {
        val y = size.height / 2f
        val gap = size.height * 0.9f
        val line = Brush.horizontalGradient(
            listOf(Color.Transparent, color.copy(alpha = alpha), color.copy(alpha = alpha)),
            startX = 0f, endX = center.x,
        )
        drawLine(line, Offset(0f, y), Offset(center.x - gap, y), strokeWidth = 1.dp.toPx())
        drawLine(
            Brush.horizontalGradient(
                listOf(color.copy(alpha = alpha), color.copy(alpha = alpha), Color.Transparent),
                startX = center.x, endX = size.width,
            ),
            Offset(center.x + gap, y), Offset(size.width, y), strokeWidth = 1.dp.toPx(),
        )
        drawSparkle(Offset(center.x, y), size.height * 0.5f, color, (alpha + 0.3f).coerceAtMost(1f))
        drawCircle(color.copy(alpha = alpha), 1.6.dp.toPx(), Offset(center.x - gap * 1.6f, y))
        drawCircle(color.copy(alpha = alpha), 1.6.dp.toPx(), Offset(center.x + gap * 1.6f, y))
    }
}

/** Slowly turning magic circle with a crescent, petals and a gust — used for empty states. */
@Composable
fun MagicCircle(modifier: Modifier = Modifier, color: Color = Gold) {
    val transition = rememberInfiniteTransition(label = "magic-circle")
    val angle by transition.animateFloat(
        initialValue  = 0f,
        targetValue   = 360f,
        animationSpec = infiniteRepeatable(tween(60_000, easing = LinearEasing), RepeatMode.Restart),
        label         = "angle",
    )
    val pulse by transition.animateFloat(
        initialValue  = 0.55f,
        targetValue   = 0.9f,
        animationSpec = infiniteRepeatable(tween(2_400), RepeatMode.Reverse),
        label         = "pulse",
    )
    Canvas(modifier) {
        val r = size.minDimension / 2f * 0.86f
        drawCircle(
            brush  = Brush.radialGradient(listOf(color.copy(alpha = 0.10f), Color.Transparent), center, r * 1.15f),
            radius = r * 1.15f,
        )
        drawMagicCircle(center, r, color, alpha = 0.45f, rotation = angle)
        drawCrescent(center, r * 0.22f, MoonCream, alpha = pulse)
        drawSparkle(center + Offset(r * 0.78f, -r * 0.82f), r * 0.10f, MoonCream, pulse)
        drawSparkle(center + Offset(-r * 0.92f, r * 0.55f), r * 0.07f, MoonCream, 1.4f - pulse)
        drawPetal(center + Offset(-r * 0.95f, -r * 0.7f), r * 0.11f, 35f, SakuraPetal, 0.7f)
        drawPetal(center + Offset(r * 1.02f, r * 0.42f), r * 0.09f, -50f, SakuraPetal, 0.55f)
        drawWindSwirl(center + Offset(r * 0.55f, r * 0.98f), r * 0.10f, r * 0.45f, AirCyan, 0.45f, r * 0.025f)
    }
}
