package com.controllermobile.bluetooth

import kotlin.math.roundToInt

/**
 * Tombol logis. Urutan bit mengikuti konvensi gamepad umum, jadi
 * posisi tombol sama untuk layout Xbox maupun PlayStation:
 * A = Cross (bawah), B = Circle (kanan), X = Square (kiri), Y = Triangle (atas).
 */
enum class GamepadButton(val bit: Int) {
    A(0), B(1), X(2), Y(3),
    LB(4), RB(5),
    BACK(6), START(7),
    L3(8), R3(9),
    HOME(10),
    LT(11), RT(12),
}

object DPad {
    const val UP = 1
    const val RIGHT = 2
    const val DOWN = 4
    const val LEFT = 8
}

data class GamepadState(
    val buttons: Int = 0,
    val dpad: Int = 0,
    /** -1..1, kanan positif */
    val lx: Float = 0f,
    /** -1..1, bawah positif */
    val ly: Float = 0f,
    val rx: Float = 0f,
    val ry: Float = 0f,
    /** 0..1 */
    val lt: Float = 0f,
    val rt: Float = 0f,
) {
    fun withButton(button: GamepadButton, pressed: Boolean): GamepadState {
        val mask = 1 shl button.bit
        return copy(buttons = if (pressed) buttons or mask else buttons and mask.inv())
    }

    /** Payload input report (tanpa Report ID), sesuai [HidDescriptor]. */
    fun toReport(): ByteArray = byteArrayOf(
        (buttons and 0xFF).toByte(),
        ((buttons shr 8) and 0xFF).toByte(),
        hat().toByte(),
        axis(lx), axis(ly), axis(rx), axis(ry),
        trigger(lt), trigger(rt),
    )

    private fun hat(): Int = when (dpad and 0xF) {
        DPad.UP -> 0
        DPad.UP or DPad.RIGHT -> 1
        DPad.RIGHT -> 2
        DPad.DOWN or DPad.RIGHT -> 3
        DPad.DOWN -> 4
        DPad.DOWN or DPad.LEFT -> 5
        DPad.LEFT -> 6
        DPad.UP or DPad.LEFT -> 7
        else -> 8 // netral
    }
}

private fun axis(v: Float): Byte = ((v.coerceIn(-1f, 1f) + 1f) * 127.5f).roundToInt().toByte()

private fun trigger(v: Float): Byte = (v.coerceIn(0f, 1f) * 255f).roundToInt().toByte()
