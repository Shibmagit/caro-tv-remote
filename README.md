<p align="center">
  <img src="assets/caro-tv-logo.jpg" width="148" alt="CARO TV Remote Logo" />
</p>

# CARO TV Remote

[![Download Latest APK](https://img.shields.io/badge/Download-Latest%20APK-0A84FF?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Shibmagit/caro-tv-remote/releases/latest)
[![Changelog](https://img.shields.io/badge/Changelog-v1.4.0-0EA5E9?style=for-the-badge)](CHANGELOG.md)
[![Feedback & Issues](https://img.shields.io/badge/Feedback-Report%20Issue-16A34A?style=for-the-badge&logo=github)](https://github.com/Shibmagit/caro-tv-remote/issues/new/choose)
[![Initiated by Shivam](https://img.shields.io/badge/Initiated%20by-Shivam-7C3AED?style=for-the-badge)](https://github.com/Shibmagit)

**Initiated by Shivam** — Open-source Android remote control app and complete IR / ADB / Bluetooth specification for **CARO TV** set-top boxes (`UiSTB-20F` / Amlogic `gxlx` `p281`).

---

## Download & Install (For CARO TV Users)

1. Tap **[Download Latest APK](https://github.com/Shibmagit/caro-tv-remote/releases/latest)** and download **`CARO-TV-Remote.apk`**.
2. Open the downloaded file on your Android phone and allow **Install unknown apps** if prompted.
   *(If upgrading from the older debug-signed `v1.0.0`, uninstall `v1.0.0` once before installing the signed `v1.1.0+` release; all future updates will install smoothly right over it.)*
3. Open **CARO TV Remote** and choose any of the 3 control modes:
   - **Wi-Fi ADB** *(fastest full-featured control including Touchpad & all box buttons)*:
     Enable **Developer options → USB/Network debugging** on your CARO TV box, tap the **Wi-Fi** icon in the app, and tap **Auto-Scan Wi-Fi for CARO TV** (or enter your box's IP, default `192.168.254.10:5555`).
     *(Note: Android `adbd` accepts one TCP client at a time — disconnect any PC `adb` session first.)*
   - **Bluetooth** *(Android 9+ phones — instant wireless keys without Wi-Fi or debugging)*:
     Turn **Bluetooth ON** on your CARO TV box (**Settings → Bluetooth**), pair your phone with `UiSTB-20F`, then tap the **Bluetooth** icon in the app to connect.
     *(Note: Android 7.1.2's `Generic.kl` does not map vendor-only keys like `Settings`/`Apps`/`Kodi` over Bluetooth HID, and some boxes ignore Bluetooth mouse reports — use Wi-Fi ADB or IR for those.)*
   - **IR Blaster** *(phones with built-in IR)*:
     Works immediately with zero pairing — point your phone at the CARO TV box.

*(Tip: Users with **[Obtainium](https://github.com/ImranR98/Obtainium)** can add `https://github.com/Shibmagit/caro-tv-remote` for automatic update alerts, or tap **Settings → Check Updates** inside the app.)*

---

## Key Features (`v1.4.0`)

- **Apple-Inspired Liquid Glass Architecture:** Real-time GPU backdrop blur, vibrancy, and AGSL rounded-box edge lens refraction (Android 12/13+), specular meniscus highlights, blurred multi-orb backdrop, overlaid floating top pill & segmented transport capsule, and a sliding-pill **Floating Bottom Glass Dock**.
- **3 Control Modes:** Fast binary Wi-Fi ADB (`<5 ms`, auto-scan LAN), Bluetooth HID Keyboard/Media/Mouse (Android 9+), and NEC 38 kHz IR Blaster (`0x4040`).
- **Full-Screen Touchpad & Air Mouse + Hold & Drag + Gestures:**
  - Expand either **Touchpad** or **Air Mouse** into an immersive **Full-Screen Pointer Canvas** with vertical (`V SCRL`) & sideways edge strips, bottom Click / Back / Drag Lock / Scroll / Home / Mic / Keyboard controls, and instant **Touchpad <-> Air Mouse** toggle.
  - **Hold & Drag:** Lock Left-Drag with the **Drag** pill OR **double-tap & hold then slide** anywhere on Touchpad/Air Mouse across Wi-Fi ADB, Bluetooth HID, and Shibma UDP Bridge.
  - **Up/Down Scroll & Multi-Finger Gestures:** 2-finger vertical/sideways drag, right-edge `V SCRL` strip in **both** Touchpad & Air Mouse, 2-finger tap (`Back`), and 3-finger tap (`Home`).
  - Tilt-invariant 3D gyroscope aiming (`TYPE_GYROSCOPE` + `ACCELEROMETER`, with `ROTATION_VECTOR` fallback), Hold/Pause Clutch, Re-center, Sensitivity, Smoothing, and Invert Y-Axis controls.
- **2D Touchpad (Vertical & Sideways Scrolling):**
  - **1-finger slide** with acceleration curve + **tap to click**.
  - **2-finger drag** vertically or horizontally anywhere on the pad, **right-edge Vertical Scroll Strip**, **bottom Sideways Scroll Strip**, and holdable Scroll Up/Down buttons.
  - **Scroll Mode** (`Mouse Wheel` or `Universal D-Pad`), **Natural Scrolling**, **Touchpad Sensitivity (`0.8x–4.0x`)**, and **Scroll Speed (`0.5x–3.0x`)** sliders.
- **Voice Typing & Floating Keyboard Dialog:** Tap the **Mic** icon to dictate searches/URLs straight to your TV with live Liquid Glass listening feedback, or tap **Keyboard** to type (full A–Z & voice in Wi-Fi ADB & Bluetooth; digits & symbols `0-9`, `.`, `@`, `Tab`, `Enter` in IR mode).
- **4 Themes & Deep Visual Customizability:**
  - **Liquid Glass** (Apple-inspired translucent panels, specular rims, animated blurred ambient orbs, adjustable glass opacity)
  - **Nothing OS** (monochrome dot-matrix grid, monospace labels, hairline borders, signature accent dot)
  - **Compact** (dense one-handed layout)
  - **Classic** (Material 3)
  - **System / Light / Dark + AMOLED Pure Black**, 8 accent presets + custom RGB/Hex picker, **Button Shape** (`Sharp` / `Rounded` / `Pill`), and **Maximize 120 FPS Animations**.
- **Premium Hardware Haptics (`HapticManager`):**
  - Reliable hardware pulse (`USAGE_MEDIA` / `USAGE_GAME` `VibrationEffect`) + optional **LRA Predefined Effect Mode** and live **Test Vibration Now** button — **never fires while scrolling**.
  - Independent toggles for **Button Haptics** and **Touchpad Tap Haptics**, plus **Tick / Crisp / Strong** feel selector.
- **Helpful Pop-Ups & In-App Updates:** Clear error/mode pop-up dialogs with 1-tap fix actions, **Check Updates** against GitHub Releases, and **Feedback** links.

See [CHANGELOG.md](CHANGELOG.md) for full release notes.

---

## Feedback & Contributing

Have a bug, theme idea, or a different CARO TV box model?
- **[Report a bug or request a feature](https://github.com/Shibmagit/caro-tv-remote/issues/new/choose)**

---

## Repository Layout

- [`android-app/`](android-app/) — Android Studio / Gradle Kotlin + Jetpack Compose project (`CARO TV Remote`, package `com.uistb.remote`).
- [`spec/REMOTE_SPEC.md`](spec/REMOTE_SPEC.md) — Protocol, NEC pulse timings, and ADB-over-TCP guide.
- [`spec/remote-spec.json`](spec/remote-spec.json) — Machine-readable JSON with all 54 IR hex codes, 32-bit NEC frames, Linux scancodes, and Android keycodes.
- [`spec/raw/`](spec/raw/) — Original config files pulled from the box (`remote.conf`, `remote.tab`, `remote.cfg`, `Vendor_0001_Product_0001.kl`).

## Building from Source

Open [`android-app/`](android-app/) in **Android Studio** (JDK 17, Android SDK 35), or run with Gradle 8.9:

```bash
cd android-app
gradle testDebugUnitTest assembleDebug
```

To build a signed release APK via CI, configure `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` in GitHub Actions Secrets and run `gradle assembleRelease`.
