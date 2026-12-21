<p align="center">
  <img src="assets/caro-tv-logo.jpg" width="148" alt="CARO TV Remote Logo" />
</p>

# CARO TV Remote

[![Download Latest APK](https://img.shields.io/badge/Download-Latest%20APK-0A84FF?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Shibmagit/caro-tv-remote/releases/latest)
[![Changelog](https://img.shields.io/badge/Changelog-v1.5.0-0EA5E9?style=for-the-badge)](CHANGELOG.md)
[![Feedback & Issues](https://img.shields.io/badge/Feedback-Report%20Issue-16A34A?style=for-the-badge&logo=github)](https://github.com/Shibmagit/caro-tv-remote/issues/new/choose)
[![Initiated by Shivam](https://img.shields.io/badge/Initiated%20by-Shivam-7C3AED?style=for-the-badge)](https://github.com/Shibmagit)

**Initiated by Shivam** — A modern, easy-to-use Android phone remote for **CARO TV** boxes, with Wi-Fi, Bluetooth, and IR control in one clean app.

---

## Screenshots

<p align="center">
  <img src="screenshots/01-remote.png" width="24%" alt="Remote" />
  <img src="screenshots/02-pointer-airmouse.png" width="24%" alt="Air Mouse" />
  <img src="screenshots/03-tools.png" width="24%" alt="Tools" />
  <img src="screenshots/04-media-colors.png" width="24%" alt="Media & Colors" />
</p>
<p align="center">
  <img src="screenshots/05-numpad.png" width="24%" alt="Number Pad" />
  <img src="screenshots/06-settings.png" width="24%" alt="Settings" />
  <img src="screenshots/07-connection-mode.png" width="24%" alt="Connection Mode" />
  <img src="screenshots/08-wifi-adb-dialog.png" width="24%" alt="Wi-Fi ADB" />
</p>

---

## Download & Install

1. Tap **[Download Latest APK](https://github.com/Shibmagit/caro-tv-remote/releases/latest)** and save **`CARO-TV-Remote.apk`**.
2. Open the downloaded file on your phone and allow **Install unknown apps** if asked.
   *(If you still have the very first `v1.0.0` version installed, uninstall it once first. After that, every new update installs right over the old one.)*
3. Open **CARO TV Remote**, tap the mode pill at the top (`Wi-Fi` / `BT` / `IR`), and pick how you want to connect:
   - **Wi-Fi (Best overall):** Works with every button, fast touchpad, air mouse, typing, and voice search. Turn on debugging on your TV box once, then tap **IP / Scan** in the app to find your TV automatically.
   - **Bluetooth (No Wi-Fi needed):** Pair your phone with your TV box once in Android Bluetooth settings, then tap **Bluetooth** in the app. *(Works on Android 9+ phones.)*
   - **IR Blaster (Instant, no setup):** If your phone has a built-in infrared sensor, just point it at the TV box and start pressing buttons.

*(Tip: You can check for updates anytime inside the app under **Settings → Updates, Feedback & About**, or add this repository to **[Obtainium](https://github.com/ImranR98/Obtainium)**.)*

---

## Main Features (`v1.5.0`)

- **Clean, Clutter-Free Pages:**
  - **Remote:** Everyday essentials right up front — Power, Input, Mute, TV Settings, arrow pad with OK, Back/Home/Menu, Volume & Channel buttons, plus quick shortcuts to **Media** and **Numpad**.
  - **Pointer:** A dedicated full-sized **Touchpad** and **Air Mouse** screen (with a **Full Screen** expand button) so you have plenty of room to glide and scroll.
  - **Tools:** Easy access to **Media & Color Keys**, **Number Pad**, **TV App Shortcuts**, **IR Codes**, and **Connection Mode**.
  - **Settings:** Organized into neat categories instead of one long scrolling list.
- **Full-Screen View:** Hides your phone's bottom navigation bar while using the remote so the floating dock sits cleanly at the edge — swipe up from the bottom whenever you need it, or toggle this off in **Settings → Display & Navigation Bar**.
- **Smooth Touchpad & Air Mouse:**
  - Move the cursor with your finger or tilt your phone like a magic remote.
  - Scroll up, down, **or sideways** with two fingers or the edge scroll strips.
  - **Hold & Drag:** Lock the Drag button or double-tap and hold to drag items on screen.
  - Quick hand gestures: **2-finger tap** goes Back, **3-finger tap** goes Home.
- **Voice Typing & Pop-Up Keyboard:** Tap the **Mic** icon to speak what you want to search or type on your TV, or tap **Keyboard** to type in a clear pop-up box that never hides behind your phone's keyboard.
- **Make It Your Style:** Choose between **Liquid Glass**, **Nothing OS**, **Compact**, or **Classic** looks, switch between **Light**, **Dark**, or **Pure Black**, pick your favorite accent color, adjust button shapes, and fine-tune glass blur and opacity.
- **Crisp Vibration Feedback:** Clean, snappy click vibration on button presses (and optionally touchpad taps), with adjustable strength — and it never buzzes annoyingly while scrolling.
- **Helpful Pop-Ups & Built-In Updates:** Clear pop-up tips whenever something isn't connected or isn't supported in the current mode, with quick buttons to fix it.

See [CHANGELOG.md](CHANGELOG.md) for what changed in each release.

---

## Feedback & Suggestions

Found a bug, want a new theme, or using a different CARO TV box model?
- **[Report a bug or suggest a feature](https://github.com/Shibmagit/caro-tv-remote/issues/new/choose)**

---

## Technical Details (For Developers & Power Users)

Everything below covers protocols, hardware limits, source structure, and build instructions.

### Transport & Compatibility Notes
- **Target Hardware:** `UiSTB-20F` set-top box (Amlogic `gxlx` / `p281`).
- **Wi-Fi ADB (`<5 ms` binary input):**
  - Uses a persistent `shell:cat > /dev/input/event0` stream in `AdbTcpClient` with strict `OKAY` flow control, plus parallel `/24` LAN scanning on port `5555` (`LanScanner`).
  - Android `adbd` allows **one TCP client at a time** — disconnect any PC `adb` session before connecting from the phone (default address `192.168.254.10:5555`).
  - Optional **Shibma Launcher UDP Bridge** (default port `5566`, `BridgeUdpClient`) routes Air Mouse deltas, Hold & Drag frames, vertical/horizontal scrolling, and Home/Back gestures directly to Shibma Launcher.
- **Bluetooth HID (Android 9+ / API 28+):**
  - Composite HID descriptor emulating Keyboard + Consumer Media + Mouse (`BluetoothHidController`).
  - Android 7.1.2's `Generic.kl` does not map vendor-only keys (e.g., `Settings`, `Apps`, `Kodi`) over Bluetooth HID, and older box firmware may ignore Bluetooth mouse reports — use Wi-Fi ADB or IR for those.
  - Supports HID `AC Pan` (`0x0238`) for sideways scroll (falls back to `DPAD_LEFT` / `DPAD_RIGHT` in Universal D-Pad scroll mode).
- **IR Blaster (`ConsumerIrManager`):**
  - Transmits NEC `0x4040` frames at `38 kHz`. IR keyboard mode supports `0–9`, `.`, `@`, `Tab`, `Del`, and `Enter` (`A–Z` text requires Wi-Fi ADB or Bluetooth).
- **Air Mouse Sensors:**
  - `AirMouseController` uses tilt-invariant 3D gravity projection (`TYPE_GYROSCOPE` + `TYPE_ACCELEROMETER`, with automatic `ROTATION_VECTOR` fallback), stationary bias calibration, tremor deadzone, click stabilization, and radial acceleration. Sensors unregister when leaving the `Pointer` tab or on `ON_PAUSE`/`ON_STOP`.
- **UI, Insets & Rendering:**
  - Single-activity Jetpack Compose app (`minSdk = 24`, `targetSdk = 35`).
  - Sticky immersive navigation bar hiding via `WindowInsetsControllerCompat` (`BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`, `isNavigationBarContrastEnforced = false`, `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`, plus legacy `IMMERSIVE_STICKY` flags on API 24–29), re-applied in `onResume()` and `onWindowFocusChanged(true)` when IME is hidden.
  - `FloatingBottomDock` and `FullScreenPointerOverlay` bind dynamically to live `WindowInsets.navigationBars` values.
  - Liquid Glass uses `GraphicsLayer` backdrop capture, Android 12+ `RenderEffect` blur, and Android 13+ AGSL `RuntimeShader` optical refraction (`LiquidGlassEngine`), plus high refresh rate `Display.Mode` preference (`90/120 Hz`).
- **Haptics & Voice:**
  - `HapticManager` uses `VibrationEffect` with `USAGE_MEDIA` / `USAGE_GAME` attributes, optional LRA predefined effect mode, and independent button vs. touchpad-tap toggles.
  - Voice typing streams live results via `SpeechRecognizer` with fallback to system `RecognizerIntent`.
- **Signing & Upgrade Path:**
  - `v1.1.0+` releases are signed with a consistent release keystore via environment variables (`SIGNING_KEYSTORE_PATH`, `SIGNING_KEYSTORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`). The original debug-signed `v1.0.0` must be uninstalled once before moving to `v1.1.0+`.

### Repository Layout
- [`android-app/`](android-app/) — Android Studio / Gradle Kotlin + Jetpack Compose project (`com.uistb.remote`).
- [`spec/REMOTE_SPEC.md`](spec/REMOTE_SPEC.md) — Protocol, NEC pulse timings, and ADB-over-TCP guide.
- [`spec/remote-spec.json`](spec/remote-spec.json) — Machine-readable JSON with all 54 IR hex codes, 32-bit NEC frames, Linux scancodes, and Android keycodes.
- [`spec/raw/`](spec/raw/) — Original config files pulled from the box (`remote.conf`, `remote.tab`, `remote.cfg`, `Vendor_0001_Product_0001.kl`).

### Building from Source
Open [`android-app/`](android-app/) in **Android Studio** (JDK 17, Android SDK 35), or run with Gradle 8.9:

```bash
cd android-app
gradle testDebugUnitTest assembleDebug
```

For signed CI releases, configure `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` in GitHub Actions Secrets and run `gradle assembleRelease`.
