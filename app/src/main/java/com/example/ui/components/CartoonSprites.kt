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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.AnimalKind
import com.example.data.CompanionId
import com.example.data.FruitKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val CartoonInk = Color(0xFF28344B)
private val CheekPink = Color(0xFFFF96B0)

@Composable
fun CompanionSprite(
    companionId: CompanionId,
    modifier: Modifier = Modifier,
    isHappy: Boolean = true
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.34f
        when (companionId) {
            CompanionId.SUNNY_BUNNY -> drawBunny(cx, cy, r, isHappy)
            CompanionId.PIP_PANDA -> drawAnimalFace(AnimalKind.PANDA, cx, cy, r * 1.05f)
            CompanionId.CAPTAIN_FOX -> drawFox(cx, cy, r, isHappy)
            CompanionId.BELLA_BEAR -> drawBear(cx, cy, r, isHappy)
            CompanionId.ZIGGY_DINO -> drawDino(cx, cy, r, isHappy)
            CompanionId.LUNA_OWL -> drawAnimalFace(AnimalKind.OWL, cx, cy, r * 1.05f)
        }
    }
}

private fun DrawScope.drawBunny(cx: Float, cy: Float, r: Float, happy: Boolean) {
    val stroke = Stroke(width = r * 0.11f, cap = StrokeCap.Round)
    val fur = Color(0xFFFFF2E2)
    // Ears
    rotate(-12f, pivot = Offset(cx - r * 0.45f, cy - r * 0.7f)) {
        drawOval(fur, Offset(cx - r * 0.68f, cy - r * 1.75f), Size(r * 0.48f, r * 1.25f))
        drawOval(CheekPink, Offset(cx - r * 0.56f, cy - r * 1.55f), Size(r * 0.24f, r * 0.85f))
        drawOval(CartoonInk, Offset(cx - r * 0.68f, cy - r * 1.75f), Size(r * 0.48f, r * 1.25f), style = stroke)
    }
    rotate(12f, pivot = Offset(cx + r * 0.45f, cy - r * 0.7f)) {
        drawOval(fur, Offset(cx + r * 0.20f, cy - r * 1.75f), Size(r * 0.48f, r * 1.25f))
        drawOval(CheekPink, Offset(cx + r * 0.32f, cy - r * 1.55f), Size(r * 0.24f, r * 0.85f))
        drawOval(CartoonInk, Offset(cx + r * 0.20f, cy - r * 1.75f), Size(r * 0.48f, r * 1.25f), style = stroke)
    }
    // Scarf
    drawRoundRect(
        color = Color(0xFFFF5E8E),
        topLeft = Offset(cx - r * 0.72f, cy + r * 0.58f),
        size = Size(r * 1.44f, r * 0.42f),
        cornerRadius = CornerRadius(r * 0.2f)
    )
    drawRoundRect(
        color = CartoonInk,
        topLeft = Offset(cx - r * 0.72f, cy + r * 0.58f),
        size = Size(r * 1.44f, r * 0.42f),
        cornerRadius = CornerRadius(r * 0.2f),
        style = stroke
    )
    // Head
    drawCircle(fur, r, Offset(cx, cy))
    drawCircle(CartoonInk, r, Offset(cx, cy), style = stroke)
    // Cheeks
    drawOval(CheekPink.copy(alpha = 0.65f), Offset(cx - r * 0.72f, cy + r * 0.08f), Size(r * 0.38f, r * 0.22f))
    drawOval(CheekPink.copy(alpha = 0.65f), Offset(cx + r * 0.34f, cy + r * 0.08f), Size(r * 0.38f, r * 0.22f))
    // Eyes
    drawCuteEyes(cx, cy - r * 0.1f, r)
    // Nose & smile
    drawCircle(Color(0xFFFF5E8E), r * 0.13f, Offset(cx, cy + r * 0.14f))
    drawSmile(cx, cy + r * 0.28f, r * (if (happy) 0.26f else 0.18f), stroke.width)
}

private fun DrawScope.drawFox(cx: Float, cy: Float, r: Float, happy: Boolean) {
    val stroke = Stroke(width = r * 0.11f, cap = StrokeCap.Round)
    val orange = Color(0xFFFF8638)
    // Ears
    val leftEar = Path().apply {
        moveTo(cx - r * 0.85f, cy - r * 0.2f)
        lineTo(cx - r * 0.8f, cy - r * 1.3f)
        lineTo(cx - r * 0.12f, cy - r * 0.75f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(cx + r * 0.85f, cy - r * 0.2f)
        lineTo(cx + r * 0.8f, cy - r * 1.3f)
        lineTo(cx + r * 0.12f, cy - r * 0.75f)
        close()
    }
    drawPath(leftEar, orange)
    drawPath(rightEar, orange)
    drawPath(leftEar, CartoonInk, style = stroke)
    drawPath(rightEar, CartoonInk, style = stroke)
    // Head
    drawCircle(orange, r, Offset(cx, cy))
    // White cheeks
    drawOval(Color(0xFFFFF8F0), Offset(cx - r * 0.92f, cy - r * 0.02f), Size(r * 1.84f, r * 0.95f))
    drawCircle(CartoonInk, r, Offset(cx, cy), style = stroke)
    // Explorer cap visor
    drawArc(
        color = Color(0xFF22A7F0),
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = true,
        topLeft = Offset(cx - r * 0.86f, cy - r * 1.15f),
        size = Size(r * 1.72f, r * 1.1f)
    )
    drawCuteEyes(cx, cy - r * 0.08f, r)
    drawCircle(CartoonInk, r * 0.13f, Offset(cx, cy + r * 0.18f))
    drawSmile(cx, cy + r * 0.30f, r * (if (happy) 0.24f else 0.16f), stroke.width)
}

private fun DrawScope.drawBear(cx: Float, cy: Float, r: Float, happy: Boolean) {
    val stroke = Stroke(width = r * 0.11f, cap = StrokeCap.Round)
    val brown = Color(0xFFB57C52)
    val muzzle = Color(0xFFFFE0BE)
    drawCircle(brown, r * 0.38f, Offset(cx - r * 0.72f, cy - r * 0.72f))
    drawCircle(brown, r * 0.38f, Offset(cx + r * 0.72f, cy - r * 0.72f))
    drawCircle(muzzle, r * 0.20f, Offset(cx - r * 0.72f, cy - r * 0.72f))
    drawCircle(muzzle, r * 0.20f, Offset(cx + r * 0.72f, cy - r * 0.72f))
    drawCircle(CartoonInk, r * 0.38f, Offset(cx - r * 0.72f, cy - r * 0.72f), style = stroke)
    drawCircle(CartoonInk, r * 0.38f, Offset(cx + r * 0.72f, cy - r * 0.72f), style = stroke)
    drawCircle(brown, r, Offset(cx, cy))
    drawCircle(CartoonInk, r, Offset(cx, cy), style = stroke)
    drawOval(muzzle, Offset(cx - r * 0.44f, cy + r * 0.02f), Size(r * 0.88f, r * 0.62f))
    drawCuteEyes(cx, cy - r * 0.16f, r)
    drawOval(CartoonInk, Offset(cx - r * 0.14f, cy + r * 0.08f), Size(r * 0.28f, r * 0.2f))
    drawSmile(cx, cy + r * 0.30f, r * (if (happy) 0.24f else 0.18f), stroke.width)
}

private fun DrawScope.drawDino(cx: Float, cy: Float, r: Float, happy: Boolean) {
    val stroke = Stroke(width = r * 0.11f, cap = StrokeCap.Round)
    val green = Color(0xFF4CD964)
    val spikes = Color(0xFFFF922B)
    // Spikes
    for (angle in listOf(-45f, -15f, 15f)) {
        rotate(angle, pivot = Offset(cx, cy)) {
            val tri = Path().apply {
                moveTo(cx - r * 0.2f, cy - r * 0.86f)
                lineTo(cx, cy - r * 1.38f)
                lineTo(cx + r * 0.2f, cy - r * 0.86f)
                close()
            }
            drawPath(tri, spikes)
            drawPath(tri, CartoonInk, style = stroke)
        }
    }
    drawCircle(green, r, Offset(cx, cy))
    drawOval(Color(0xFFC8F7C5), Offset(cx - r * 0.56f, cy + r * 0.16f), Size(r * 1.12f, r * 0.72f))
    drawCircle(CartoonInk, r, Offset(cx, cy), style = stroke)
    drawOval(CheekPink.copy(alpha = 0.5f), Offset(cx - r * 0.74f, cy + r * 0.08f), Size(r * 0.34f, r * 0.22f))
    drawOval(CheekPink.copy(alpha = 0.5f), Offset(cx + r * 0.40f, cy + r * 0.08f), Size(r * 0.34f, r * 0.22f))
    drawCuteEyes(cx, cy - r * 0.14f, r)
    drawSmile(cx, cy + r * 0.26f, r * (if (happy) 0.30f else 0.22f), stroke.width)
}

@Composable
fun AnimalSprite(
    animalKind: AnimalKind,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawAnimalFace(animalKind, size.width / 2f, size.height * 0.54f, size.minDimension * 0.35f)
    }
}

fun DrawScope.drawAnimalFace(animal: AnimalKind, cx: Float, cy: Float, r: Float) {
    val stroke = Stroke(width = (r * 0.095f).coerceAtLeast(2f), cap = StrokeCap.Round)
    when (animal) {
        AnimalKind.CAT -> {
            val body = Color(0xFFFFB454)
            drawTriangleEar(cx - r * 0.55f, cy - r * 0.5f, r * 0.55f, -22f, body, CheekPink, stroke)
            drawTriangleEar(cx + r * 0.55f, cy - r * 0.5f, r * 0.55f, 22f, body, CheekPink, stroke)
            drawCircle(body, r, Offset(cx, cy))
            drawCircle(CartoonInk, r, Offset(cx, cy), style = stroke)
            drawCuteEyes(cx, cy - r * 0.1f, r)
            drawCircle(CheekPink, r * 0.12f, Offset(cx, cy + r * 0.14f))
            drawSmile(cx, cy + r * 0.24f, r * 0.22f, stroke.width)
            // Whiskers
            for (dy in listOf(-0.08f, 0.08f)) {
                drawLine(CartoonInk, Offset(cx - r * 0.55f, cy + r * (0.16f + dy)), Offset(cx - r * 1.05f, cy + r * (0.14f + dy * 1.6f)), stroke.width * 0.7f)
                drawLine(CartoonInk, Offset(cx + r * 0.55f, cy + r * (0.16f + dy)), Offset(cx + r * 1.05f, cy + r * (0.14f + dy * 1.6f)), stroke.width * 0.7f)
            }
        }
        AnimalKind.DOG -> {
            val fur = Color(0xFFD2935B)
            val ear = Color(0xFF9C6032)
            rotate(-20f, Offset(cx - r * 0.85f, cy - r * 0.2f)) {
                drawOval(ear, Offset(cx - r * 1.18f, cy - r * 0.45f), Size(r * 0.52f, r * 1.2f))
                drawOval(CartoonInk, Offset(cx - r * 1.18f, cy - r * 0.45f), Size(r * 0.52f, r * 1.2f), style = stroke)
            }
            rotate(20f, Offset(cx + r * 0.85f, cy - r * 0.2f)) {
                drawOval(ear, Offset(cx + r * 0.66f, cy - r * 0.45f), Size(r * 0.52f, r * 1.2f))
                drawOval(CartoonInk, Offset(cx + r * 0.66f, cy - r * 0.45f), Size(r * 0.52f, r * 1.2f), style = stroke)
            }
            drawCircle(fur, r, Offset(cx, cy))
            drawOval(Color(0xFFFFECD2), Offset(cx - r * 0.45f, cy + r * 0.05f), Size(r * 0.9f, r * 0.64f))
            drawCircle(CartoonInk, r, Offset(cx, cy), style = stroke)
            drawCuteEyes(cx, cy - r * 0.14f, r)
            drawOval(CartoonInk, Offset(cx - r * 0.18f, cy + r * 0.06f), Size(r * 0.36f, r * 0.24f))
            // Happy tongue
            drawOval(Color(0xFFFF5E8E), Offset(cx - r * 0.13f, cy + r * 0.38f), Size(r * 0.26f, r * 0.30f))
            drawSmile(cx, cy + r * 0.28f, r * 0.26f, stroke.width)
        }
        AnimalKind.COW -> {
            drawOval(Color(0xFFFFD6A5), Offset(cx - r * 0.6f, cy - r * 1.15f), Size(r * 0.28f, r * 0.45f))
            drawOval(Color(0xFFFFD6A5), Offset(cx + r * 0.32f, cy - r * 1.15f), Size(r * 0.28f, r * 0.45f))
            drawOval(Color(0xFFF7F7F7), Offset(cx - r * 1.2f, cy - r * 0.55f), Size(r * 0.55f, r * 0.32f))
            drawOval(Color(0xFFF7F7F7), Offset(cx + r * 0.65f, cy - r * 0.55f), Size(r * 0.55f, r * 0.32f))
            drawCircle(Color(0xFFFFFFFF), r, Offset(cx, cy))
            drawOval(Color(0xFF33415C), Offset(cx - r * 0.65f, cy - r * 0.72f), Size(r * 0.62f, r * 0.52f))
            drawOval(Color(0xFFFFC1CF), Offset(cx - r * 0.65f, cy + r * 0.08f), Size(r * 1.3f, r * 0.76f))
            drawCircle(CartoonInk, r, Offset(cx, cy), style = stroke)
            drawCuteEyes(cx, cy - r * 0.2f, r)
            drawCircle(CartoonInk, r * 0.07f, Offset(cx - r * 0.22f, cy + r * 0.38f))
            drawCircle(CartoonInk, r * 0.07f, Offset(cx + r * 0.22f, cy + r * 0.38f))
        }
        AnimalKind.LION -> {
            // Fluffy mane
            for (i in 0 until 12) {
                val angle = i * (2.0 * PI / 12.0)
                val mx = cx + (r * 0.92f * cos(angle)).toFloat()
                val my = cy + (r * 0.92f * sin(angle)).toFloat()
                drawCircle(Color(0xFFE07A22), r * 0.38f, Offset(mx, my))
            }
            drawCircle(Color(0xFFE07A22), r * 1.05f, Offset(cx, cy))
            drawCircle(Color(0xFFFFC845), r * 0.85f, Offset(cx, cy))
            drawCircle(CartoonInk, r * 0.85f, Offset(cx, cy), style = stroke)
            drawCuteEyes(cx, cy - r * 0.14f, r * 0.85f)
            drawOval(Color(0xFF6B3E26), Offset(cx - r * 0.16f, cy + r * 0.08f), Size(r * 0.32f, r * 0.22f))
            drawSmile(cx, cy + r * 0.3f, r * 0.24f, stroke.width)
        }
        AnimalKind.DUCK -> {
            drawCircle(Color(0xFFFFE047), r, Offset(cx, cy))
            drawCircle(CartoonInk, r, Offset(cx, cy), style = stroke)
            drawCuteEyes(cx, cy - r * 0.2f, r)
            drawOval(Color(0xFFFF8811), Offset(cx - r * 0.42f, cy + r * 0.05f), Size(r * 0.84f, r * 0.48f))
            drawOval(CartoonInk, Offset(cx - r * 0.42f, cy + r * 0.05f), Size(r * 0.84f, r * 0.48f), style = stroke)
            drawOval(CheekPink.copy(alpha = 0.55f), Offset(cx - r * 0.72f, cy + r * 0.02f), Size(r * 0.3f, r * 0.18f))
            drawOval(CheekPink.copy(alpha = 0.55f), Offset(cx + r * 0.42f, cy + r * 0.02f), Size(r * 0.3f, r * 0.18f))
        }
        AnimalKind.FROG -> {
            val green = Color(0xFF5CE052)
            drawCircle(green, r * 0.44f, Offset(cx - r * 0.58f, cy - r * 0.7f))
            drawCircle(green, r * 0.44f, Offset(cx + r * 0.58f, cy - r * 0.7f))
            drawCircle(CartoonInk, r * 0.44f, Offset(cx - r * 0.58f, cy - r * 0.7f), style = stroke)
            drawCircle(CartoonInk, r * 0.44f, Offset(cx + r * 0.58f, cy - r * 0.7f), style = stroke)
            drawOval(green, Offset(cx - r * 1.05f, cy - r * 0.65f), Size(r * 2.1f, r * 1.45f))
            drawOval(CartoonInk, Offset(cx - r * 1.05f, cy - r * 0.65f), Size(r * 2.1f, r * 1.45f), style = stroke)
            drawCircle(Color.White, r * 0.28f, Offset(cx - r * 0.58f, cy - r * 0.7f))
            drawCircle(Color.White, r * 0.28f, Offset(cx + r * 0.58f, cy - r * 0.7f))
            drawCircle(CartoonInk, r * 0.14f, Offset(cx - r * 0.58f, cy - r * 0.7f))
            drawCircle(CartoonInk, r * 0.14f, Offset(cx + r * 0.58f, cy - r * 0.7f))
            drawSmile(cx, cy + r * 0.06f, r * 0.58f, stroke.width)
        }
        AnimalKind.ELEPHANT -> {
            val grey = Color(0xFF8FA8C8)
            drawCircle(grey, r * 0.75f, Offset(cx - r * 0.85f, cy - r * 0.05f))
            drawCircle(grey, r * 0.75f, Offset(cx + r * 0.85f, cy - r * 0.05f))
            drawCircle(Color(0xFFFFC8D8), r * 0.46f, Offset(cx - r * 0.85f, cy - r * 0.05f))
            drawCircle(Color(0xFFFFC8D8), r * 0.46f, Offset(cx + r * 0.85f, cy - r * 0.05f))
            drawCircle(CartoonInk, r * 0.75f, Offset(cx - r * 0.85f, cy - r * 0.05f), style = stroke)
            drawCircle(CartoonInk, r * 0.75f, Offset(cx + r * 0.85f, cy - r * 0.05f), style = stroke)
            drawCircle(grey, r * 0.92f, Offset(cx, cy))
            drawCircle(CartoonInk, r * 0.92f, Offset(cx, cy), style = stroke)
            drawCuteEyes(cx, cy - r * 0.18f, r * 0.9f)
            // Trunk
            drawRoundRect(grey, Offset(cx - r * 0.22f, cy + r * 0.06f), Size(r * 0.44f, r * 0.96f), CornerRadius(r * 0.2f))
            drawRoundRect(CartoonInk, Offset(cx - r * 0.22f, cy + r * 0.06f), Size(r * 0.44f, r * 0.96f), CornerRadius(r * 0.2f), style = stroke)
        }
        AnimalKind.PIG -> {
            val pink = Color(0xFFFFA8C5)
            drawTriangleEar(cx - r * 0.58f, cy - r * 0.52f, r * 0.48f, -24f, pink, Color(0xFFFF7CA7), stroke)
            drawTriangleEar(cx + r * 0.58f, cy - r * 0.52f, r * 0.48f, 24f, pink, Color(0xFFFF7CA7), stroke)
            drawCircle(pink, r, Offset(cx, cy))
            drawCircle(CartoonInk, r, Offset(cx, cy), style = stroke)
            drawCuteEyes(cx, cy - r * 0.18f, r)
            drawOval(Color(0xFFFF7CA7), Offset(cx - r * 0.42f, cy + r * 0.06f), Size(r * 0.84f, r * 0.56f))
            drawOval(CartoonInk, Offset(cx - r * 0.42f, cy + r * 0.06f), Size(r * 0.84f, r * 0.56f), style = stroke)
            drawOval(CartoonInk, Offset(cx - r * 0.2f, cy + r * 0.22f), Size(r * 0.12f, r * 0.22f))
            drawOval(CartoonInk, Offset(cx + r * 0.08f, cy + r * 0.22f), Size(r * 0.12f, r * 0.22f))
        }
        AnimalKind.SHEEP -> {
            // Woolly cloud puffs
            val wool = Color(0xFFFFFDF8)
            for (i in 0 until 8) {
                val a = i * (2.0 * PI / 8.0)
                drawCircle(wool, r * 0.44f, Offset(cx + (r * 0.72f * cos(a)).toFloat(), cy + (r * 0.72f * sin(a)).toFloat()))
            }
            drawCircle(wool, r * 0.88f, Offset(cx, cy))
            drawOval(Color(0xFF475569), Offset(cx - r * 0.62f, cy - r * 0.45f), Size(r * 1.24f, r * 1.05f))
            drawOval(CartoonInk, Offset(cx - r * 0.62f, cy - r * 0.45f), Size(r * 1.24f, r * 1.05f), style = stroke)
            drawCircle(Color.White, r * 0.13f, Offset(cx - r * 0.26f, cy - r * 0.08f))
            drawCircle(Color.White, r * 0.13f, Offset(cx + r * 0.26f, cy - r * 0.08f))
            drawCircle(CartoonInk, r * 0.07f, Offset(cx - r * 0.26f, cy - r * 0.08f))
            drawCircle(CartoonInk, r * 0.07f, Offset(cx + r * 0.26f, cy - r * 0.08f))
            drawSmile(cx, cy + r * 0.18f, r * 0.2f, stroke.width * 0.8f, Color.White)
        }
        AnimalKind.OWL -> {
            val purple = Color(0xFF8E63FF)
            drawTriangleEar(cx - r * 0.56f, cy - r * 0.56f, r * 0.44f, -18f, purple, Color(0xFFFFD43B), stroke)
            drawTriangleEar(cx + r * 0.56f, cy - r * 0.56f, r * 0.44f, 18f, purple, Color(0xFFFFD43B), stroke)
            drawOval(purple, Offset(cx - r * 0.94f, cy - r * 0.9f), Size(r * 1.88f, r * 1.82f))
            drawOval(CartoonInk, Offset(cx - r * 0.94f, cy - r * 0.9f), Size(r * 1.88f, r * 1.82f), style = stroke)
            drawCircle(Color.White, r * 0.42f, Offset(cx - r * 0.36f, cy - r * 0.1f))
            drawCircle(Color.White, r * 0.42f, Offset(cx + r * 0.36f, cy - r * 0.1f))
            drawCircle(CartoonInk, r * 0.2f, Offset(cx - r * 0.34f, cy - r * 0.1f))
            drawCircle(CartoonInk, r * 0.2f, Offset(cx + r * 0.34f, cy - r * 0.1f))
            drawCircle(Color.White, r * 0.07f, Offset(cx - r * 0.40f, cy - r * 0.16f))
            drawCircle(Color.White, r * 0.07f, Offset(cx + r * 0.28f, cy - r * 0.16f))
            val beak = Path().apply {
                moveTo(cx - r * 0.18f, cy + r * 0.16f)
                lineTo(cx + r * 0.18f, cy + r * 0.16f)
                lineTo(cx, cy + r * 0.44f)
                close()
            }
            drawPath(beak, Color(0xFFFFB703))
            drawPath(beak, CartoonInk, style = stroke)
        }
        AnimalKind.PANDA -> {
            drawCircle(Color(0xFF28344B), r * 0.38f, Offset(cx - r * 0.7f, cy - r * 0.72f))
            drawCircle(Color(0xFF28344B), r * 0.38f, Offset(cx + r * 0.7f, cy - r * 0.72f))
            drawCircle(Color.White, r, Offset(cx, cy))
            drawCircle(CartoonInk, r, Offset(cx, cy), style = stroke)
            drawOval(Color(0xFF28344B), Offset(cx - r * 0.65f, cy - r * 0.4f), Size(r * 0.52f, r * 0.44f))
            drawOval(Color(0xFF28344B), Offset(cx + r * 0.13f, cy - r * 0.4f), Size(r * 0.52f, r * 0.44f))
            drawCircle(Color.White, r * 0.14f, Offset(cx - r * 0.35f, cy - r * 0.2f))
            drawCircle(Color.White, r * 0.14f, Offset(cx + r * 0.35f, cy - r * 0.2f))
            drawCircle(CartoonInk, r * 0.08f, Offset(cx - r * 0.35f, cy - r * 0.2f))
            drawCircle(CartoonInk, r * 0.08f, Offset(cx + r * 0.35f, cy - r * 0.2f))
            drawOval(CartoonInk, Offset(cx - r * 0.15f, cy + r * 0.12f), Size(r * 0.3f, r * 0.2f))
            drawSmile(cx, cy + r * 0.34f, r * 0.24f, stroke.width)
        }
        AnimalKind.MONKEY -> {
            val brown = Color(0xFF9C6644)
            val face = Color(0xFFFFD6B0)
            drawCircle(brown, r * 0.4f, Offset(cx - r * 0.92f, cy - r * 0.06f))
            drawCircle(brown, r * 0.4f, Offset(cx + r * 0.92f, cy - r * 0.06f))
            drawCircle(face, r * 0.22f, Offset(cx - r * 0.92f, cy - r * 0.06f))
            drawCircle(face, r * 0.22f, Offset(cx + r * 0.92f, cy - r * 0.06f))
            drawCircle(brown, r * 0.92f, Offset(cx, cy))
            drawCircle(CartoonInk, r * 0.92f, Offset(cx, cy), style = stroke)
            drawOval(face, Offset(cx - r * 0.65f, cy - r * 0.2f), Size(r * 1.3f, r * 0.95f))
            drawCircle(face, r * 0.35f, Offset(cx - r * 0.28f, cy - r * 0.24f))
            drawCircle(face, r * 0.35f, Offset(cx + r * 0.28f, cy - r * 0.24f))
            drawCuteEyes(cx, cy - r * 0.18f, r * 0.9f)
            drawSmile(cx, cy + r * 0.26f, r * 0.34f, stroke.width)
        }
    }
}

private fun DrawScope.drawTriangleEar(
    cx: Float,
    cy: Float,
    size: Float,
    angle: Float,
    outer: Color,
    inner: Color,
    stroke: Stroke
) {
    rotate(angle, Offset(cx, cy)) {
        val p = Path().apply {
            moveTo(cx - size * 0.5f, cy + size * 0.35f)
            lineTo(cx, cy - size * 0.65f)
            lineTo(cx + size * 0.5f, cy + size * 0.35f)
            close()
        }
        drawPath(p, outer)
        val innerP = Path().apply {
            moveTo(cx - size * 0.26f, cy + size * 0.24f)
            lineTo(cx, cy - size * 0.35f)
            lineTo(cx + size * 0.26f, cy + size * 0.24f)
            close()
        }
        drawPath(innerP, inner)
        drawPath(p, CartoonInk, style = stroke)
    }
}

private fun DrawScope.drawCuteEyes(cx: Float, cy: Float, r: Float) {
    drawCircle(CartoonInk, r * 0.14f, Offset(cx - r * 0.34f, cy))
    drawCircle(CartoonInk, r * 0.14f, Offset(cx + r * 0.34f, cy))
    drawCircle(Color.White, r * 0.055f, Offset(cx - r * 0.38f, cy - r * 0.05f))
    drawCircle(Color.White, r * 0.055f, Offset(cx + r * 0.30f, cy - r * 0.05f))
}

private fun DrawScope.drawSmile(
    cx: Float,
    cy: Float,
    width: Float,
    strokeWidth: Float,
    color: Color = CartoonInk
) {
    drawArc(
        color = color,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(cx - width, cy - width * 0.6f),
        size = Size(width * 2f, width * 1.1f),
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    )
}

@Composable
fun FruitSprite(fruitKind: FruitKind, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawFruit(fruitKind, Offset(size.width / 2f, size.height / 2f), size.minDimension * 0.38f)
    }
}

fun DrawScope.drawFruit(fruit: FruitKind, center: Offset, r: Float) {
    val cx = center.x
    val cy = center.y
    val stroke = Stroke(width = (r * 0.11f).coerceAtLeast(2f), cap = StrokeCap.Round)
    when (fruit) {
        FruitKind.APPLE -> {
            drawCircle(Color(0xFFFF4D4F), r * 0.88f, Offset(cx, cy + r * 0.08f))
            drawCircle(CartoonInk, r * 0.88f, Offset(cx, cy + r * 0.08f), style = stroke)
            drawLine(Color(0xFF7A4B2A), Offset(cx, cy - r * 0.68f), Offset(cx + r * 0.12f, cy - r * 1.05f), stroke.width * 1.3f, StrokeCap.Round)
            drawOval(Color(0xFF4CD964), Offset(cx + r * 0.05f, cy - r * 1.05f), Size(r * 0.56f, r * 0.32f))
            drawOval(Color.White.copy(alpha = 0.6f), Offset(cx - r * 0.52f, cy - r * 0.38f), Size(r * 0.25f, r * 0.44f))
        }
        FruitKind.BANANA -> {
            val p = Path().apply {
                moveTo(cx - r * 0.78f, cy - r * 0.5f)
                quadraticTo(cx - r * 0.2f, cy + r * 0.95f, cx + r * 0.85f, cy + r * 0.2f)
                quadraticTo(cx + r * 0.1f, cy + r * 0.38f, cx - r * 0.52f, cy - r * 0.7f)
                close()
            }
            drawPath(p, Color(0xFFFFE047))
            drawPath(p, CartoonInk, style = stroke)
        }
        FruitKind.ORANGE -> {
            drawCircle(Color(0xFFFF922B), r * 0.9f, Offset(cx, cy + r * 0.06f))
            drawCircle(CartoonInk, r * 0.9f, Offset(cx, cy + r * 0.06f), style = stroke)
            drawOval(Color(0xFF4CD964), Offset(cx - r * 0.05f, cy - r * 1.02f), Size(r * 0.52f, r * 0.28f))
            drawCircle(Color.White.copy(alpha = 0.55f), r * 0.18f, Offset(cx - r * 0.36f, cy - r * 0.3f))
        }
        FruitKind.STRAWBERRY -> {
            val berry = Path().apply {
                moveTo(cx, cy + r * 0.98f)
                cubicTo(cx - r * 1.05f, cy + r * 0.35f, cx - r * 0.9f, cy - r * 0.68f, cx, cy - r * 0.62f)
                cubicTo(cx + r * 0.9f, cy - r * 0.68f, cx + r * 1.05f, cy + r * 0.35f, cx, cy + r * 0.98f)
                close()
            }
            drawPath(berry, Color(0xFFFF4D6D))
            drawPath(berry, CartoonInk, style = stroke)
            for (pt in listOf(Offset(-0.32f, -0.1f), Offset(0.3f, -0.1f), Offset(0f, 0.22f), Offset(-0.24f, 0.48f), Offset(0.24f, 0.48f))) {
                drawCircle(Color(0xFFFFF0A6), r * 0.08f, Offset(cx + pt.x * r, cy + pt.y * r))
            }
            drawOval(Color(0xFF4CD964), Offset(cx - r * 0.48f, cy - r * 0.88f), Size(r * 0.96f, r * 0.38f))
        }
        FruitKind.GRAPES -> {
            val purple = Color(0xFF9B5DE5)
            val offsets = listOf(
                Offset(-0.35f, -0.25f), Offset(0.35f, -0.25f), Offset(0f, -0.25f),
                Offset(-0.22f, 0.2f), Offset(0.22f, 0.2f), Offset(0f, 0.62f)
            )
            offsets.forEach { o ->
                val p = Offset(cx + o.x * r, cy + o.y * r)
                drawCircle(purple, r * 0.34f, p)
                drawCircle(CartoonInk, r * 0.34f, p, style = Stroke(stroke.width * 0.8f))
            }
            drawOval(Color(0xFF4CD964), Offset(cx - r * 0.1f, cy - r * 0.96f), Size(r * 0.56f, r * 0.3f))
        }
        FruitKind.WATERMELON -> {
            drawArc(Color(0xFF28A745), 0f, 180f, true, Offset(cx - r, cy - r * 0.72f), Size(r * 2f, r * 1.85f))
            drawArc(Color(0xFFFF595E), 8f, 164f, true, Offset(cx - r * 0.82f, cy - r * 0.56f), Size(r * 1.64f, r * 1.48f))
            drawArc(CartoonInk, 0f, 180f, true, Offset(cx - r, cy - r * 0.72f), Size(r * 2f, r * 1.85f), style = stroke)
            drawCircle(CartoonInk, r * 0.08f, Offset(cx - r * 0.3f, cy + r * 0.3f))
            drawCircle(CartoonInk, r * 0.08f, Offset(cx, cy + r * 0.45f))
            drawCircle(CartoonInk, r * 0.08f, Offset(cx + r * 0.3f, cy + r * 0.3f))
        }
        FruitKind.PEAR -> {
            val pear = Path().apply {
                moveTo(cx, cy - r * 0.9f)
                cubicTo(cx + r * 0.42f, cy - r * 0.88f, cx + r * 0.52f, cy - r * 0.2f, cx + r * 0.78f, cy + r * 0.26f)
                cubicTo(cx + r * 0.92f, cy + r * 0.75f, cx + r * 0.42f, cy + r * 1.0f, cx, cy + r * 1.0f)
                cubicTo(cx - r * 0.42f, cy + r * 1.0f, cx - r * 0.92f, cy + r * 0.75f, cx - r * 0.78f, cy + r * 0.26f)
                cubicTo(cx - r * 0.52f, cy - r * 0.2f, cx - r * 0.42f, cy - r * 0.88f, cx, cy - r * 0.9f)
                close()
            }
            drawPath(pear, Color(0xFFA2E054))
            drawPath(pear, CartoonInk, style = stroke)
            drawLine(Color(0xFF7A4B2A), Offset(cx, cy - r * 0.86f), Offset(cx + r * 0.08f, cy - r * 1.1f), stroke.width, StrokeCap.Round)
        }
        FruitKind.GOLDEN_STAR -> {
            drawCircle(Color(0xFFFFF3A1).copy(alpha = 0.55f), r * 1.25f, Offset(cx, cy))
            drawStarShape(Offset(cx, cy), r * 1.02f, Color(0xFFFFD43B), CartoonInk, stroke.width)
            drawCircle(CartoonInk, r * 0.1f, Offset(cx - r * 0.22f, cy - r * 0.08f))
            drawCircle(CartoonInk, r * 0.1f, Offset(cx + r * 0.22f, cy - r * 0.08f))
            drawSmile(cx, cy + r * 0.15f, r * 0.18f, stroke.width * 0.7f)
        }
        FruitKind.ROTTEN_APPLE, FruitKind.ROTTEN_BANANA -> {
            drawCircle(Color(0xFF7C8A4B), r * 0.86f, Offset(cx, cy + r * 0.08f))
            drawCircle(Color(0xFF4F5A29), r * 0.25f, Offset(cx - r * 0.28f, cy + r * 0.3f))
            drawCircle(Color(0xFF4F5A29), r * 0.18f, Offset(cx + r * 0.32f, cy - r * 0.1f))
            drawCircle(CartoonInk, r * 0.86f, Offset(cx, cy + r * 0.08f), style = stroke)
            // X eyes so kids immediately recognize yucky/rotten fruit
            for (sx in listOf(-0.28f, 0.28f)) {
                drawLine(CartoonInk, Offset(cx + (sx - 0.1f) * r, cy - 0.16f * r), Offset(cx + (sx + 0.1f) * r, cy + 0.04f * r), stroke.width * 0.8f)
                drawLine(CartoonInk, Offset(cx + (sx + 0.1f) * r, cy - 0.16f * r), Offset(cx + (sx - 0.1f) * r, cy + 0.04f * r), stroke.width * 0.8f)
            }
            // Wavy frown
            drawArc(CartoonInk, 195f, 150f, false, Offset(cx - r * 0.28f, cy + r * 0.22f), Size(r * 0.56f, r * 0.34f), style = stroke)
            // Green stink puff dot
            drawCircle(Color(0xFF91C73E).copy(alpha = 0.7f), r * 0.18f, Offset(cx + r * 0.75f, cy - r * 0.8f))
            drawCircle(Color(0xFF91C73E).copy(alpha = 0.5f), r * 0.12f, Offset(cx - r * 0.78f, cy - r * 0.7f))
        }
    }
}

fun DrawScope.drawBasket(center: Offset, width: Float, height: Float) {
    val left = center.x - width / 2f
    val top = center.y - height / 2f
    val stroke = Stroke(width = 6f, cap = StrokeCap.Round)
    // Basket body trapezoid
    val body = Path().apply {
        moveTo(left + width * 0.06f, top + height * 0.22f)
        lineTo(left + width * 0.94f, top + height * 0.22f)
        lineTo(left + width * 0.80f, top + height)
        lineTo(left + width * 0.20f, top + height)
        close()
    }
    drawPath(body, Color(0xFFD99345))
    // Weave stripes
    for (i in 1..2) {
        val y = top + height * (0.22f + i * 0.26f)
        drawLine(Color(0xFFA66724), Offset(left + width * (0.09f + i * 0.04f), y), Offset(left + width * (0.91f - i * 0.04f), y), 5f)
    }
    for (i in 1..3) {
        val t = i * 0.25f
        val xTop = left + width * (0.14f + t * 0.72f)
        val xBot = left + width * (0.24f + t * 0.52f)
        drawLine(Color(0xFFA66724), Offset(xTop, top + height * 0.22f), Offset(xBot, top + height), 4f)
    }
    drawPath(body, CartoonInk, style = stroke)
    // Thick rim
    drawRoundRect(
        color = Color(0xFFF3B364),
        topLeft = Offset(left, top),
        size = Size(width, height * 0.30f),
        cornerRadius = CornerRadius(height * 0.16f)
    )
    drawRoundRect(
        color = CartoonInk,
        topLeft = Offset(left, top),
        size = Size(width, height * 0.30f),
        cornerRadius = CornerRadius(height * 0.16f),
        style = stroke
    )
}

fun DrawScope.drawStarShape(
    center: Offset,
    outerRadius: Float,
    fillColor: Color,
    outlineColor: Color? = null,
    outlineWidth: Float = 4f
) {
    val innerRadius = outerRadius * 0.48f
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = (i * 36.0 - 90.0) * PI / 180.0
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, fillColor)
    if (outlineColor != null) {
        drawPath(path, outlineColor, style = Stroke(width = outlineWidth, cap = StrokeCap.Round))
    }
}
