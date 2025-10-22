package com.example.nearbycart.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedBackground() {
    val transition = rememberInfiniteTransition(label = "bg")
    val t1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "t1"
    )
    val t2 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 17000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "t2"
    )
    val t3 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "t3"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        val bubbles = listOf(
            Triple(0.25f, 0.32f, 0.22f),
            Triple(0.72f, 0.28f, 0.18f),
            Triple(0.50f, 0.70f, 0.26f),
            Triple(0.85f, 0.65f, 0.20f),
            Triple(0.15f, 0.75f, 0.16f)
        )

        fun pos(cx: Float, cy: Float, r: Float, t: Float): Offset {
            return Offset(
                x = w * (cx + r * cos(t)),
                y = h * (cy + r * sin(t))
            )
        }

        val centers = listOf(
            pos(0.25f, 0.18f, 0.12f, t1),
            pos(0.75f, 0.22f, 0.10f, t2),
            pos(0.50f, 0.80f, 0.14f, t3)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF90CAF9).copy(alpha = 0.28f), Color.Transparent),
                center = centers[0],
                radius = w * 0.55f,
                tileMode = TileMode.Clamp
            ),
            radius = w * 0.55f,
            center = centers[0]
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF64B5F6).copy(alpha = 0.24f), Color.Transparent),
                center = centers[1],
                radius = w * 0.50f,
                tileMode = TileMode.Clamp
            ),
            radius = w * 0.50f,
            center = centers[1]
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF42A5F5).copy(alpha = 0.20f), Color.Transparent),
                center = centers[2],
                radius = w * 0.60f,
                tileMode = TileMode.Clamp
            ),
            radius = w * 0.60f,
            center = centers[2]
        )

        bubbles.forEachIndexed { i, b ->
            val angle = when (i % 3) { 0 -> t1; 1 -> t2; else -> t3 }
            val c = pos(b.first, b.second, 0.06f, angle)
            val radius = w * (0.03f + 0.02f * ((i + 1) % 3))
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = radius,
                center = c
            )
            drawCircle(
                color = Color(0xFF90CAF9).copy(alpha = 0.15f),
                radius = radius * 0.7f,
                center = c
            )
        }
    }
}


