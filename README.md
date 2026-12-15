# Controller Mobile

[![Latest release](https://img.shields.io/github/v/release/Evilanos/ControllerMobile?label=latest%20release)](https://github.com/Evilanos/ControllerMobile/releases/latest)
![Android 9+](https://img.shields.io/badge/Android-9%2B-3DDC84?logo=android&logoColor=white)

Turn your Android phone into a **Bluetooth gamepad for your PC**.

The phone registers itself as a real Bluetooth HID gamepad, so **nothing needs to be
installed on the PC**. Pair the phone over Bluetooth and the PC sees a game controller.

## Download

### [⬇ Download ControllerMobile.apk](https://github.com/Evilanos/ControllerMobile/releases/latest/download/ControllerMobile.apk)

This link always gives you the latest version. Older versions and release notes are on the
[Releases page](https://github.com/Evilanos/ControllerMobile/releases).

> **Project status:** early development. The app has not been widely tested on real
> devices yet, so expect rough edges. [Bug reports](https://github.com/Evilanos/ControllerMobile/issues) are welcome.

### Install on your phone

1. Open the download link above **on your Android phone**, or copy the APK to the phone.
2. Open `ControllerMobile.apk`. If Android asks, allow **Install unknown apps** for your browser or file manager.
3. Tap **Install**. If Google Play Protect shows a warning, tap **More details › Install anyway**.
   This is expected for apps installed outside the Play Store.

To update, download and install the new APK over the old one. Your settings are kept.

> **Updating from v0.1.0?** v0.1.1 changes how buttons are reported to the PC. After updating,
> remove the pairing on both the PC and the phone, then pair again. Otherwise Windows keeps
> using the old button layout and some buttons will not work.

## Features

- **Xbox, PlayStation or Switch layout**: Xbox uses A B X Y and LB/RB/LT/RT, with the left stick on top.
  PlayStation uses ✕ ○ □ △ and L1/R1/L2/R2, with the D-pad on top. Switch uses the Nintendo
  A B X Y arrangement (A on the right, B at the bottom), L/R/ZL/ZR and −/+.
- **Two analog sticks, a D-pad that registers diagonals, and every standard button**:
  face buttons, bumpers, triggers, View/Menu (Share/Options), Home, L3/R3.
- **Analog triggers**: touch near the top of LT/RT for a light press and slide down for a full press.
  You can switch to digital (all-or-nothing) triggers.
- **Custom button layout**: drag controls anywhere and resize them. Each layout
  keeps its own arrangement.
- **Your own design**: pick the button shape (round, rounded, square, hexagon) and style
  (outline, filled, transparent), the accent color and button transparency, or hide the labels.
- **Custom wallpaper**: use the layout's background, a solid color, or a picture from your gallery.
- **Stays connected in the background**: a foreground service with a status notification
  keeps the gamepad running after you leave the app.
- Multi-touch, haptic feedback, and full-screen landscape mode.

## Requirements

| | |
|---|---|
| **Phone** | Android 9 (API 28) or newer, with Bluetooth. The phone must support the Bluetooth HID Device profile (see [Troubleshooting](#troubleshooting)). |
| **PC** | Windows 10/11 with Bluetooth. Other systems that support Bluetooth gamepads should also work. |

iOS is not supported, because iPhones cannot act as Bluetooth HID devices.

## Usage

### 1. First launch

Open **Controller Mobile** and grant the permissions it asks for:
- **Nearby devices / Bluetooth** is required.
- **Notifications** is optional. It shows the gamepad status while the app is in the background.

The status card should show **"Siap — belum terhubung ke PC"** (Ready, not connected).

### 2. Pair the phone with your PC (one time)

1. In the app, tap **Buat HP terlihat** (Make phone discoverable) and allow it.
2. On Windows, open **Settings › Bluetooth & devices › Add device › Bluetooth**.
3. Select your phone's name and confirm the pairing code on both devices.

> **Already paired before?** If the phone was paired with this PC before you installed
> the app, remove the pairing on **both** the PC (*Remove device*) and the phone, then pair
> again. The PC only learns that the phone is a gamepad during pairing.

### 3. Connect

Under **Perangkat terpasang** (Paired devices), tap **Hubungkan** (Connect) next to your PC.
The status turns green: **"Terhubung ke …"** (Connected to …).

On later sessions you usually only need to open the app. It reconnects to the last PC automatically.

### 4. Play

1. Pick the **Xbox**, **PlayStation** or **Switch** layout.
2. Tap **Mulai Main** (Start playing) to open the full-screen controller.
3. Tap **Menu** at the top, or use the back gesture, to return to the home screen.

To check that Windows sees the gamepad, press `Win + R`, type `joy.cpl`, and press Enter.
**Controller Mobile** should appear in the list. Click **Properties** to watch the buttons and sticks respond.

### Customizing the button layout

1. On the home screen, tap **Atur posisi tombol** (Arrange buttons).
2. **Drag** any control to move it.
3. **Tap** a control to select it, then use the slider to resize it (60–160%).
4. Use **Panel ↓/↑** to move the editor panel if it covers a control you want to reach.
5. Tap **Simpan** (Save). **Reset** restores the default layout, and **Batal** (Cancel) discards changes.

Positions are saved separately for each layout.

### Customizing the look

On the home screen, tap **Ubah tampilan** (Change appearance). The preview on the left updates
as you change things, and every change is saved right away.

| Setting | Options |
|---|---|
| **Bentuk tombol** (Button shape) | Round, rounded, square, hexagon |
| **Gaya tombol** (Button style) | Outline, filled, transparent |
| **Transparansi tombol** (Transparency) | 30–100%, useful with a wallpaper |
| **Tampilkan label tombol** (Show labels) | Hide the letters/symbols for a clean look |
| **Warna aksen** (Accent color) | The layout's own color or one of 9 colors |
| **Tombol muka satu warna** (One-color face buttons) | Face buttons use the accent color |
| **Latar belakang** (Background) | The layout's color, a solid color, or a picture from your gallery. For pictures, use **Gelapkan gambar** (Darken) to keep the buttons easy to see |

**Kembalikan tampilan bawaan** (Restore default look) resets everything. The look applies to all layouts.

### Triggers

- **Analog** (default): the trigger value depends on where your finger is. Touch near the top for a
  light press and slide down for a full press.
- **Digital**: turn off the **Trigger analog** switch on the home screen. Triggers then go straight to full.

### Background mode and stopping the gamepad

The gamepad keeps running while you use other apps or after you close the app. A notification
shows its status. To stop it, tap **Matikan** (Turn off) in the notification, or **Matikan gamepad** on the home screen.

## Using it in games

Windows sees the phone as a **generic (DirectInput) gamepad**, not an Xbox (XInput) controller.

- **Steam games:** go to **Steam › Settings › Controller** and enable **Generic gamepad support**.
  Steam then maps the phone like any other controller, and it works in most games.
- **Non-Steam games that only support XInput:** add the game to Steam as a non-Steam game, or use
  a translation tool such as [x360ce](https://www.x360ce.com/).
- Buttons are sent by **position**, so the layout only changes how the controller looks.
  The bottom face button is always button 1 (Xbox A, PlayStation ✕, Switch B), the right one is
  button 2 (B, ○, A), the left one button 3 (X, □, Y) and the top one button 4 (Y, △, X).

## Troubleshooting

| Problem | What to try |
|---|---|
| Status says the phone does not support gamepad mode (*"tidak mendukung mode gamepad Bluetooth"*) | Some manufacturers disable the Bluetooth HID Device profile in their firmware. The app cannot work on that phone, so try another device. |
| PC pairs but does not show a gamepad in `joy.cpl` | Remove the pairing on both PC and phone, open the app first, then pair again. |
| **Hubungkan** (Connect) is greyed out | Wait until the status says Ready. If it is stuck, tap **Matikan gamepad** and then **Aktifkan gamepad**. |
| Error about another app using Bluetooth HID | Close any other app that turns the phone into a keyboard, mouse, or gamepad, then reopen this app. |
| Game ignores the controller | See [Using it in games](#using-it-in-games). The game probably only supports XInput. |
| Connection drops when the phone sleeps | Allow the app to run without battery restrictions: **Settings › Apps › Controller Mobile › Battery › Unrestricted**. |
| "App not installed" when updating | The installed copy was signed with a different key (for example, a build you made yourself). Uninstall it first, then install the downloaded APK. |

## Building from source

You only need this if you want to change the code. To just use the app, [download the APK](#download).

Requirements: [Android Studio](https://developer.android.com/studio), or JDK 17 plus the Android SDK (platform 35).

```bash
git clone https://github.com/Evilanos/ControllerMobile.git
cd ControllerMobile
./gradlew assembleDebug        # Windows: gradlew.bat assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. You can also open the folder
in Android Studio and press **Run ▶** with your phone connected over USB debugging.
The Android emulator will not work, because it has no real Bluetooth hardware.

### Publishing a release (maintainers)

Releases are built and published by GitHub Actions (`.github/workflows/release.yml`) when a
version tag is pushed:

```bash
git tag v0.2.0
git push origin v0.2.0
```

The workflow builds a signed APK and attaches it to a new GitHub Release as `ControllerMobile.apk`.
It needs these repository secrets (**Settings › Secrets and variables › Actions**):

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | The release keystore (`.jks`), base64-encoded |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Key alias inside the keystore |
| `KEY_PASSWORD` | Key password |

Always sign releases with the same keystore. Otherwise users cannot install updates over an older version.

## Project structure

```
app/src/main/java/com/controllermobile/
├── MainActivity.kt              navigation, permissions, full-screen mode
├── ControllerApp.kt             holds the gamepad manager and preferences
├── GamepadService.kt            foreground service + status notification
├── bluetooth/
│   ├── HidDescriptor.kt         HID report descriptor (16 buttons, hat, 2 sticks, 2 triggers)
│   ├── GamepadState.kt          input state → HID report bytes
│   └── HidGamepadManager.kt     HID registration, PC connection, report sending
├── data/
│   ├── LayoutPrefs.kt           saved layout, trigger mode, button positions, appearance
│   ├── ControlPlacements.kt     default positions and their saved format
│   ├── Appearance.kt            button shape/style, colors, background settings
│   └── WallpaperStore.kt        copies the chosen wallpaper into app storage
└── ui/
    ├── HomeScreen.kt            layout picker and connection panel
    ├── ControllerScreen.kt      the controller itself
    ├── LayoutEditorScreen.kt    drag & resize editor
    ├── AppearanceScreen.kt      look & wallpaper settings with live preview
    ├── LayoutStyle.kt           labels and colors per layout
    └── components/              buttons, triggers, joystick, D-pad, shapes
```

The app's interface text is currently in Indonesian.
