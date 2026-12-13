# UiSTB-20F Remote Control Specification

Captured directly from the target Android TV box (`192.168.254.10:5555`) via ADB.

## 1. Target Device Profile

| Property | Value |
| :--- | :--- |
| **Model** (`ro.product.model`) | `UiSTB-20F` |
| **Manufacturer / Brand** | `Amlogic` |
| **Platform / Device / Hardware** | `gxlx` / `p281` / `amlogic` |
| **Android Version** | `7.1.2` (SDK `25`, build `NHG47L 20240730`) |
| **Display Size** | `1280x720` |
| **ADB TCP/IP** | `192.168.254.10:5555` (`ro.adb.secure=0`) |
| **IR Kernel Driver** | `meson-remote` (`amlogic, aml_remote`) |
| **Input Device** | `aml_keypad` (`/dev/input/event0`, Vendor `0001`, Product `0001`) |
| **Active IR Config** | `/system/etc/remote.conf` (symlinked at `/etc/remote.conf`) |
| **Keylayout File** | `/system/usr/keylayout/Vendor_0001_Product_0001.kl` |

Raw files pulled from the box are stored in `spec/raw/`.

---

## 2. Building an IR Blaster Remote (`ConsumerIrManager`)

### Protocol Parameters
- **Protocol:** NEC (Extended / 16-bit custom code)
- **Carrier frequency:** `38000` Hz
- **Factory code (`remote.conf`):** `0x40400001` → **Custom code = `0x4040`**
- **Repeat settings (`remote.conf`):** `repeat_enable = 1`, `repeat_delay = 130 ms`, `repeat_peroid = 120 ms`, `release_delay = 20 ms`

### Frame Layout (Verified in `dmesg`)
Each NEC frame transmits **4 bytes, LSB-first per byte**:
1. **Byte 0 (Custom Low):** `0x40`
2. **Byte 1 (Custom High):** `0x40`
3. **Byte 2 (Command / IR Hex):** `ircode` (e.g., `0x0b` for `DPAD_UP`)
4. **Byte 3 (Inverted Command):** `0xFF ^ ircode` (e.g., `0xf4` for `DPAD_UP`)

In Amlogic's `dmesg` log, this appears as `code:0x<~cmd><cmd>4040`:
- `DPAD_UP` (`0x0b`) → `code:0xf40b4040`
- `DPAD_RIGHT` (`0x11`) → `code:0xee114040`
- `EXPLORER` (`0x57`) → `code:0xa8574040`
- `SETTINGS` (`0x54`) → `code:0xab544040`
- `MEDIA_PLAY_PAUSE` (`0x53`) → `code:0xac534040`

### Microsecond Pulse/Space Timings for `ConsumerIrManager.transmit(38000, pattern)`
`ConsumerIrManager.transmit` expects alternating `[ON, OFF, ON, OFF, ...]` durations in microseconds:

- **Leader:** `9000, 4500`
- **32 data bits (bytes `[0x40, 0x40, ircode, ~ircode]`, bit 0 → bit 7 of each byte):**
  - Bit `0`: `560, 560`
  - Bit `1`: `560, 1690`
- **Trailing stop pulse:** `560`
- **NEC Repeat frame (optional when holding a button, sent every ~110–120 ms):** `9000, 2250, 560`

---

## 3. Building a Wi-Fi / ADB Remote (No IR Blaster Needed)

The box exposes ADB over TCP on port `5555` with `ro.adb.secure=0` (no RSA authorization prompt needed).

### Wire Protocol
1. Connect TCP socket to `<box_ip>:5555`.
2. Send `CNXN` packet:
   - Command: `0x4e584e43` (`"CNXN"`), `arg0 = 0x01000000`, `arg1 = 4096`, payload `"host::uistb-remote\0"`.
3. Read `CNXN` response (`device::ro.product.name=p281;ro.product.model=UiSTB-20F;...`).
4. For each button press, send `OPEN` with payload:
   - Standard keys: `shell:input keyevent <KEYCODE_NAME>\0` (e.g. `shell:input keyevent KEYCODE_DPAD_UP\0`)
   - Custom Linux scancodes not exposed as standard `KEYCODE_*` (like `153` `ALLAPP`, `154` `VIDEO_PLAY`, `159` `KODI`):
     `shell:sendevent /dev/input/event0 1 <scancode> 1; sendevent /dev/input/event0 0 0 0; sendevent /dev/input/event0 1 <scancode> 0; sendevent /dev/input/event0 0 0 0\0`
   - Mouse mode (`DPAD` pointer or touch emulation): `shell:input swipe ...` or `input tap ...`.
5. Wait for `CLSE` / `WRTE` (sending `OKAY` on `WRTE`) and close the stream.

> **Important:** Android's `adbd` only allows **one active TCP ADB connection at a time**. If another device (such as a PC or Tessera terminal) currently holds `adb connect 192.168.254.10:5555`, run `adb disconnect 192.168.254.10:5555` before using the phone app's Wi-Fi/ADB mode.

---

## 4. Mouse Mode & Special Keys

- `0x47` (`fn_key_scancode`): Kernel-handled mouse-mode toggle. When enabled, `0x10` (Left), `0x11` (Right), `0x0b` (Up), `0x0e` (Down), `0x0d` (OK) act as an on-screen mouse cursor.
- `/system/etc/remote.tab` exists on the filesystem (`custom_code = 0xfb04`), but is **not** loaded by `init.amlogic.rc`.
- See `spec/remote-spec.json` for the full structured button table (all 54 entries).
