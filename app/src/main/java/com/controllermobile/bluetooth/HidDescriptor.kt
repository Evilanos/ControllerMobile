package com.controllermobile.bluetooth

/**
 * HID Report Descriptor untuk gamepad generik.
 *
 * Urutan tombol dan sumbu sengaja mengikuti "Standard Gamepad" (W3C), karena
 * browser, gamepad tester, dan banyak game membaca controller yang tidak
 * dikenal berdasarkan urutan nomor tombol/sumbu.
 *
 * Layout input report (Report ID 1, 10 byte payload):
 *  byte 0-2 : 17 tombol (bit 0 = tombol 1) + 7 bit padding
 *             0 A/✕  1 B/○  2 X/□  3 Y/△  4 LB/L1  5 RB/R1  6 LT/L2  7 RT/R2
 *             8 View/Share  9 Menu/Options  10 L3  11 R3
 *             12 D-pad atas  13 bawah  14 kiri  15 kanan  16 Home/PS
 *  byte 3   : hat switch / D-pad (4 bit, 0..7, 8 = netral) + 4 bit padding
 *  byte 4   : stik kiri X    (X)
 *  byte 5   : stik kiri Y    (Y)
 *  byte 6   : stik kanan X   (Z)
 *  byte 7   : stik kanan Y   (Rx)
 *  byte 8   : trigger kiri   (Ry, 0..255)
 *  byte 9   : trigger kanan  (Rz, 0..255)
 *
 * Catatan: Windows menyimpan descriptor saat pairing. Setelah descriptor
 * diubah, HP harus di-unpair lalu dipasangkan ulang di PC.
 */
object HidDescriptor {
    const val REPORT_ID = 1
    const val BUTTON_COUNT = 17
    const val REPORT_SIZE = 10

    val DESCRIPTOR: ByteArray = intArrayOf(
        0x05, 0x01,             // Usage Page (Generic Desktop)
        0x09, 0x05,             // Usage (Game Pad)
        0xA1, 0x01,             // Collection (Application)
        0x85, REPORT_ID,        //   Report ID

        // 17 tombol
        0x05, 0x09,             //   Usage Page (Button)
        0x19, 0x01,             //   Usage Minimum (1)
        0x29, BUTTON_COUNT,     //   Usage Maximum (17)
        0x15, 0x00,             //   Logical Minimum (0)
        0x25, 0x01,             //   Logical Maximum (1)
        0x75, 0x01,             //   Report Size (1)
        0x95, BUTTON_COUNT,     //   Report Count (17)
        0x81, 0x02,             //   Input (Data, Var, Abs)
        0x75, 0x01,             //   Report Size (1)
        0x95, 0x07,             //   Report Count (7)
        0x81, 0x03,             //   Input (Const) padding

        // Hat switch (D-pad) untuk game DirectInput
        0x05, 0x01,             //   Usage Page (Generic Desktop)
        0x09, 0x39,             //   Usage (Hat switch)
        0x15, 0x00,             //   Logical Minimum (0)
        0x25, 0x07,             //   Logical Maximum (7)
        0x35, 0x00,             //   Physical Minimum (0)
        0x46, 0x3B, 0x01,       //   Physical Maximum (315)
        0x65, 0x14,             //   Unit (Degrees)
        0x75, 0x04,             //   Report Size (4)
        0x95, 0x01,             //   Report Count (1)
        0x81, 0x42,             //   Input (Data, Var, Abs, Null State)
        0x65, 0x00,             //   Unit (None)
        0x45, 0x00,             //   Physical Maximum (0) -> reset
        0x75, 0x04,             //   Report Size (4)
        0x95, 0x01,             //   Report Count (1)
        0x81, 0x03,             //   Input (Const) padding

        // Stik: X, Y (kiri), Z, Rx (kanan)
        0x09, 0x30,             //   Usage (X)
        0x09, 0x31,             //   Usage (Y)
        0x09, 0x32,             //   Usage (Z)
        0x09, 0x33,             //   Usage (Rx)
        0x15, 0x00,             //   Logical Minimum (0)
        0x26, 0xFF, 0x00,       //   Logical Maximum (255)
        0x75, 0x08,             //   Report Size (8)
        0x95, 0x04,             //   Report Count (4)
        0x81, 0x02,             //   Input (Data, Var, Abs)

        // Trigger analog: Ry (kiri), Rz (kanan)
        0x09, 0x34,             //   Usage (Ry)
        0x09, 0x35,             //   Usage (Rz)
        0x15, 0x00,             //   Logical Minimum (0)
        0x26, 0xFF, 0x00,       //   Logical Maximum (255)
        0x75, 0x08,             //   Report Size (8)
        0x95, 0x02,             //   Report Count (2)
        0x81, 0x02,             //   Input (Data, Var, Abs)

        0xC0                    // End Collection
    ).map { it.toByte() }.toByteArray()
}
