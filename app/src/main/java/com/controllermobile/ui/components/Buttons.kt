package com.controllermobile.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.controllermobile.ui.FaceButtonStyle

/**
 * Tombol yang melaporkan tekan/lepas (bukan klik), mendukung multi-touch:
 * setiap tombol menangani jarinya sendiri, jadi beberapa tombol bisa
 * ditekan bersamaan.
 */
@Composable
fun PressableButton(
    color: Color,
    shape: Shape,
    onPressedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(pressed: Boolean) -> Unit,
) {
    var pressed by remember { mutableStateOf(false) }
    val callback by rememberUpdatedState(onPressedChange)
    val view = LocalView.current

    Box(
        modifier = modifier
            .clip(shape)
            .background(if (pressed) color.copy(alpha = 0.9f) else color.copy(alpha = 0.16f))
            .border(1.5.dp, color.copy(alpha = if (pressed) 1f else 0.7f), shape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false).consume()
                    pressed = true
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    callback(true)
                    try {
                        do {
                            val event = awaitPointerEvent()
                            event.changes.forEach { it.consume() }
                        } while (event.changes.any { it.pressed })
                    } finally {
                        pressed = false
                        callback(false)
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        content(pressed)
    }
}

@Composable
fun FaceButton(
    style: FaceButtonStyle,
    onPressedChange: (Boolean) -> Unit,
    size: Dp = 50.dp,
    fontSize: TextUnit = 22.sp,
) {
    PressableButton(
        color = style.color,
        shape = CircleShape,
        onPressedChange = onPressedChange,
        modifier = Modifier.size(size),
    ) { pressed ->
        Text(
            text = style.label,
            color = if (pressed) Color(0xFF0E1116) else style.color,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun LabelButton(
    label: String,
    color: Color,
    onPressedChange: (Boolean) -> Unit,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(50),
    fontSize: TextUnit = 13.sp,
) {
    PressableButton(
        color = color,
        shape = shape,
        onPressedChange = onPressedChange,
        modifier = modifier.size(width, height),
    ) { pressed ->
        Text(
            text = label,
            color = if (pressed) Color(0xFF0E1116) else color,
            fontSize = fontSize,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

/** Menyusun 4 elemen dalam formasi berlian (atas, kanan, bawah, kiri). */
@Composable
fun DiamondLayout(
    cell: Dp,
    top: @Composable () -> Unit,
    right: @Composable () -> Unit,
    bottom: @Composable () -> Unit,
    left: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    @Composable
    fun Slot(content: @Composable () -> Unit) =
        Box(Modifier.size(cell), contentAlignment = Alignment.Center) { content() }

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row { Spacer(Modifier.size(cell)); Slot(top); Spacer(Modifier.size(cell)) }
        Row { Slot(left); Spacer(Modifier.size(cell)); Slot(right) }
        Row { Spacer(Modifier.size(cell)); Slot(bottom); Spacer(Modifier.size(cell)) }
    }
}
