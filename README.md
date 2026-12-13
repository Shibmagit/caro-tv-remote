# CARO TV Remote

[![Download Latest APK](https://img.shields.io/badge/Download-Latest%20APK-0A84FF?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Shibmagit/caro-tv-remote/releases/latest)
[![Feedback & Issues](https://img.shields.io/badge/Feedback-Report%20Issue-16A34A?style=for-the-badge&logo=github)](https://github.com/Shibmagit/caro-tv-remote/issues/new/choose)
[![Initiated by Shivam](https://img.shields.io/badge/Initiated%20by-Shivam-7C3AED?style=for-the-badge)](https://github.com/Shibmagit)

**Initiated by Shivam** — Android remote control app and complete IR/ADB/Bluetooth specification for **CARO TV** set-top boxes (`UiSTB-20F` / Amlogic `gxlx` `p281`).

---

## Download & Install (CARO TV Users)

1. Tap **[Download Latest APK](https://github.com/Shibmagit/caro-tv-remote/releases/latest)** and download `CARO-TV-Remote.apk`.
2. Open the downloaded file on your Android phone and allow **Install unknown apps** if prompted. *(If upgrading from an older unsigned/debug `v1.0.0` build, uninstall it once before installing the signed `v1.1.0+` release; future updates will install smoothly over it.)*
3. Open **CARO TV Remote** and choose one of the 3 control modes:
   - **Bluetooth** *(Android 9+ phones — fastest wireless, no Wi-Fi or debugging needed)*:
     Turn **Bluetooth ON** on your CARO TV box (**Settings → Bluetooth**), pair your phone with `UiSTB-20F`, then tap the Bluetooth icon in the app.
   - **Wi-Fi ADB** *(any phone on the same Wi-Fi)*:
     Enable **Developer options → USB/Network debugging** on your CARO TV box, tap the Wi-Fi icon, enter your box's IP (default `192.168.254.10:5555`), and tap **Save & Connect**.
     *(Note: Android `adbd` accepts one TCP client at a time — disconnect any PC `adb` session first.)*
   - **IR Blaster** *(phones with built-in IR)*:
     Works immediately with zero pairing — point your phone at the CARO TV box.

*(Tip: Users with **[Obtainium](https://github.com/ImranR98/Obtainium)** can add `https://github.com/Shibmagit/caro-tv-remote` to get automatic update notifications, or use **Settings → Check Updates** inside the app.)*

---

## What's New in v1.1.0

- **Bluetooth HID Remote Mode (Android 9+):** Emulates a Bluetooth Keyboard, Media Remote, and Mouse directly with your CARO TV box.
- **~22× Faster Wi-Fi ADB + Auto-Scan:** Keeps a persistent interactive shell stream open with native `/dev/input/event0` scancodes, and includes a built-in **Auto-Scan Wi-Fi** button to find your CARO TV box even if its DHCP IP changes.
- **Interactive Touchpad / Mouse Mode:** Drag-to-move pointer, tap-to-click, and scroll across Bluetooth and Wi-Fi ADB (plus `0x47` IR mouse toggle).
- **Floating Keyboard Dialog:** Opens cleanly above your phone's soft keyboard with full typing in Wi-Fi ADB & Bluetooth HID, plus digits/symbols (`0-9`, `.`, `@`, `Tab`, `Enter`) in IR mode.
- **4 Themes + Custom Accent Colors + 120 FPS:**
  - **Liquid Glass** (Apple-inspired translucent panels, specular rims, blurred ambient light backdrop)
  - **Nothing OS** (monochrome dot-matrix grid, monospace labels, crisp borders)
  - **Compact** (dense one-handed layout)
  - **Classic** (clean Material 3)
  - **System / Light / Dark + AMOLED Pure Black**, custom RGB/Hex accent color picker, **Maximize 120 FPS** refresh mode, haptic toggle, keep-screen-awake toggle, repeat speed sliders, **Check Updates**, and **Feedback**.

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
