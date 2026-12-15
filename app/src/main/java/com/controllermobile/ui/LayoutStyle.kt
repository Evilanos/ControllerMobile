package com.controllermobile.ui

import androidx.compose.ui.graphics.Color
import com.controllermobile.data.Appearance
import com.controllermobile.data.ControllerLayout

data class FaceButtonStyle(val label: String, val color: Color)

/**
 * Label dan warna bawaan tiap layout. Posisi default kontrol ada di
 * [com.controllermobile.data.defaultPlacements].
 *
 * Tombol muka dikirim ke PC berdasarkan POSISI, bukan label: tombol bawah
 * selalu tombol 0 (Xbox A, PS ✕, Switch B), kanan tombol 1, kiri 2, atas 3.
 */
data class LayoutStyle(
    val name: String,
    val summary: String,
    val accent: Color,
    val background: Color,
    val top: FaceButtonStyle,
    val right: FaceButtonStyle,
    val bottom: FaceButtonStyle,
    val left: FaceButtonStyle,
    val lb: String,
    val rb: String,
    val lt: String,
    val rt: String,
    val back: String,
    val start: String,
    val home: String,
    val l3: String,
    val r3: String,
)

fun ControllerLayout.style(): LayoutStyle = when (this) {
    ControllerLayout.XBOX -> LayoutStyle(
        name = "Xbox",
        summary = "A B X Y · LB RB · LT RT",
        accent = Color(0xFF3FBF4A),
        background = Color(0xFF0F1412),
        top = FaceButtonStyle("Y", Color(0xFFFFC94D)),
        right = FaceButtonStyle("B", Color(0xFFFF6B6B)),
        bottom = FaceButtonStyle("A", Color(0xFF4DD07A)),
        left = FaceButtonStyle("X", Color(0xFF4F9BFF)),
        lb = "LB", rb = "RB", lt = "LT", rt = "RT",
        back = "View", start = "Menu", home = "Guide",
        l3 = "LS", r3 = "RS",
    )
    ControllerLayout.PLAYSTATION -> LayoutStyle(
        name = "PlayStation",
        summary = "✕ ○ □ △ · L1 R1 · L2 R2",
        accent = Color(0xFF4F7FFF),
        background = Color(0xFF0D111C),
        top = FaceButtonStyle("△", Color(0xFF4DD0B5)),
        right = FaceButtonStyle("○", Color(0xFFFF6B7A)),
        bottom = FaceButtonStyle("✕", Color(0xFF7EB6FF)),
        left = FaceButtonStyle("□", Color(0xFFF48FC8)),
        lb = "L1", rb = "R1", lt = "L2", rt = "R2",
        back = "Share", start = "Options", home = "PS",
        l3 = "L3", r3 = "R3",
    )
    ControllerLayout.SWITCH -> LayoutStyle(
        name = "Switch",
        summary = "A B X Y · L R · ZL ZR",
        accent = Color(0xFFFF4554),
        background = Color(0xFF131316),
        // Susunan Nintendo: X atas, A kanan, B bawah, Y kiri
        top = FaceButtonStyle("X", Color(0xFFD9DCE1)),
        right = FaceButtonStyle("A", Color(0xFFD9DCE1)),
        bottom = FaceButtonStyle("B", Color(0xFFD9DCE1)),
        left = FaceButtonStyle("Y", Color(0xFFD9DCE1)),
        lb = "L", rb = "R", lt = "ZL", rt = "ZR",
        back = "−", start = "+", home = "Home",
        l3 = "LS", r3 = "RS",
    )
}

/** Terapkan warna aksen & opsi "satu warna" dari pengaturan tampilan. */
fun LayoutStyle.applying(appearance: Appearance): LayoutStyle {
    val accent = appearance.accent?.let { Color(it) } ?: accent
    fun face(f: FaceButtonStyle) = if (appearance.monoFace) f.copy(color = accent) else f
    return copy(
        accent = accent,
        top = face(top),
        right = face(right),
        bottom = face(bottom),
        left = face(left),
    )
}
