package com.controllermobile.ui.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.controllermobile.data.Appearance
import com.controllermobile.data.ButtonShape
import com.controllermobile.data.ButtonStyle
import kotlin.math.cos
import kotlin.math.sin

/** Pengaturan tampilan yang dibaca semua komponen controller. */
val LocalAppearance = staticCompositionLocalOf { Appearance() }

private val DarkLabel = Color(0xFF0E1116)

/** Heksagon dengan sisi datar di atas & bawah. */
val HexagonShape: Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    for (i in 0 until 6) {
        val angle = Math.toRadians(60.0 * i).toFloat()
        val x = cx + cx * cos(angle)
        val y = cy + cy * sin(angle)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** Tombol bulat: tombol muka, Home. */
fun ButtonShape.round(): Shape = when (this) {
    ButtonShape.CIRCLE -> CircleShape
    ButtonShape.ROUNDED -> RoundedCornerShape(30)
    ButtonShape.SQUARE -> RoundedCornerShape(8)
    ButtonShape.HEXAGON -> HexagonShape
}

/** Tombol kecil memanjang: View/Menu, L3/R3. */
fun ButtonShape.small(): Shape = when (this) {
    ButtonShape.CIRCLE -> RoundedCornerShape(50)
    ButtonShape.ROUNDED -> RoundedCornerShape(30)
    ButtonShape.SQUARE -> RoundedCornerShape(4.dp)
    ButtonShape.HEXAGON -> CutCornerShape(30)
}

/** Tombol bahu: LB/RB. */
fun ButtonShape.shoulder(): Shape = when (this) {
    ButtonShape.CIRCLE -> RoundedCornerShape(8.dp)
    ButtonShape.ROUNDED -> RoundedCornerShape(14.dp)
    ButtonShape.SQUARE -> RoundedCornerShape(3.dp)
    ButtonShape.HEXAGON -> CutCornerShape(30)
}

/** Trigger: LT/RT. */
fun ButtonShape.trigger(left: Boolean): Shape = when (this) {
    ButtonShape.CIRCLE ->
        if (left) RoundedCornerShape(topStart = 18.dp, topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
        else RoundedCornerShape(topStart = 8.dp, topEnd = 18.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
    ButtonShape.ROUNDED -> RoundedCornerShape(14.dp)
    ButtonShape.SQUARE -> RoundedCornerShape(3.dp)
    ButtonShape.HEXAGON ->
        if (left) CutCornerShape(topStart = 18.dp, topEnd = 6.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
        else CutCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
}

/** Warna isi, garis tepi, dan label tombol untuk satu gaya tombol. */
data class ControlColors(val fill: Color, val border: Color?, val label: Color)

fun ButtonStyle.colors(base: Color, pressed: Boolean): ControlColors = when (this) {
    ButtonStyle.OUTLINE -> ControlColors(
        fill = base.copy(alpha = if (pressed) 0.9f else 0.16f),
        border = base.copy(alpha = if (pressed) 1f else 0.7f),
        label = if (pressed) DarkLabel else base,
    )
    ButtonStyle.FILLED -> {
        val fill = if (pressed) lerp(base, Color.White, 0.35f) else base.copy(alpha = 0.92f)
        ControlColors(
            fill = fill,
            border = null,
            label = if (base.luminance() > 0.35f) DarkLabel else Color.White,
        )
    }
    ButtonStyle.GHOST -> ControlColors(
        fill = if (pressed) base.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.05f),
        border = Color.White.copy(alpha = if (pressed) 0.7f else 0.22f),
        label = Color.White.copy(alpha = if (pressed) 1f else 0.75f),
    )
}
