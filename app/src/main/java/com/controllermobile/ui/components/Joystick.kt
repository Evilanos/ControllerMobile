package com.controllermobile.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.controllermobile.data.ButtonStyle

private const val KNOB_RATIO = 0.4f

/**
 * Stik analog virtual. [onMove] menerima x, y dalam rentang -1..1
 * (kanan dan bawah positif) dan kembali ke 0,0 saat jari dilepas.
 */
@Composable
fun Joystick(
    accent: Color,
    onMove: (x: Float, y: Float) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 128.dp,
) {
    var knob by remember { mutableStateOf(Offset.Zero) }
    var active by remember { mutableStateOf(false) }
    val callback by rememberUpdatedState(onMove)
    val style = LocalAppearance.current.style

    Canvas(
        modifier = modifier
            .size(size)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val radius = this.size.width / 2f
                    val center = Offset(radius, this.size.height / 2f)
                    val travel = radius * (1f - KNOB_RATIO)

                    fun update(position: Offset) {
                        var v = (position - center) / travel
                        val length = v.getDistance()
                        if (length > 1f) v /= length
                        knob = v
                        callback(v.x, v.y)
                    }

                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    active = true
                    update(down.position)
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            change.consume()
                            update(change.position)
                        }
                    } finally {
                        active = false
                        knob = Offset.Zero
                        callback(0f, 0f)
                    }
                }
            },
    ) {
        val radius = this.size.minDimension / 2f
        val travel = radius * (1f - KNOB_RATIO)
        val knobCenter = center + knob * travel
        when (style) {
            ButtonStyle.OUTLINE -> {
                drawCircle(Color.White.copy(alpha = 0.05f), radius)
                drawCircle(accent.copy(alpha = if (active) 0.8f else 0.35f), radius - 2f, style = Stroke(3f))
                drawCircle(accent.copy(alpha = if (active) 0.95f else 0.6f), radius * KNOB_RATIO, knobCenter)
            }
            ButtonStyle.FILLED -> {
                drawCircle(accent.copy(alpha = if (active) 0.35f else 0.22f), radius)
                drawCircle(accent, radius * KNOB_RATIO, knobCenter)
            }
            ButtonStyle.GHOST -> {
                drawCircle(Color.White.copy(alpha = 0.04f), radius)
                drawCircle(Color.White.copy(alpha = if (active) 0.6f else 0.22f), radius - 1.5f, style = Stroke(2f))
                drawCircle(Color.White.copy(alpha = if (active) 0.55f else 0.3f), radius * KNOB_RATIO, knobCenter)
            }
        }
    }
}
