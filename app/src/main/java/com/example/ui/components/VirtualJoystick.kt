package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.TechBlue
import com.example.ui.theme.TechPurple
import kotlin.math.hypot

/**
 * Joystick virtual táctil para mover al personaje 3D (caminar y correr).
 * Devuelve valores normalizados (x, y) en [-1..1] donde y > 0 es avanzar hacia adelante.
 */
@Composable
fun VirtualJoystick(
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    onMove: (x: Float, y: Float) -> Unit
) {
    val sizePx = with(LocalDensity.current) { size.toPx() }
    val maxRadius = sizePx * 0.36f
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var isDragging by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Joystick de movimiento" }
            .testTag("virtual_joystick")
            .pointerInput(sizePx) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isDragging = true
                    val center = Offset(sizePx / 2f, sizePx / 2f)

                    fun updateFromPosition(pos: Offset) {
                        val dx = pos.x - center.x
                        val dy = pos.y - center.y
                        val dist = hypot(dx, dy)
                        val clampedDist = dist.coerceAtMost(maxRadius)
                        val angleFactor = if (dist > 0.001f) clampedDist / dist else 0f
                        val clampedOffset = Offset(dx * angleFactor, dy * angleFactor)
                        knobOffset = clampedOffset

                        val normX = (clampedOffset.x / maxRadius).coerceIn(-1f, 1f)
                        val normY = (-clampedOffset.y / maxRadius).coerceIn(-1f, 1f)
                        onMove(normX, normY)
                    }

                    updateFromPosition(down.position)
                    down.consume()

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            break
                        }
                        updateFromPosition(change.position)
                        change.consume()
                    }
                    isDragging = false
                    knobOffset = Offset.Zero
                    onMove(0f, 0f)
                }
            }
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val outerR = this.size.minDimension * 0.46f
            val mag = hypot(knobOffset.x, knobOffset.y) / maxRadius
            val isRunning = mag >= 0.65f

            // Base semitransparente
            drawCircle(
                color = Color(0xFF0B132B).copy(alpha = 0.55f),
                radius = outerR,
                center = center
            )
            drawCircle(
                color = if (isRunning) TechPurple.copy(alpha = 0.8f) else CyberCyan.copy(alpha = 0.55f),
                radius = outerR,
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )
            // Anillo interior guía de caminar vs correr
            drawCircle(
                color = CrispWhite.copy(alpha = 0.14f),
                radius = outerR * 0.62f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Perilla móvil
            val knobCenter = center + knobOffset
            drawCircle(
                color = if (isDragging) {
                    if (isRunning) TechPurple else TechBlue
                } else {
                    CrispWhite.copy(alpha = 0.85f)
                },
                radius = this.size.minDimension * 0.19f,
                center = knobCenter
            )
            drawCircle(
                color = CrispWhite,
                radius = this.size.minDimension * 0.19f,
                center = knobCenter,
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}
