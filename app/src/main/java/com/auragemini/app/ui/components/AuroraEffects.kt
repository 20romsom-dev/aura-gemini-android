package com.auragemini.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.auragemini.app.ui.theme.AuroraCyan
import com.auragemini.app.ui.theme.AuroraMagenta
import com.auragemini.app.ui.theme.AuroraViolet

@Composable
fun rememberAuroraBrush(animated: Boolean = true): Brush {
    if (!animated) {
        return Brush.linearGradient(
            colors = listOf(AuroraViolet, AuroraCyan, AuroraMagenta)
        )
    }
    val infiniteTransition = rememberInfiniteTransition(label = "aurora_brush")
    val shift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aurora_shift"
    )
    return Brush.linearGradient(
        colors = listOf(AuroraViolet, AuroraCyan, AuroraMagenta, AuroraViolet),
        start = Offset(shift, 0f),
        end = Offset(shift + 500f, 500f)
    )
}

@Composable
fun GeminiSparkleOrb(
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    isPulsing: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "gemini_orb")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_rotation"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_pulse"
    )

    val scale = if (isPulsing) pulse else 1f

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val radius = (this.size.minDimension / 2f) * 0.82f

            // Ambient radial aura glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AuroraViolet.copy(alpha = 0.42f),
                        AuroraCyan.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius * 1.25f * scale
                ),
                radius = radius * 1.25f * scale,
                center = center
            )

            // Rotating aurora ring
            rotate(degrees = rotation, pivot = center) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            AuroraViolet,
                            AuroraCyan,
                            AuroraMagenta,
                            AuroraViolet
                        ),
                        center = center
                    ),
                    radius = radius * 0.88f,
                    center = center,
                    style = Stroke(width = (this.size.minDimension * 0.045f), cap = StrokeCap.Round)
                )
            }

            // 4-point Gemini Star
            val starRadius = radius * 0.56f * scale
            val innerRadius = starRadius * 0.22f
            val path = Path().apply {
                moveTo(center.x, center.y - starRadius)
                quadraticTo(center.x, center.y - innerRadius, center.x + starRadius, center.y)
                quadraticTo(center.x + innerRadius, center.y, center.x, center.y + starRadius)
                quadraticTo(center.x, center.y + innerRadius, center.x - starRadius, center.y)
                quadraticTo(center.x - innerRadius, center.y, center.x, center.y - starRadius)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    colors = listOf(Color.White, AuroraCyan, AuroraViolet),
                    start = Offset(center.x - starRadius, center.y - starRadius),
                    end = Offset(center.x + starRadius, center.y + starRadius)
                )
            )
        }
    }
}

@Composable
fun AuroraThinkingIndicator(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "thinking_dots")
    val dot1 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot1"
    )
    val dot2 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 180, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot2"
    )
    val dot3 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot3"
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val dots = listOf(
            dot1 to AuroraViolet,
            dot2 to AuroraCyan,
            dot3 to AuroraMagenta
        )
        dots.forEach { (alpha, color) ->
            Canvas(modifier = Modifier.size(9.dp)) {
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = (size.minDimension / 2f) * (0.65f + 0.35f * alpha)
                )
            }
        }
    }
}
