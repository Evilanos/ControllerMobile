package com.controllermobile.bluetooth

import kotlin.math.roundToInt

/**
 * Tombol logis, bernomor sesuai urutan "Standard Gamepad" (lihat [HidDescriptor]).
 * Posisinya sama untuk layout Xbox maupun PlayStation:
 * A = Cross (bawah), B = Circle (kanan), X = Square (kiri), Y = Triangle (atas).
 * D-pad tidak ada di sini; ia diatur lewat [GamepadState.dpad].
 */
enum class GamepadButton(val bit: Int) {
    A(0), B(1), X(2), Y(3),
    LB(4), RB(5),
    LT(6), RT(7),
    BACK(8), START(9),
    L3(10), R3(11),
    HOME(16),
}

object DPad {
    const val UP = 1
    const val RIGHT = 2
    const val DOWN = 4
    const val LEFT = 8
}

// Nomor tombol D-pad di urutan Standard Gamepad
private const val BIT_DPAD_UP = 12
private const val BIT_DPAD_DOWN = 13
private const val BIT_DPAD_LEFT = 14
private const val BIT_DPAD_RIGHT = 15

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
    fun toReport(): ByteArray {
        // D-pad dikirim dua kali: sebagai tombol 12-15 (browser, Steam) dan
        // sebagai hat switch (game DirectInput).
        val all = buttons or dpadButtonBits()
        return byteArrayOf(
            (all and 0xFF).toByte(),
            ((all shr 8) and 0xFF).toByte(),
            ((all shr 16) and 0xFF).toByte(),
            hat().toByte(),
            axis(lx), axis(ly), axis(rx), axis(ry),
            trigger(lt), trigger(rt),
        )
    }

    private fun dpadButtonBits(): Int {
        var bits = 0
        if (dpad and DPad.UP != 0) bits = bits or (1 shl BIT_DPAD_UP)
        if (dpad and DPad.DOWN != 0) bits = bits or (1 shl BIT_DPAD_DOWN)
        if (dpad and DPad.LEFT != 0) bits = bits or (1 shl BIT_DPAD_LEFT)
        if (dpad and DPad.RIGHT != 0) bits = bits or (1 shl BIT_DPAD_RIGHT)
        return bits
    }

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
