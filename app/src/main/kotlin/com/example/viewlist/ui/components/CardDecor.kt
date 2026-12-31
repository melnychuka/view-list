package com.example.viewlist.ui.components

import android.graphics.Matrix
import android.graphics.Paint as NativePaint
import android.graphics.Path as NativePath
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas

internal const val CLOW_VB_W   = 39.648f
internal const val CLOW_VB_H   = 80.299f
internal const val SAKURA_VB_W = 36.889f
internal const val SAKURA_VB_H = 75.059f

private val ClowAccent   = Color(0xFF5A0000)
private val SakuraAccent = Color(0xFFE87FAF)

// Scales + positions the figure to the right side of the card, vertically centred.
internal fun positionedFigurePath(
    src: NativePath,
    canvasW: Float, canvasH: Float,
    viewBoxW: Float, viewBoxH: Float,
): NativePath {
    val figH = canvasH * 0.92f
    val figW = figH * (viewBoxW / viewBoxH)
    return NativePath(src).apply {
        transform(Matrix().apply { setScale(figW / viewBoxW, figH / viewBoxH) })
        transform(Matrix().apply { setTranslate(canvasW - figW * 0.82f, (canvasH - figH) / 2f) })
    }
}

// Draws the right-side gradient glow + ghosted SVG figure.
internal fun DrawScope.drawCardAccent(figurePath: NativePath?, isPlanned: Boolean) {
    val accent = if (isPlanned) ClowAccent else SakuraAccent

    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, accent.copy(alpha = 0.18f)),
            startX = size.width * 0.28f,
            endX   = size.width,
        ),
    )

    if (figurePath == null) return

    val argb = if (isPlanned)
        android.graphics.Color.argb(58,  0xD4, 0xAF, 0x37)  // semi-transparent gold
    else
        android.graphics.Color.argb(52,  0xFF, 0xB0, 0xD5)  // semi-transparent rose

    drawIntoCanvas { canvas ->
        canvas.nativeCanvas.drawPath(
            figurePath,
            NativePaint().apply {
                isAntiAlias = true
                style       = NativePaint.Style.FILL
                color       = argb
            },
        )
    }
}

/**
 * Gilded tarot-card corners (Clow cards share one ornate frame) drawn just inside
 * [left, top, right, bottom].
 */
internal fun DrawScope.drawCornerFlourishes(
    left: Float, top: Float, right: Float, bottom: Float,
    color: Color,
) {
    val len  = 14f * density
    val bend = 5f * density
    val stroke = Stroke(width = 1f * density)
    // (corner x, corner y, x direction, y direction)
    listOf(
        Triple(left,  top,    1f to 1f),
        Triple(right, top,    -1f to 1f),
        Triple(left,  bottom, 1f to -1f),
        Triple(right, bottom, -1f to -1f),
    ).forEach { (x, y, dir) ->
        val (dx, dy) = dir
        val path = Path().apply {
            moveTo(x, y + dy * len)
            lineTo(x, y + dy * bend)
            quadraticBezierTo(x, y, x + dx * bend, y)
            lineTo(x + dx * len, y)
        }
        drawPath(path, color, style = stroke)
        drawCircle(color, radius = 1.3f * density, center = Offset(x + dx * 4f * density, y + dy * 4f * density))
    }
}
