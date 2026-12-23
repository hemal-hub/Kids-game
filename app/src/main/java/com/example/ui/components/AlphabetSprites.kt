package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.AnimalKind
import com.example.data.FruitKind

private val SketchInk = Color(0xFF28344B)

/**
 * Crisp storybook vector illustrations for every letter A–Z so zero missing glyphs
 * or inconsistent device emojis appear in Alphabet Adventure.
 */
@Composable
fun AlphabetObjectSprite(
    letter: Char,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.36f
        val stroke = Stroke(width = (r * 0.1f).coerceAtLeast(2f), cap = StrokeCap.Round)

        when (letter.uppercaseChar()) {
            'A' -> drawFruit(FruitKind.APPLE, Offset(cx, cy), r)
            'B' -> {
                drawCircle(Color(0xFF22A7F0), r, Offset(cx, cy))
                drawArc(Color(0xFFFFD43B), -35f, 180f, true, Offset(cx - r, cy - r), Size(r * 2f, r * 2f))
                drawCircle(Color(0xFFFF5E8E), r * 0.3f, Offset(cx, cy))
                drawCircle(SketchInk, r, Offset(cx, cy), style = stroke)
            }
            'C' -> drawAnimalFace(AnimalKind.CAT, cx, cy, r * 0.92f)
            'D' -> drawAnimalFace(AnimalKind.DUCK, cx, cy, r * 0.92f)
            'E' -> drawAnimalFace(AnimalKind.ELEPHANT, cx, cy, r * 0.85f)
            'F' -> {
                val tail = Path().apply {
                    moveTo(cx + r * 0.65f, cy)
                    lineTo(cx + r * 1.15f, cy - r * 0.55f)
                    lineTo(cx + r * 1.15f, cy + r * 0.55f)
                    close()
                }
                drawPath(tail, Color(0xFFFF922B))
                drawPath(tail, SketchInk, style = stroke)
                drawOval(Color(0xFF1AC6D4), Offset(cx - r * 0.9f, cy - r * 0.62f), Size(r * 1.65f, r * 1.24f))
                drawOval(SketchInk, Offset(cx - r * 0.9f, cy - r * 0.62f), Size(r * 1.65f, r * 1.24f), style = stroke)
                drawCircle(Color.White, r * 0.2f, Offset(cx - r * 0.42f, cy - r * 0.14f))
                drawCircle(SketchInk, r * 0.1f, Offset(cx - r * 0.45f, cy - r * 0.14f))
            }
            'G' -> drawFruit(FruitKind.GRAPES, Offset(cx, cy), r)
            'H' -> {
                val heart = Path().apply {
                    moveTo(cx, cy + r * 0.85f)
                    cubicTo(cx - r * 1.35f, cy + r * 0.15f, cx - r * 0.9f, cy - r * 0.95f, cx, cy - r * 0.28f)
                    cubicTo(cx + r * 0.9f, cy - r * 0.95f, cx + r * 1.35f, cy + r * 0.15f, cx, cy + r * 0.85f)
                    close()
                }
                drawPath(heart, Color(0xFFFF5E8E))
                drawPath(heart, SketchInk, style = stroke)
            }
            'I' -> {
                val cone = Path().apply {
                    moveTo(cx - r * 0.48f, cy + r * 0.05f)
                    lineTo(cx + r * 0.48f, cy + r * 0.05f)
                    lineTo(cx, cy + r * 1.05f)
                    close()
                }
                drawPath(cone, Color(0xFFE0A35C))
                drawPath(cone, SketchInk, style = stroke)
                drawCircle(Color(0xFFFF85A1), r * 0.56f, Offset(cx, cy - r * 0.2f))
                drawCircle(SketchInk, r * 0.56f, Offset(cx, cy - r * 0.2f), style = stroke)
                drawCircle(Color(0xFFFF4D4F), r * 0.16f, Offset(cx, cy - r * 0.78f))
            }
            'J' -> {
                drawRoundRect(Color(0xFFFF7F51), Offset(cx - r * 0.75f, cy - r * 0.45f), Size(r * 1.5f, r * 1.15f), CornerRadius(r * 0.5f))
                drawRoundRect(SketchInk, Offset(cx - r * 0.75f, cy - r * 0.45f), Size(r * 1.5f, r * 1.15f), CornerRadius(r * 0.5f), style = stroke)
                drawOval(Color.White.copy(alpha = 0.5f), Offset(cx - r * 0.45f, cy - r * 0.25f), Size(r * 0.55f, r * 0.22f))
                drawCircle(SketchInk, r * 0.09f, Offset(cx - r * 0.24f, cy + r * 0.12f))
                drawCircle(SketchInk, r * 0.09f, Offset(cx + r * 0.24f, cy + r * 0.12f))
            }
            'K' -> {
                val diamond = Path().apply {
                    moveTo(cx, cy - r * 0.95f)
                    lineTo(cx + r * 0.76f, cy - r * 0.1f)
                    lineTo(cx, cy + r * 0.75f)
                    lineTo(cx - r * 0.76f, cy - r * 0.1f)
                    close()
                }
                drawPath(diamond, Color(0xFF00BBF9))
                drawPath(diamond, SketchInk, style = stroke)
                drawLine(SketchInk, Offset(cx, cy - r * 0.95f), Offset(cx, cy + r * 1.05f), stroke.width * 0.8f)
                drawLine(SketchInk, Offset(cx - r * 0.76f, cy - r * 0.1f), Offset(cx + r * 0.76f, cy - r * 0.1f), stroke.width * 0.8f)
                drawCircle(Color(0xFFFFD43B), r * 0.16f, Offset(cx, cy + r * 1.05f))
            }
            'L' -> drawAnimalFace(AnimalKind.LION, cx, cy, r * 0.88f)
            'M' -> {
                drawCircle(Color(0xFFFFD43B), r * 0.88f, Offset(cx, cy))
                drawCircle(Color(0xFF6C63FF), r * 0.72f, Offset(cx + r * 0.42f, cy - r * 0.18f))
                drawStarShape(Offset(cx + r * 0.55f, cy - r * 0.55f), r * 0.24f, Color.White)
            }
            'N' -> {
                drawOval(Color(0xFF8D6E63), Offset(cx - r * 0.92f, cy + r * 0.05f), Size(r * 1.84f, r * 0.75f))
                drawOval(SketchInk, Offset(cx - r * 0.92f, cy + r * 0.05f), Size(r * 1.84f, r * 0.75f), style = stroke)
                drawOval(Color(0xFF8EE3F5), Offset(cx - r * 0.46f, cy - r * 0.45f), Size(r * 0.46f, r * 0.6f))
                drawOval(Color(0xFFFFD6E0), Offset(cx + r * 0.02f, cy - r * 0.45f), Size(r * 0.46f, r * 0.6f))
            }
            'O' -> drawFruit(FruitKind.ORANGE, Offset(cx, cy), r)
            'P' -> drawFruit(FruitKind.PEAR, Offset(cx, cy), r)
            'Q' -> {
                val crown = Path().apply {
                    moveTo(cx - r * 0.85f, cy + r * 0.55f)
                    lineTo(cx - r * 0.92f, cy - r * 0.4f)
                    lineTo(cx - r * 0.35f, cy + r * 0.05f)
                    lineTo(cx, cy - r * 0.7f)
                    lineTo(cx + r * 0.35f, cy + r * 0.05f)
                    lineTo(cx + r * 0.92f, cy - r * 0.4f)
                    lineTo(cx + r * 0.85f, cy + r * 0.55f)
                    close()
                }
                drawPath(crown, Color(0xFFFFD43B))
                drawPath(crown, SketchInk, style = stroke)
                drawCircle(Color(0xFFFF5E8E), r * 0.16f, Offset(cx, cy + r * 0.2f))
                drawCircle(Color(0xFF22A7F0), r * 0.13f, Offset(cx - r * 0.48f, cy + r * 0.22f))
                drawCircle(Color(0xFF4CD964), r * 0.13f, Offset(cx + r * 0.48f, cy + r * 0.22f))
            }
            'R' -> {
                val bands = listOf(Color(0xFFFF595E), Color(0xFFFF922B), Color(0xFFFFD43B), Color(0xFF4CD964), Color(0xFF22A7F0))
                bands.forEachIndexed { idx, color ->
                    val rad = r * (1.0f - idx * 0.14f)
                    drawArc(color, 180f, 180f, false, Offset(cx - rad, cy - rad * 0.6f), Size(rad * 2f, rad * 2f), style = Stroke(width = r * 0.15f, cap = StrokeCap.Round))
                }
            }
            'S' -> {
                for (i in 0 until 8) {
                    rotate(i * 45f, Offset(cx, cy)) {
                        drawRoundRect(Color(0xFFFFB703), Offset(cx - r * 0.12f, cy - r * 1.05f), Size(r * 0.24f, r * 0.36f), CornerRadius(r * 0.12f))
                    }
                }
                drawCircle(Color(0xFFFFD43B), r * 0.68f, Offset(cx, cy))
                drawCircle(SketchInk, r * 0.68f, Offset(cx, cy), style = stroke)
                drawCircle(SketchInk, r * 0.08f, Offset(cx - r * 0.2f, cy - r * 0.08f))
                drawCircle(SketchInk, r * 0.08f, Offset(cx + r * 0.2f, cy - r * 0.08f))
            }
            'T' -> {
                drawRoundRect(Color(0xFF8D5B34), Offset(cx - r * 0.2f, cy + r * 0.1f), Size(r * 0.4f, r * 0.85f), CornerRadius(r * 0.1f))
                drawCircle(Color(0xFF2DC653), r * 0.66f, Offset(cx, cy - r * 0.28f))
                drawCircle(Color(0xFF4CD964), r * 0.48f, Offset(cx - r * 0.42f, cy - r * 0.02f))
                drawCircle(Color(0xFF4CD964), r * 0.48f, Offset(cx + r * 0.42f, cy - r * 0.02f))
                drawCircle(SketchInk, r * 0.66f, Offset(cx, cy - r * 0.28f), style = stroke)
            }
            'U' -> {
                drawLine(Color(0xFF7A4B2A), Offset(cx, cy - r * 0.7f), Offset(cx, cy + r * 0.85f), stroke.width * 1.2f, StrokeCap.Round)
                drawArc(Color(0xFF22A7F0), 180f, 180f, true, Offset(cx - r * 0.95f, cy - r * 0.75f), Size(r * 1.9f, r * 1.4f))
                drawArc(SketchInk, 180f, 180f, true, Offset(cx - r * 0.95f, cy - r * 0.75f), Size(r * 1.9f, r * 1.4f), style = stroke)
            }
            'V' -> {
                rotate(-28f, Offset(cx, cy)) {
                    drawOval(Color(0xFFB5651D), Offset(cx - r * 0.42f, cy - r * 0.2f), Size(r * 0.84f, r * 0.95f))
                    drawOval(SketchInk, Offset(cx - r * 0.42f, cy - r * 0.2f), Size(r * 0.84f, r * 0.95f), style = stroke)
                    drawRoundRect(Color(0xFF6B3E26), Offset(cx - r * 0.1f, cy - r * 1.0f), Size(r * 0.2f, r * 0.9f), CornerRadius(r * 0.08f))
                }
            }
            'W' -> {
                drawOval(Color(0xFF1AC6D4), Offset(cx - r * 0.88f, cy - r * 0.48f), Size(r * 1.72f, r * 1.15f))
                drawOval(SketchInk, Offset(cx - r * 0.88f, cy - r * 0.48f), Size(r * 1.72f, r * 1.15f), style = stroke)
                drawCircle(Color(0xFF8EE3F5), r * 0.2f, Offset(cx - r * 0.18f, cy - r * 0.82f))
                drawCircle(Color(0xFF8EE3F5), r * 0.18f, Offset(cx + r * 0.22f, cy - r * 0.88f))
                drawCircle(SketchInk, r * 0.09f, Offset(cx - r * 0.42f, cy))
            }
            'X' -> {
                val barColors = listOf(Color(0xFFFF595E), Color(0xFFFF922B), Color(0xFFFFD43B), Color(0xFF4CD964), Color(0xFF22A7F0))
                barColors.forEachIndexed { idx, col ->
                    val h = r * (1.45f - idx * 0.18f)
                    val x = cx - r * 0.86f + idx * r * 0.36f
                    drawRoundRect(col, Offset(x, cy - h / 2f), Size(r * 0.28f, h), CornerRadius(r * 0.1f))
                    drawRoundRect(SketchInk, Offset(x, cy - h / 2f), Size(r * 0.28f, h), CornerRadius(r * 0.1f), style = Stroke(stroke.width * 0.65f))
                }
            }
            'Y' -> {
                drawLine(SketchInk, Offset(cx, cy - r * 0.95f), Offset(cx, cy + r * 0.1f), stroke.width)
                drawCircle(Color(0xFF4CC9F0), r * 0.62f, Offset(cx, cy + r * 0.22f))
                drawCircle(Color(0xFFFF5E8E), r * 0.34f, Offset(cx, cy + r * 0.22f))
                drawCircle(SketchInk, r * 0.62f, Offset(cx, cy + r * 0.22f), style = stroke)
            }
            'Z' -> {
                drawCircle(Color(0xFFFFFFFF), r * 0.88f, Offset(cx, cy))
                for (i in -1..1) {
                    drawRoundRect(Color(0xFF28344B), Offset(cx - r * 0.72f, cy + i * r * 0.36f - r * 0.08f), Size(r * 1.44f, r * 0.16f), CornerRadius(r * 0.08f))
                }
                drawCircle(SketchInk, r * 0.88f, Offset(cx, cy), style = stroke)
            }
            else -> drawStarShape(Offset(cx, cy), r, accent, SketchInk, stroke.width)
        }
    }
}
