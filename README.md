# CARO TV Remote

Android remote control app and complete IR/ADB specification for **CARO TV** set-top boxes (`UiSTB-20F` / Amlogic `gxlx` `p281`).

## Features
- **IR Blaster mode** (`ConsumerIrManager` @ `38000` Hz, NEC custom code `0x4040`, button hold repeat frames) — works out-of-the-box on any phone with an IR blaster, no Wi-Fi setup needed.
- **Wi-Fi ADB mode** (pure-Kotlin ADB-over-TCP client, default `192.168.254.10:5555`) — works on phones without an IR blaster when USB/Network Debugging is enabled on the CARO TV box. Includes remote text typing.
- **Full button & hex map** — All 53 mapped keys from the box's `/system/etc/remote.conf`, plus a searchable **Hex Codes** tab to inspect and test any button.

## Repository Layout

- [`android-app/`](android-app/) — Android Studio / Gradle Kotlin + Jetpack Compose project (`CARO TV Remote`, package `com.uistb.remote`).
- [`spec/REMOTE_SPEC.md`](spec/REMOTE_SPEC.md) — Protocol, NEC pulse timings, and ADB-over-TCP guide.
- [`spec/remote-spec.json`](spec/remote-spec.json) — Machine-readable JSON with all 54 IR hex codes, 32-bit NEC frames, Linux scancodes, and Android keycodes.
- [`spec/raw/`](spec/raw/) — Original config files pulled from the box (`remote.conf`, `remote.tab`, `remote.cfg`, `Vendor_0001_Product_0001.kl`).

## Installing (for CARO TV Users)

1. Download the latest `CARO-TV-Remote.apk` from the repository's **Releases** page (once published) and install it on your Android phone.
2. **If your phone has an IR blaster:** Select **IR Blaster** at the top and point your phone at the CARO TV box.
3. **If your phone has no IR blaster:**
   - Enable **Developer options → USB/Network debugging** on your CARO TV box.
   - Make sure your phone and CARO TV box are on the same Wi-Fi network.
   - Tap the Wi-Fi icon in the app, enter your CARO TV box's IP address (default `192.168.254.10`, port `5555`), and tap **Save & Connect**.
   - *(Note: Android `adbd` accepts one TCP client at a time, so disconnect any other `adb` session before connecting from the phone.)*

## Building from Source

Open [`android-app/`](android-app/) in **Android Studio** (JDK 17, Android SDK 35), or run with Gradle 8.9:

```bash
cd android-app
gradle testDebugUnitTest assembleDebug
```

The debug APK will be generated at `android-app/app/build/outputs/apk/debug/app-debug.apk`.
