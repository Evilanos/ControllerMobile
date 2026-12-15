package com.controllermobile.bluetooth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GamepadReportTest {

    /** Jumlah bit semua item Input di descriptor (Report Size × Report Count). */
    private fun descriptorInputBits(descriptor: ByteArray): Int {
        var i = 0
        var reportSize = 0
        var reportCount = 0
        var bits = 0
        while (i < descriptor.size) {
            val prefix = descriptor[i].toInt() and 0xFF
            val dataSize = when (prefix and 0x03) { 3 -> 4; else -> prefix and 0x03 }
            var value = 0
            for (b in 0 until dataSize) value = value or ((descriptor[i + 1 + b].toInt() and 0xFF) shl (8 * b))
            when (prefix and 0xFC) {
                0x74 -> reportSize = value     // Report Size
                0x94 -> reportCount = value    // Report Count
                0x80 -> bits += reportSize * reportCount // Input
            }
            i += 1 + dataSize
        }
        return bits
    }

    private fun ByteArray.bit(n: Int) = (this[n / 8].toInt() shr (n % 8)) and 1

    private fun ByteArray.u8(index: Int) = this[index].toInt() and 0xFF

    @Test
    fun descriptorMatchesReportLength() {
        val bits = descriptorInputBits(HidDescriptor.DESCRIPTOR)
        assertEquals(HidDescriptor.REPORT_SIZE * 8, bits)
        assertEquals(HidDescriptor.REPORT_SIZE, GamepadState().toReport().size)
    }

    @Test
    fun buttonsUseStandardGamepadOrder() {
        val expected = mapOf(
            GamepadButton.A to 0, GamepadButton.B to 1, GamepadButton.X to 2, GamepadButton.Y to 3,
            GamepadButton.LB to 4, GamepadButton.RB to 5, GamepadButton.LT to 6, GamepadButton.RT to 7,
            GamepadButton.BACK to 8, GamepadButton.START to 9, GamepadButton.L3 to 10, GamepadButton.R3 to 11,
            GamepadButton.HOME to 16,
        )
        assertEquals(GamepadButton.entries.toSet(), expected.keys)
        expected.forEach { (button, bit) ->
            val report = GamepadState().withButton(button, true).toReport()
            assertEquals("$button harus di tombol $bit", 1, report.bit(bit))
            assertEquals("$button hanya menyalakan satu tombol", 1, (0 until 24).sumOf { report.bit(it) })
        }
    }

    @Test
    fun dpadSetsButtonsAndHat() {
        val cases = listOf(
            DPad.UP to Pair(12, 0),
            DPad.DOWN to Pair(13, 4),
            DPad.LEFT to Pair(14, 6),
            DPad.RIGHT to Pair(15, 2),
        )
        cases.forEach { (mask, expected) ->
            val report = GamepadState(dpad = mask).toReport()
            assertEquals(1, report.bit(expected.first))
            assertEquals(expected.second, report.u8(3) and 0x0F)
        }
        val diagonal = GamepadState(dpad = DPad.UP or DPad.RIGHT).toReport()
        assertTrue(diagonal.bit(12) == 1 && diagonal.bit(15) == 1)
        assertEquals(1, diagonal.u8(3) and 0x0F)
        assertEquals(8, GamepadState().toReport().u8(3) and 0x0F) // netral
    }

    @Test
    fun axesAreInStandardOrder() {
        val report = GamepadState(lx = -1f, ly = 1f, rx = 1f, ry = -1f, lt = 1f, rt = 0f).toReport()
        assertEquals(0, report.u8(4))     // stik kiri X
        assertEquals(255, report.u8(5))   // stik kiri Y
        assertEquals(255, report.u8(6))   // stik kanan X
        assertEquals(0, report.u8(7))     // stik kanan Y
        assertEquals(255, report.u8(8))   // trigger kiri
        assertEquals(0, report.u8(9))     // trigger kanan
        val centered = GamepadState().toReport()
        (4..7).forEach { assertEquals(128, centered.u8(it)) }
    }
}
