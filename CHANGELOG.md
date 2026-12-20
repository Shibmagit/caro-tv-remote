# Changelog

All notable changes to **CARO TV Remote** (*Initiated by Shivam*) are documented in this file.

## [v1.5.0] — 2026-12-20

### Changed & Fixed
- **Clean Multi-Page Restructuring:**
  - Decluttered the main **Remote** home screen down to essentials — Power/Input/Mute/Settings utility strip, centerpiece **D-Pad / OK**, Navigation Capsule, **VOL / CH** rockers, and 2 quick-open tiles (**Media** and **Numpad**).
  - Moved **Touchpad & Air Mouse** to its own dedicated **Pointer** tab with a larger gesture canvas and quick **Full Screen / Voice / Type** actions (Air Mouse sensors automatically pause/stop when leaving the page or backgrounding the app).
  - Added a dedicated **Tools** hub launching separate focused pages for **Media & Color Keys**, **Number Pad**, **TV App Shortcuts**, **IR Hex & Keycodes**, and the new **Connection Mode** dialog (`Wi-Fi ADB` / `Bluetooth HID` / `IR Blaster`).
  - Split **Settings** into 5 organized category sub-pages (**Appearance & Liquid Glass**, **Haptics & Button Feel**, **Touchpad, Air Mouse & Voice**, **Display & Navigation Bar**, and **Updates, Feedback & About**) with live value subtitles and full `< Back` navigation.
  - Replaced the double stacked top chrome with a single slim floating glass bar featuring a live clickable **Mode Pill** (`Wi-Fi` / `BT` / `IR`), **Voice Mic**, and **Keyboard**.
- **System Navigation Bar Hiding (Sticky Immersive Mode):**
  - Added reliable sticky immersive navigation bar hiding across Android 7–15 (`WindowInsetsControllerCompat` with `BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`, `isNavigationBarContrastEnforced = false`, `shortEdges` cutout support, and legacy `IMMERSIVE_STICKY` flags for API 24–29).
  - Re-applies immersive mode on `onResume()` and `onWindowFocusChanged(true)` (skipping when the soft keyboard is visible) so OEM skins (MIUI/HyperOS, ColorOS, OneUI, etc.) keep the bar hidden after closing dialogs, voice prompts, or system pickers.
  - Added **Hide System Navigation Bar** toggle under **Settings → Display & Navigation Bar** (default ON).
- **Fixed Floating Bottom Dock & Full-Screen Pointer Insets:**
  - Replaced static double padding on `FloatingBottomDock` and `FullScreenPointerOverlay` with live `WindowInsets.navigationBars` detection so the dock sits flush (`12 dp`) when the nav bar is hidden and hugs cleanly (`4 dp`) above visible bars instead of hovering awkwardly high.

## [v1.4.0] — 2026-12-18

### Added & Improved
- **Full-Screen Touchpad & Air Mouse Mode:** Tap the **Expand (`[ ]`)** button on either Touchpad or Air Mouse to open an edge-to-edge full-screen pointer canvas with quick Touchpad <-> Air Mouse switching, live reticle visuals, right-edge **Vertical (`V SCRL`)** & bottom **Sideways Scroll** strips, and quick Voice / Keyboard / Home buttons.
- **Hold & Drag (Touchpad + Air Mouse):**
  - Added **Drag-Lock (`Drag`)** toggle pill across regular & full-screen pads PLUS **Double-Tap & Hold then Slide** trackpad-style dragging across **Wi-Fi ADB** (`BTN_LEFT` binary event stream), **Bluetooth HID** (persistent button mask), and **Shibma Launcher UDP Bridge (`drag` frames)**.
- **Up/Down Scroll & Multi-Finger Gestures in Air Mouse:**
  - Added 2-finger Up/Down & Left/Right scrolling and a dedicated right-edge **Vertical Scroll (`V SCRL`)** strip directly inside **Air Mouse** (plus holdable `▲`/`▼` scroll buttons).
  - Added **2-finger quick tap (`Back`)** and **3-finger quick tap (`Home`)** gestures on both Touchpad and Air Mouse surfaces.
- **Cross-App Shibma UDP Routing:** When **Shibma UDP Bridge** is active, vertical/sideways scrolls and Home/Back gestures route seamlessly alongside Air Mouse aiming & Hold-and-Drag so third-party apps on TV can be navigated smoothly too.

## [v1.3.0] — 2026-12-18

### Added & Updated
- **Gyroscope Air Mouse Control:**
  - Added a 3-mode **D-Pad | Touchpad | Air Mouse** segmented switcher on the main remote screen.
  - Built `AirMouseController` with tilt-invariant 3D gravity projection (`TYPE_GYROSCOPE` + `TYPE_ACCELEROMETER`, plus automatic `ROTATION_VECTOR` fallback on phones without a dedicated gyro), stationary bias calibration, tremor deadzone, radial precision acceleration curve, and click-stabilization so tapping Click never shakes your pointer off small buttons.
  - Added an interactive Liquid Glass **Air Mouse HUD** featuring a live reactive crosshair reticle, finger micro-adjustments on the pad, **Hold/Pause (Clutch)** and **Center** buttons, stabilized **Click (OK)**, **Back**, vertical scroll buttons, and a **SIDEWAYS SCROLL** strip.
  - Added **Shibma Launcher UDP Bridge (Port 5566)** option (`BridgeUdpClient`) alongside native Wi-Fi ADB binary mouse events and Bluetooth HID mouse reports, plus **Air Mouse Sensitivity**, **Air Mouse Smoothing**, and **Invert Vertical Axis** settings.
  - Automatically unregisters motion sensors when switching away from Air Mouse, switching tabs, or backgrounding the app.
- **Refreshed CARO TV Remote App Icon:**
  - Updated the launcher icon, round icon, Settings emblem, and repository branding artwork to the new green-and-gold Liquid Glass **Caro TV Remote** badge.
- *(Includes all unreleased `v1.2.0` features in the published release APK: Apple-style Liquid Glass refraction & blur overhaul, floating bottom dock, 2-finger & strip Sideways Scrolling, and live Voice Typing.)*

## [v1.2.0] — 2026-12-17

### Added & Revamped
- **Authentic Apple-Style Liquid Glass Overhaul:**
  - Real-time GPU backdrop capture (`GraphicsLayer`) with Android 12+ `RenderEffect` blur & vibrancy boost plus an Android 13+ AGSL `RuntimeShader` (`LiquidGlassEngine`) delivering rounded-box edge lens refraction, subtle chromatic rim dispersion, meniscus highlights, and spring press bloom (`SpringHoldButton` & `ThemedPanel`).
  - Enhanced blurred multi-orb luminous ambient backdrop (`AmbientBackdrop`) with overlaid content scrolling smoothly beneath the translucent chrome.
- **Redesigned App Architecture:**
  - Replaced the flat top tab strip with an overlaid **Floating Liquid Glass Top Bar** (status dot, live command readout, 1-tap Voice Mic, Keyboard, and Connection controls), a spring-animated **Segmented Transport Pill** (`Wi-Fi ADB` | `Bluetooth` | `IR Blaster`), and a sliding-pill **Floating Bottom Glass Dock** (`Remote` | `Numpad` | `Codes` | `Settings`) that refracts scrolling controls underneath.
  - Unified Navigation Glass Capsule (`Back`, `Home`, `Menu`, `Mouse`) and segmented `D-Pad | Touchpad` switcher.
- **Sideways (Horizontal) Scrolling on Touchpad:**
  - Added **2-finger horizontal swipe** anywhere on the touchpad AND a dedicated bottom **SIDEWAYS SCROLL** strip (`◄ / ►`).
  - Sends native HID `AC Pan` (`0x0238`) over Bluetooth HID (or `DPAD_LEFT`/`DPAD_RIGHT` in D-Pad Scroll mode, Wi-Fi ADB, and IR).
- **Voice Typing to TV:**
  - Added a 1-tap **Mic** button in both the top bar and the floating Keyboard dialog.
  - Streams live speech recognition via an animated Liquid Glass **Voice Listening Overlay** (`SpeechRecognizer`, with automatic fallback to system `RecognizerIntent`).
  - Configurable **Auto-Send Voice Typing** and **Submit Enter After Voice** toggles in Settings.

## [v1.1.0] — 2026-12-13

### Added
- **Bluetooth HID Remote Mode (Android 9+):** Emulates a composite Bluetooth Keyboard + Consumer Media Remote + Mouse so you can control CARO TV boxes without Wi-Fi or USB debugging. Includes a redesigned scrollable paired-device picker prioritizing `UiSTB` / `CARO` boxes.
- **Zero-Fork Binary Wi-Fi ADB Stream:** Upgraded `AdbTcpClient` to open a persistent `shell:cat > /dev/input/event0` stream with strict `OKAY` flow control—cutting latency from ~1.58 s to near-instant and eliminating cursor drift/lag.
- **Auto-Scan Wi-Fi Discovery:** Added a parallel `/24` LAN scanner (`LanScanner`) in the Wi-Fi ADB dialog to automatically discover CARO TV boxes on port `5555` even when their DHCP IP changes.
- **Interactive Touchpad with Smooth Coalesced Two-Finger & Edge Scroll:**
  - Drag anywhere with 1 finger (with non-linear acceleration) and tap to click.
  - Scroll smoothly in both **Wi-Fi ADB** (`REL_WHEEL`) and **Bluetooth HID** (HID Mouse Wheel) using **two-finger vertical drag**, the **right-edge Touch Scroll Strip**, or **holdable Scroll Up/Down buttons**.
  - Added **Touchpad Scroll Mode** (**Mouse Wheel** vs **Universal D-Pad** for Android TV launchers/apps that ignore wheel events).
- **Floating Keyboard Dialog:** Opens cleanly centered above the soft keyboard with `imePadding()` so typed text is always visible. Supports full typing in Wi-Fi ADB and Bluetooth HID, plus digits/symbols (`0-9`, `.`, `@`, `Tab`, `Del`, `Enter`) in IR mode.
- **4 Theme Styles + Maximum Customizability:**
  - **Liquid Glass** (Apple-inspired translucent panels, specular rim borders, animated blurred ambient orbs, adjustable glass opacity)
  - **Nothing OS** (monochrome dot-matrix grid, monospace labels, hairline borders, signature accent dot)
  - **Compact** (dense one-handed layout)
  - **Classic** (Material 3)
  - **System / Light / Dark + AMOLED Pure Black**, 8 accent presets + custom RGB/Hex sliders, **Button Shape** (`Sharp` / `Rounded` / `Pill`), and **Reset All Settings**.
- **120 FPS High-Refresh Animations:** Requests the device's highest `Display.Mode` refresh rate (90/120 Hz on supported phones) alongside GPU-accelerated spring button animations.
- **Premium Hardware Haptics (`HapticManager`):**
  - Uses Android `Vibrator` / `VibrationEffect` with `USAGE_MEDIA` / `USAGE_GAME` attributes so crisp haptics work reliably across both ERM and LRA motors even if system touch vibration is turned off, plus a live **Test Vibration Now** button and optional **LRA Predefined Effect Mode** toggle.
  - Separate toggles for **Button Haptics** and **Touchpad Tap Haptics** (haptics never fire while sliding or scrolling), plus selectable **Tick / Crisp / Strong** haptic feel.
- **Actionable Error & Mode Pop-Up Dialogs:** Clear pop-up guidance with one-tap actions for connection errors, unsupported Android 7 Bluetooth HID vendor keys, and IR touchpad mode.
- **Update Checker, Feedback & Attribution:** In-app GitHub Release update checker, GitHub Issue templates, and **Initiated by Shivam** credits in Settings, `README.md`, and `LICENSE`.
- **Consistent Release APK Signing:** Added environment-driven release `signingConfig` in Gradle so all future releases (`v1.1.0`+) update seamlessly without package signature conflicts.

## [v1.0.0] — 2026-12-13

### Added
- Initial **CARO TV Remote** release for `UiSTB-20F` (Amlogic `gxlx` / `p281`).
- Complete hardware IR (`0x4040` NEC @ 38 kHz), Linux scancode, and Android keycode specification (`spec/`).
- IR Blaster (`ConsumerIrManager`) + initial Wi-Fi ADB remote, Numpad & Apps tab, and searchable Hex Codes tab.
