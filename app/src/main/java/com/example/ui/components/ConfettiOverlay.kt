package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ConfettiColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class ConfettiShape {
    RECTANGLE,
    CIRCLE,
    STAR
}

private data class ConfettiParticle(
    var xRatio: Float,
    var yRatio: Float,
    var vx: Float,
    var vy: Float,
    val sizeDp: Float,
    var rotation: Float,
    val rotationSpeed: Float,
    val wobblePhase: Float,
    val wobbleSpeed: Float,
    val color: Color,
    val shape: ConfettiShape,
    var alpha: Float = 1f,
)

@Composable
fun ConfettiOverlay(
    trigger: Int,
    modifier: Modifier = Modifier,
) {
    if (trigger <= 0) return

    var particles by remember(trigger) { mutableStateOf(createConfettiBurst()) }
    var frameTick by remember(trigger) { mutableLongStateOf(0L) }

    LaunchedEffect(trigger) {
        particles = createConfettiBurst()
        var lastTimeNanos = 0L
        while (particles.any { it.yRatio < 1.2f && it.alpha > 0.02f }) {
            withFrameNanos { frameTimeNanos ->
                if (lastTimeNanos == 0L) {
                    lastTimeNanos = frameTimeNanos
                }
                val dt = ((frameTimeNanos - lastTimeNanos) / 1_000_000_000f).coerceIn(0f, 0.04f)
                lastTimeNanos = frameTimeNanos

                val elapsedSeconds = frameTimeNanos / 1_000_000_000f
                particles.forEach { p ->
                    p.vy += 0.85f * dt
                    p.vx *= (1f - 0.8f * dt)
                    val wobble = sin(elapsedSeconds * p.wobbleSpeed + p.wobblePhase) * 0.12f * dt
                    p.xRatio += p.vx * dt + wobble
                    p.yRatio += p.vy * dt
                    p.rotation += p.rotationSpeed * dt
                    if (p.yRatio > 0.82f) {
                        p.alpha = (p.alpha - 0.9f * dt).coerceAtLeast(0f)
                    }
                }
                frameTick = frameTimeNanos
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        @Suppress("UNUSED_EXPRESSION")
        frameTick

        particles.forEach { p ->
            if (p.alpha <= 0.01f) return@forEach
            val px = p.xRatio * size.width
            val py = p.yRatio * size.height
            val particleSize = p.sizeDp.dp.toPx()

            withTransform({
                translate(left = px, top = py)
                rotate(degrees = p.rotation, pivot = Offset.Zero)
            }) {
                val drawColor = p.color.copy(alpha = p.alpha)
                when (p.shape) {
                    ConfettiShape.RECTANGLE -> {
                        drawRect(
                            color = drawColor,
                            topLeft = Offset(-particleSize * 0.6f, -particleSize * 0.35f),
                            size = Size(particleSize * 1.2f, particleSize * 0.7f)
                        )
                    }
                    ConfettiShape.CIRCLE -> {
                        drawCircle(
                            color = drawColor,
                            radius = particleSize * 0.45f,
                            center = Offset.Zero
                        )
                    }
                    ConfettiShape.STAR -> {
                        drawStar(color = drawColor, outerRadius = particleSize * 0.72f)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawStar(color: Color, outerRadius: Float) {
    val innerRadius = outerRadius * 0.44f
    val path = Path()
    for (i in 0 until 10) {
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val angle = (-PI / 2.0 + i * PI / 5.0).toFloat()
        val x = cos(angle) * radius
        val y = sin(angle) * radius
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}

private fun createConfettiBurst(): List<ConfettiParticle> {
    val random = Random(System.nanoTime())
    return List(135) { index ->
        val fromTopRain = index % 3 == 0
        if (fromTopRain) {
            ConfettiParticle(
                xRatio = random.nextFloat(),
                yRatio = -0.05f - random.nextFloat() * 0.45f,
                vx = (random.nextFloat() - 0.5f) * 0.28f,
                vy = 0.22f + random.nextFloat() * 0.35f,
                sizeDp = 7f + random.nextFloat() * 7f,
                rotation = random.nextFloat() * 360f,
                rotationSpeed = (random.nextFloat() - 0.5f) * 320f,
                wobblePhase = random.nextFloat() * (2f * PI.toFloat()),
                wobbleSpeed = 3f + random.nextFloat() * 4f,
                color = ConfettiColors[index % ConfettiColors.size],
                shape = ConfettiShape.entries[index % ConfettiShape.entries.size]
            )
        } else {
            val angle = (-PI / 2.0 + (random.nextDouble() - 0.5) * 1.45).toFloat()
            val speed = 0.65f + random.nextFloat() * 0.85f
            ConfettiParticle(
                xRatio = 0.5f + (random.nextFloat() - 0.5f) * 0.22f,
                yRatio = 0.62f + (random.nextFloat() - 0.5f) * 0.1f,
                vx = cos(angle) * speed * 0.7f,
                vy = sin(angle) * speed,
                sizeDp = 8f + random.nextFloat() * 8f,
                rotation = random.nextFloat() * 360f,
                rotationSpeed = (random.nextFloat() - 0.5f) * 420f,
                wobblePhase = random.nextFloat() * (2f * PI.toFloat()),
                wobbleSpeed = 4f + random.nextFloat() * 5f,
                color = ConfettiColors[index % ConfettiColors.size],
                shape = ConfettiShape.entries[index % ConfettiShape.entries.size]
            )
        }
    }
}
