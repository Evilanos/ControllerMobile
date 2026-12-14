package com.controllermobile.ui

import androidx.compose.ui.graphics.Color
import com.controllermobile.data.ControllerLayout

data class FaceButtonStyle(val label: String, val color: Color)

/** Semua yang membedakan tampilan layout Xbox dan PlayStation. */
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
    /**
     * Xbox: stik kiri di atas, D-pad di bawah (asimetris).
     * PlayStation: D-pad di atas, stik kiri di bawah (simetris).
     */
    val leftStickOnTop: Boolean,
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
        leftStickOnTop = true,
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
        leftStickOnTop = false,
    )
}
