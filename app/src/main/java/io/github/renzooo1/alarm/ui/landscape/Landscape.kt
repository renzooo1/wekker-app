package io.github.renzooo1.alarm.ui.landscape

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.PI
import kotlin.math.sin

private class Palette(
    val sky: List<Color>,
    val far: Color,
    val mountain: Color,
    val lit: Color,
    val hill: Color,
    val front: Color,
    val orb: Color,
    val glow: Color,
)

private val palettes = mapOf(
    Daypart.NIGHT to Palette(
        sky = listOf(Color(0xFF0E1E2E), Color(0xFF1B3850), Color(0xFF35596E)),
        far = Color(0xFF2F5167), mountain = Color(0xFF244459), lit = Color(0xFF35596F),
        hill = Color(0xFF18313F), front = Color(0xFF0D1C27),
        orb = Color(0xFFF4EBDD), glow = Color(0xFF8FB0BF),
    ),
    Daypart.SUNRISE to Palette(
        sky = listOf(Color(0xFF1C3A4E), Color(0xFF6F6E74), Color(0xFFF2A56B)),
        far = Color(0xFFC97B58), mountain = Color(0xFF94523F), lit = Color(0xFFE2875A),
        hill = Color(0xFF4B3A40), front = Color(0xFF14232E),
        orb = Color(0xFFFFE3B3), glow = Color(0xFFFFC98A),
    ),
    Daypart.DAY to Palette(
        sky = listOf(Color(0xFFA9C9CF), Color(0xFFDCDCC9), Color(0xFFF7DDB4)),
        far = Color(0xFFC3B9A4), mountain = Color(0xFF7E9699), lit = Color(0xFFE9CFA9),
        hill = Color(0xFF45697A), front = Color(0xFF1B3847),
        orb = Color(0xFFFFF6E0), glow = Color(0xFFFFF0CC),
    ),
)

@Composable
fun Landscape(daypart: Daypart, modifier: Modifier = Modifier) {
    Canvas(modifier.clipToBounds()) { drawLandscape(daypart) }
}

private fun DrawScope.drawLandscape(daypart: Daypart) {
    val palette = palettes.getValue(daypart)
    val fullScreen = size.height > size.width
    val horizon = size.height * if (fullScreen) 0.56f else 0.72f
    val scale = if (fullScreen) size.width / 390f * 1.5f else size.height / 220f

    drawRect(
        Brush.verticalGradient(
            0f to palette.sky[0], 0.55f to palette.sky[1], 1f to palette.sky[2],
            endY = horizon * 1.05f,
        ),
    )
    if (daypart == Daypart.NIGHT) drawStars(horizon, palette.orb, fullScreen)
    drawOrb(daypart, palette, horizon, scale, fullScreen)
    drawMountains(palette, horizon, scale)
    drawPath(hill(horizon + 22 * scale, 9 * scale, 0.6f, 2.2f).path, palette.hill)
    drawFront(palette.front, horizon, scale)
}

private fun DrawScope.drawStars(horizon: Float, color: Color, fullScreen: Boolean) {
    val count = if (fullScreen) stars.size / 2 else stars.size / 6
    for (i in 0 until count) {
        drawCircle(
            color,
            radius = (0.6f + i % 3 * 0.25f) * density,
            center = Offset(stars[2 * i] * size.width, stars[2 * i + 1] * horizon),
            alpha = 0.45f + i % 3 * 0.2f,
        )
    }
}

private fun DrawScope.drawOrb(
    daypart: Daypart,
    palette: Palette,
    horizon: Float,
    scale: Float,
    fullScreen: Boolean,
) {
    val height = when (daypart) {
        Daypart.SUNRISE -> 0.80f
        Daypart.NIGHT -> if (fullScreen) 0.77f else 0.40f
        Daypart.DAY -> if (fullScreen) 0.72f else 0.40f
    }
    val radius = scale * when (daypart) {
        Daypart.NIGHT -> 17f
        Daypart.SUNRISE -> 29f
        Daypart.DAY -> 23f
    }
    val center = Offset(size.width * 0.73f, horizon * height)
    drawCircle(palette.glow, radius * 2.3f, center, alpha = 0.13f)
    drawCircle(palette.glow, radius * 1.6f, center, alpha = 0.2f)
    if (daypart == Daypart.NIGHT) {
        val moon = Path().apply { addOval(Rect(center, radius)) }
        val shadow = Path().apply {
            addOval(Rect(center + Offset(radius * 0.55f, -radius * 0.35f), radius * 0.9f))
        }
        drawPath(Path.combine(PathOperation.Difference, moon, shadow), palette.orb)
    } else {
        drawCircle(palette.orb, radius, center)
    }
}

private fun DrawScope.drawMountains(palette: Palette, horizon: Float, scale: Float) {
    val ridge = Path().apply {
        addPoints(farRidge, 0f, size.width, horizon, scale)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(ridge, palette.far)
    for (mountain in mountains) {
        val x = mountain.x * size.width
        val body = Path().apply {
            addPoints(mountain.left, x, scale, horizon, scale)
            addPoints(mountain.right, x, scale, horizon, scale, connect = true)
            close()
        }
        val lit = Path().apply {
            addPoints(mountain.right, x, scale, horizon, scale)
            addPoints(mountain.shade, x, scale, horizon, scale, connect = true, reversed = true)
            close()
        }
        drawPath(body, palette.mountain)
        drawPath(lit, palette.lit)
    }
}

private fun Path.addPoints(
    points: FloatArray,
    x: Float,
    scaleX: Float,
    y: Float,
    scaleY: Float,
    connect: Boolean = false,
    reversed: Boolean = false,
) {
    val order = points.indices.step(2).let { if (reversed) it.reversed() else it }
    order.forEachIndexed { index, i ->
        val px = x + points[i] * scaleX
        val py = y + points[i + 1] * scaleY
        if (index == 0 && !connect) moveTo(px, py) else lineTo(px, py)
    }
}

private class Hill(val path: Path, val heightAt: (Float) -> Float)

private fun DrawScope.hill(base: Float, amplitude: Float, phase: Float, waves: Float): Hill {
    val heightAt = { t: Float ->
        val angle = t * PI.toFloat() * waves
        base - amplitude * (sin(angle + phase) + 0.35f * sin(angle * 2.3f + phase * 2))
    }
    val path = Path().apply {
        moveTo(0f, heightAt(0f))
        for (i in 1..36) lineTo(size.width * i / 36f, heightAt(i / 36f))
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    return Hill(path, heightAt)
}

private fun DrawScope.drawFront(color: Color, horizon: Float, scale: Float) {
    val front = hill(horizon + 48 * scale, 11 * scale, 2.4f, 1.7f)
    drawPath(front.path, color)
    for (i in trees.indices step 2) {
        val x = trees[i] * size.width
        val height = trees[i + 1] * scale
        drawPath(tree(x, front.heightAt(trees[i]) + 4 * scale, height), color)
    }
}

private fun tree(x: Float, bottom: Float, height: Float): Path = Path().apply {
    val top = bottom - height
    val half = height * 0.2f
    moveTo(x, top)
    for (side in listOf(1f, -1f)) {
        val layers = if (side > 0) 1..4 else 4 downTo 1
        for (k in layers) {
            val y = top + height * k / 4.4f
            val tip = Offset(x + side * half * k / 4, y)
            val notch = Offset(x + side * half * k / 4 * 0.55f, y - height * 0.02f)
            val (first, second) = if (side > 0) tip to notch else notch to tip
            lineTo(first.x, first.y)
            lineTo(second.x, second.y)
        }
        if (side > 0) {
            lineTo(x + height * 0.025f, bottom)
            lineTo(x - height * 0.025f, bottom)
        }
    }
    close()
}
