package com.example.finallogin.ui.common

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun FloatingOrbsBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "orbs")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000),
            repeatMode = RepeatMode.Restart
        ),
        label = "time"
    )

    val orbs = remember {
        List(6) {
            OrbData(
                color = Color(
                    Random.nextInt(100, 255),
                    Random.nextInt(100, 255),
                    Random.nextInt(160, 255),
                    100
                ),
                radius = Random.nextFloat() * 40 + 40,
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                speed = Random.nextFloat() * 0.005f + 0.005f,
                angle = Random.nextFloat() * 360
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        orbs.forEach { orb ->
            val newAngle = orb.angle + time * 360 * orb.speed
            val currentX = size.width * orb.x + cos(Math.toRadians(newAngle.toDouble())).toFloat() * 80
            val currentY = size.height * orb.y + sin(Math.toRadians(newAngle.toDouble())).toFloat() * 80
            drawCircle(
                color = orb.color,
                radius = orb.radius,
                center = Offset(currentX, currentY),
                alpha = 0.4f
            )
        }
    }
}

data class OrbData(
    val color: Color,
    val radius: Float,
    val x: Float,
    val y: Float,
    val speed: Float,
    val angle: Float
)
