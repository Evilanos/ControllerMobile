package com.controllermobile.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

/**
 * Tombol trigger (LT/RT, L2/R2, ZL/ZR).
 *
 * Mode analog: nilai ditentukan posisi jari dari atas (ringan) ke bawah
 * (penuh), dan bisa digeser selama ditekan. Mode digital: langsung penuh.
 */
@Composable
fun TriggerButton(
    label: String,
    color: Color,
    analog: Boolean,
    onValueChange: (Float) -> Unit,
    size: DpSize,
    shape: Shape,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
) {
    var value by remember { mutableFloatStateOf(0f) }
    val callback by rememberUpdatedState(onValueChange)
    val isAnalog by rememberUpdatedState(analog)
    val view = LocalView.current
    val buttonStyle = LocalAppearance.current.style
    val idle = buttonStyle.colors(color, pressed = false)
    val active = buttonStyle.colors(color, pressed = true)
    val current = if (value > 0f) active else idle

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(idle.fill)
            .drawBehind {
                if (value > 0f) {
                    drawRect(
                        color = active.fill,
                        size = Size(this.size.width, this.size.height * value),
                    )
                }
            }
            .then(if (current.border != null) Modifier.border(1.5.dp, current.border, shape) else Modifier)
            .pointerInput(Unit) {
                awaitEachGesture {
                    fun valueAt(y: Float): Float =
                        if (!isAnalog) 1f
                        // 10% teratas = nilai minimum, 10% terbawah = penuh
                        else ((y / this.size.height - 0.1f) / 0.8f).coerceIn(0.05f, 1f)

                    fun emit(v: Float) {
                        if (v != value) {
                            value = v
                            callback(v)
                        }
                    }

                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    emit(valueAt(down.position.y))
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            change.consume()
                            emit(valueAt(change.position.y))
                        }
                    } finally {
                        emit(0f)
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        ControlLabel(label, if (value > 0.5f) active.label else idle.label, fontSize, FontWeight.SemiBold)
    }
}
