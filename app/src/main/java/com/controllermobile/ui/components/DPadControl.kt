package com.controllermobile.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.controllermobile.bluetooth.DPad
import com.controllermobile.data.ButtonShape
import kotlin.math.atan2

// Sektor 45° mulai dari kanan, searah jarum jam (sumbu Y layar ke bawah).
private val SECTOR_MASKS = intArrayOf(
    DPad.RIGHT,
    DPad.DOWN or DPad.RIGHT,
    DPad.DOWN,
    DPad.DOWN or DPad.LEFT,
    DPad.LEFT,
    DPad.UP or DPad.LEFT,
    DPad.UP,
    DPad.UP or DPad.RIGHT,
)

/**
 * D-pad satu area sentuh: arah ditentukan dari posisi jari, jadi diagonal
 * bisa didapat dengan menggeser jari tanpa mengangkatnya.
 */
@Composable
fun DPadControl(
    color: Color,
    onChange: (mask: Int) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
) {
    var mask by remember { mutableIntStateOf(0) }
    val callback by rememberUpdatedState(onChange)
    val view = LocalView.current
    val appearance = LocalAppearance.current
    val idle = appearance.style.colors(color, pressed = false).fill
    val active = appearance.style.colors(color, pressed = true).fill
    val cornerRatio = when (appearance.shape) {
        ButtonShape.CIRCLE, ButtonShape.ROUNDED -> 0.25f
        ButtonShape.SQUARE, ButtonShape.HEXAGON -> 0.06f
    }

    Canvas(
        modifier = modifier
            .size(size)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)
                    val deadZone = this.size.width * 0.12f

                    fun update(position: Offset) {
                        val d = position - center
                        val newMask = if (d.getDistance() < deadZone) {
                            0
                        } else {
                            val degrees = Math.toDegrees(atan2(d.y, d.x).toDouble())
                            val sector = (((degrees + 360.0 + 22.5) % 360.0) / 45.0).toInt()
                            SECTOR_MASKS[sector.coerceIn(0, 7)]
                        }
                        if (newMask != mask) {
                            if (newMask != 0) view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            mask = newMask
                            callback(newMask)
                        }
                    }

                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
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
                        mask = 0
                        callback(0)
                    }
                }
            },
    ) {
        val s = this.size.minDimension
        val arm = s / 3f
        val corner = CornerRadius(arm * cornerRatio)

        fun drawArm(topLeft: Offset, pressed: Boolean) =
            drawRoundRect(if (pressed) active else idle, topLeft, Size(arm, arm), corner)

        // Bagian tengah + 4 lengan
        drawRect(idle, Offset(arm, arm), Size(arm, arm))
        drawArm(Offset(arm, 0f), mask and DPad.UP != 0)
        drawArm(Offset(arm * 2, arm), mask and DPad.RIGHT != 0)
        drawArm(Offset(arm, arm * 2), mask and DPad.DOWN != 0)
        drawArm(Offset(0f, arm), mask and DPad.LEFT != 0)
        drawCircle(active.copy(alpha = 0.5f), arm * 0.15f, center)
    }
}
