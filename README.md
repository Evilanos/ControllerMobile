# Controller Mobile

Aplikasi Android yang mengubah HP menjadi **gamepad Bluetooth** untuk PC.
HP terdaftar di PC sebagai perangkat HID gamepad asli (pakai API `BluetoothHidDevice`),
jadi **tidak perlu install aplikasi apa pun di PC**: cukup pasangkan Bluetooth HP dengan PC.

Fitur:

- Pilih layout **Xbox** (A B X Y, LB/RB/LT/RT, stik kiri di atas)
  atau **PlayStation** (✕ ○ □ △, L1/R1/L2/R2, D-pad di atas).
- **Tetap aktif di background**: koneksi dijaga foreground service dengan notifikasi
  (ada tombol *Matikan*), jadi gamepad tidak putus saat app ditutup atau pindah aplikasi.
- **Trigger analog**: sentuh bagian atas LT/RT = ringan, geser ke bawah = penuh.
  Bisa diganti ke mode digital lewat switch di Home.
- **Atur posisi tombol**: geser tombol untuk memindah, ketuk untuk mengubah ukuran
  (60–160%). Posisi disimpan terpisah untuk layout Xbox dan PS, dan bisa di-reset.

## Kebutuhan

- Android Studio (versi terbaru; JDK 17 bawaan Android Studio sudah cukup)
- HP Android **9 (API 28) ke atas** yang mendukung profil Bluetooth HID Device
- PC dengan Bluetooth (Windows 10/11)

## Build & jalankan

1. Buka folder `D:\ControllerMobile` di Android Studio (File › Open).
2. Tunggu Gradle sync selesai (Android Studio akan mengunduh Gradle 8.9 dan SDK 35 kalau belum ada).
3. Sambungkan HP (USB debugging aktif), lalu tekan **Run**.

## Cara menyambungkan ke PC

1. Buka aplikasi dan izinkan akses Bluetooth.
2. Tekan **Buat HP terlihat**.
3. Di PC: *Settings › Bluetooth & devices › Add device › Bluetooth*, lalu pilih nama HP.
4. Setelah terpasang, tekan **Hubungkan** di nama PC pada daftar perangkat.
5. Pilih layout, lalu tekan **Mulai Main**.

> Kalau HP **sudah pernah** dipasangkan dengan PC sebelum aplikasi ini dipasang, hapus dulu
> pasangannya (Remove device) di PC dan di HP, lalu pasangkan ulang. PC hanya membaca
> daftar layanan HP (termasuk "gamepad") saat proses pairing.

Cek apakah PC sudah mengenali: tekan `Win + R`, ketik `joy.cpl`. "Controller Mobile"
harus muncul, dan tombol/stik bisa dites di *Properties*.

## Struktur kode

```
app/src/main/java/com/controllermobile/
├── MainActivity.kt              navigasi, izin Bluetooth, mode layar penuh
├── ControllerApp.kt             menyimpan instance manager & preferensi
├── GamepadService.kt            foreground service + notifikasi (aktif di background)
├── bluetooth/
│   ├── HidDescriptor.kt         HID report descriptor (16 tombol, D-pad, 2 stik, 2 trigger)
│   ├── GamepadState.kt          state input → byte report
│   └── HidGamepadManager.kt     registrasi HID, koneksi ke PC, kirim report
├── data/
│   ├── LayoutPrefs.kt           simpan layout, mode trigger, posisi tombol
│   └── ControlPlacements.kt     posisi default & format simpan posisi tombol
└── ui/
    ├── HomeScreen.kt            pilih layout + panel koneksi
    ├── ControllerScreen.kt      tampilan controller (posisi bebas)
    ├── LayoutEditorScreen.kt    editor posisi & ukuran tombol
    ├── LayoutStyle.kt           label, warna, dan posisi per layout
    └── components/              tombol, trigger, joystick, D-pad
```

Tombol di layout Xbox dan PS dikirim ke PC dengan nomor yang sama sesuai posisinya
(A = ✕, B = ○, X = □, Y = △). Jadi yang berubah hanya tampilannya.

## Batasan yang perlu diketahui

- **Hanya Android.** iOS tidak mengizinkan aplikasi menjadi perangkat Bluetooth HID.
- **DirectInput, bukan XInput.** Windows mengenali HP sebagai gamepad generik (DirectInput).
  Game lewat Steam aman: aktifkan *Steam › Settings › Controller › Generic gamepad support*.
  Game di luar Steam yang hanya mendukung XInput butuh alat penerjemah seperti x360ce.
- Beberapa merek HP mematikan profil HID Device di firmware. Kalau begitu, aplikasi
  akan menampilkan status "tidak mendukung mode gamepad Bluetooth".
