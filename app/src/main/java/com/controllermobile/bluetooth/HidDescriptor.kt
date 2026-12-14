package com.controllermobile.bluetooth

/**
 * HID Report Descriptor untuk gamepad generik.
 *
 * Layout input report (Report ID 1, 9 byte payload):
 *  byte 0-1 : 16 tombol (bit 0 = tombol 1)
 *  byte 2   : hat switch / D-pad (4 bit, 0..7, 8 = netral) + 4 bit padding
 *  byte 3   : stik kiri X   (0..255, 128 = tengah)
 *  byte 4   : stik kiri Y
 *  byte 5   : stik kanan X  (Z)
 *  byte 6   : stik kanan Y  (Rz)
 *  byte 7   : trigger kiri  (Rx, 0..255)
 *  byte 8   : trigger kanan (Ry, 0..255)
 */
object HidDescriptor {
    const val REPORT_ID = 1

    val DESCRIPTOR: ByteArray = intArrayOf(
        0x05, 0x01,             // Usage Page (Generic Desktop)
        0x09, 0x05,             // Usage (Game Pad)
        0xA1, 0x01,             // Collection (Application)
        0x85, REPORT_ID,        //   Report ID

        // 16 tombol
        0x05, 0x09,             //   Usage Page (Button)
        0x19, 0x01,             //   Usage Minimum (1)
        0x29, 0x10,             //   Usage Maximum (16)
        0x15, 0x00,             //   Logical Minimum (0)
        0x25, 0x01,             //   Logical Maximum (1)
        0x75, 0x01,             //   Report Size (1)
        0x95, 0x10,             //   Report Count (16)
        0x81, 0x02,             //   Input (Data, Var, Abs)

        // Hat switch (D-pad)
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

        // Stik analog: X, Y (kiri), Z, Rz (kanan)
        0x09, 0x30,             //   Usage (X)
        0x09, 0x31,             //   Usage (Y)
        0x09, 0x32,             //   Usage (Z)
        0x09, 0x35,             //   Usage (Rz)
        0x15, 0x00,             //   Logical Minimum (0)
        0x26, 0xFF, 0x00,       //   Logical Maximum (255)
        0x75, 0x08,             //   Report Size (8)
        0x95, 0x04,             //   Report Count (4)
        0x81, 0x02,             //   Input (Data, Var, Abs)

        // Trigger analog: Rx (kiri), Ry (kanan)
        0x09, 0x33,             //   Usage (Rx)
        0x09, 0x34,             //   Usage (Ry)
        0x15, 0x00,             //   Logical Minimum (0)
        0x26, 0xFF, 0x00,       //   Logical Maximum (255)
        0x75, 0x08,             //   Report Size (8)
        0x95, 0x02,             //   Report Count (2)
        0x81, 0x02,             //   Input (Data, Var, Abs)

        0xC0                    // End Collection
    ).map { it.toByte() }.toByteArray()
}
