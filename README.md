# Controller Mobile

Turn your Android phone into a **Bluetooth gamepad for your PC**.

The phone registers itself as a real Bluetooth HID gamepad (using Android's
`BluetoothHidDevice` API), so **nothing needs to be installed on the PC**. Pair the
phone over Bluetooth and the PC sees a game controller.

## Features

- **Xbox or PlayStation layout**: Xbox uses A B X Y and LB/RB/LT/RT, with the left stick on top.
  PlayStation uses ✕ ○ □ △ and L1/R1/L2/R2, with the D-pad on top.
- **Two analog sticks, a D-pad that registers diagonals, and every standard button**:
  face buttons, bumpers, triggers, View/Menu (Share/Options), Home, L3/R3.
- **Analog triggers**: touch near the top of LT/RT for a light press and slide down for a full press.
  You can switch to digital (all-or-nothing) triggers.
- **Custom button layout**: drag controls anywhere and resize them. Each layout (Xbox/PS)
  keeps its own arrangement.
- **Stays connected in the background**: a foreground service with a status notification
  keeps the gamepad running after you leave the app.
- Multi-touch, haptic feedback, and full-screen landscape mode.

> **Project status:** early development. The app has not been widely tested on
> real devices yet, so expect rough edges. Bug reports are welcome.

## Requirements

| | |
|---|---|
| **Phone** | Android 9 (API 28) or newer, with Bluetooth. The phone must support the Bluetooth HID Device profile (see [Troubleshooting](#troubleshooting)). |
| **PC** | Windows 10/11 with Bluetooth. Other systems that support Bluetooth gamepads should also work. |
| **To build** | [Android Studio](https://developer.android.com/studio) (latest version). It includes the JDK and Android SDK it needs. |

iOS is not supported, because iPhones cannot act as Bluetooth HID devices.

## Installation

There is no prebuilt APK yet, so you build the app from source.

### Option A: Run directly from Android Studio

1. Clone the repository:
   ```bash
   git clone https://github.com/Evilanos/ControllerMobile.git
   ```
2. Open Android Studio, choose **File › Open**, and select the `ControllerMobile` folder.
3. Wait for **Gradle sync** to finish. The first sync downloads Gradle and the Android SDK, which can take several minutes.
4. Enable **USB debugging** on your phone:
   1. Go to **Settings › About phone** and tap **Build number** 7 times to unlock Developer options.
   2. Go to **Settings › Developer options** and turn on **USB debugging**.
5. Connect the phone by USB and accept the "Allow USB debugging?" prompt.
6. Select your phone in the device dropdown and click **Run ▶**.

> The Android emulator will not work, because it has no real Bluetooth hardware. Use a physical phone.

### Option B: Build an APK and install it manually

1. Follow steps 1–3 above.
2. In Android Studio, choose **Build › Build App Bundle(s) / APK(s) › Build APK(s)**.
3. The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.
4. Copy the APK to your phone and open it. Allow "Install unknown apps" when Android asks.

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

1. Pick the **Xbox** or **PlayStation** layout.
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

Positions are saved separately for the Xbox and PlayStation layouts.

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
- Button numbering is the same in both layouts, so ✕ = A, ○ = B, □ = X, △ = Y. The layout only changes how the controller looks.

## Troubleshooting

| Problem | What to try |
|---|---|
| Status says the phone does not support gamepad mode (*"tidak mendukung mode gamepad Bluetooth"*) | Some manufacturers disable the Bluetooth HID Device profile in their firmware. The app cannot work on that phone, so try another device. |
| PC pairs but does not show a gamepad in `joy.cpl` | Remove the pairing on both PC and phone, open the app first, then pair again. |
| **Hubungkan** (Connect) is greyed out | Wait until the status says Ready. If it is stuck, tap **Matikan gamepad** and then **Aktifkan gamepad**. |
| Error about another app using Bluetooth HID | Close any other app that turns the phone into a keyboard, mouse, or gamepad, then reopen this app. |
| Game ignores the controller | See [Using it in games](#using-it-in-games). The game probably only supports XInput. |
| Connection drops when the phone sleeps | Allow the app to run without battery restrictions: **Settings › Apps › Controller Mobile › Battery › Unrestricted**. |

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
│   ├── LayoutPrefs.kt           saved layout, trigger mode, button positions
│   └── ControlPlacements.kt     default positions and their saved format
└── ui/
    ├── HomeScreen.kt            layout picker and connection panel
    ├── ControllerScreen.kt      the controller itself
    ├── LayoutEditorScreen.kt    drag & resize editor
    ├── LayoutStyle.kt           labels and colors per layout
    └── components/              buttons, triggers, joystick, D-pad
```

The app's interface text is currently in Indonesian.
