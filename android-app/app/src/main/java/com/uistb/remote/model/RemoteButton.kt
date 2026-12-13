package com.uistb.remote.model

enum class ButtonCategory {
    POWER,
    DPAD,
    NAVIGATION,
    VOLUME,
    CHANNEL,
    MEDIA,
    NUMPAD,
    COLOR,
    APPS,
    EXTRA
}

/**
 * Represents a single remote control button for the UiSTB-20F (Amlogic gxlx/p281) box.
 *
 * @property id Stable identifier.
 * @property label Human-readable label for UI.
 * @property category Functional group.
 * @property irHex NEC command byte (0x00..0xFF) under custom code 0x4040.
 * @property linuxScancode Kernel input scancode from /system/etc/remote.conf (null if driver-internal).
 * @property androidKeyEvent Standard Android KeyEvent constant name for `input keyevent` over ADB.
 * @property repeatable Whether holding the button should send NEC repeat frames.
 */
data class RemoteButton(
    val id: String,
    val label: String,
    val category: ButtonCategory,
    val irHex: Int,
    val linuxScancode: Int? = null,
    val androidKeyEvent: String? = null,
    val repeatable: Boolean = true
)

object UiStbButtons {
    val POWER = RemoteButton("power", "Power", ButtonCategory.POWER, 0x4d, 116, "KEYCODE_POWER")
    val TV_POWER = RemoteButton("tv_power", "TV Power", ButtonCategory.POWER, 0x51, 168, null)
    val TV_INPUT = RemoteButton("tv_input", "TV Input", ButtonCategory.POWER, 0x50, 167, "KEYCODE_TV_INPUT")

    val MUTE = RemoteButton("mute", "Mute", ButtonCategory.VOLUME, 0x43, 113, "KEYCODE_VOLUME_MUTE")
    val VOL_UP = RemoteButton("vol_up", "Vol +", ButtonCategory.VOLUME, 0x18, 115, "KEYCODE_VOLUME_UP")
    val VOL_DOWN = RemoteButton("vol_down", "Vol -", ButtonCategory.VOLUME, 0x17, 114, "KEYCODE_VOLUME_DOWN")

    val UP = RemoteButton("up", "Up", ButtonCategory.DPAD, 0x0b, 103, "KEYCODE_DPAD_UP")
    val DOWN = RemoteButton("down", "Down", ButtonCategory.DPAD, 0x0e, 108, "KEYCODE_DPAD_DOWN")
    val LEFT = RemoteButton("left", "Left", ButtonCategory.DPAD, 0x10, 105, "KEYCODE_DPAD_LEFT")
    val RIGHT = RemoteButton("right", "Right", ButtonCategory.DPAD, 0x11, 106, "KEYCODE_DPAD_RIGHT")
    val OK = RemoteButton("ok", "OK", ButtonCategory.DPAD, 0x0d, 97, "KEYCODE_DPAD_CENTER")

    val HOME = RemoteButton("home", "Home", ButtonCategory.NAVIGATION, 0x1a, 102, "KEYCODE_HOME")
    val BACK = RemoteButton("back", "Back", ButtonCategory.NAVIGATION, 0x42, 1, "KEYCODE_BACK")
    val MENU = RemoteButton("menu", "Menu", ButtonCategory.NAVIGATION, 0x45, 125, "KEYCODE_MENU")
    val MOUSE_TOGGLE = RemoteButton("mouse_toggle", "Mouse", ButtonCategory.NAVIGATION, 0x47, null, null, repeatable = false)

    val SETTINGS = RemoteButton("settings", "Settings", ButtonCategory.EXTRA, 0x54, 150, "KEYCODE_SETTINGS")
    val ALL_APPS = RemoteButton("all_apps", "Apps", ButtonCategory.APPS, 0x5c, 153, null)
    val INFO = RemoteButton("info", "Info", ButtonCategory.EXTRA, 0x4b, 162, "KEYCODE_INFO")
    val SEARCH = RemoteButton("search", "Search", ButtonCategory.EXTRA, 0x66, 217, "KEYCODE_SEARCH")

    val CH_UP = RemoteButton("ch_up", "CH +", ButtonCategory.CHANNEL, 0x4c, 163, "KEYCODE_CHANNEL_UP")
    val CH_DOWN = RemoteButton("ch_down", "CH -", ButtonCategory.CHANNEL, 0x65, 164, "KEYCODE_CHANNEL_DOWN")

    val PLAY_PAUSE = RemoteButton("media_play_pause", "Play/Pause", ButtonCategory.MEDIA, 0x53, 119, "KEYCODE_MEDIA_PLAY_PAUSE", repeatable = false)
    val PLAY = RemoteButton("media_play", "Play", ButtonCategory.MEDIA, 0x49, 160, "KEYCODE_MEDIA_PLAY")
    val PAUSE = RemoteButton("media_pause", "Pause", ButtonCategory.MEDIA, 0x4a, 161, "KEYCODE_MEDIA_PAUSE")
    val STOP = RemoteButton("media_stop", "Stop", ButtonCategory.MEDIA, 0x64, 128, "KEYCODE_MEDIA_STOP")
    val REWIND = RemoteButton("media_rw", "Rewind", ButtonCategory.MEDIA, 0x1d, 121, "KEYCODE_MEDIA_REWIND")
    val FAST_FORWARD = RemoteButton("media_ff", "FF", ButtonCategory.MEDIA, 0x1c, 120, "KEYCODE_MEDIA_FAST_FORWARD")
    val PREVIOUS = RemoteButton("media_prev", "Prev", ButtonCategory.MEDIA, 0x1f, 122, "KEYCODE_MEDIA_PREVIOUS")
    val NEXT = RemoteButton("media_next", "Next", ButtonCategory.MEDIA, 0x1e, 123, "KEYCODE_MEDIA_NEXT")
    val RECORD = RemoteButton("media_record", "Rec", ButtonCategory.MEDIA, 0x63, 173, "KEYCODE_MEDIA_RECORD")

    val NUM_0 = RemoteButton("num_0", "0", ButtonCategory.NUMPAD, 0x00, 11, "KEYCODE_0")
    val NUM_1 = RemoteButton("num_1", "1", ButtonCategory.NUMPAD, 0x01, 2, "KEYCODE_1")
    val NUM_2 = RemoteButton("num_2", "2", ButtonCategory.NUMPAD, 0x02, 3, "KEYCODE_2")
    val NUM_3 = RemoteButton("num_3", "3", ButtonCategory.NUMPAD, 0x03, 4, "KEYCODE_3")
    val NUM_4 = RemoteButton("num_4", "4", ButtonCategory.NUMPAD, 0x04, 5, "KEYCODE_4")
    val NUM_5 = RemoteButton("num_5", "5", ButtonCategory.NUMPAD, 0x05, 6, "KEYCODE_5")
    val NUM_6 = RemoteButton("num_6", "6", ButtonCategory.NUMPAD, 0x06, 7, "KEYCODE_6")
    val NUM_7 = RemoteButton("num_7", "7", ButtonCategory.NUMPAD, 0x07, 8, "KEYCODE_7")
    val NUM_8 = RemoteButton("num_8", "8", ButtonCategory.NUMPAD, 0x08, 9, "KEYCODE_8")
    val NUM_9 = RemoteButton("num_9", "9", ButtonCategory.NUMPAD, 0x09, 10, "KEYCODE_9")
    val DEL = RemoteButton("del", "Del", ButtonCategory.NUMPAD, 0x0c, 14, "KEYCODE_DEL")
    val PERIOD = RemoteButton("period", ".", ButtonCategory.NUMPAD, 0x44, 52, "KEYCODE_PERIOD")
    val NUMPAD_DOT = RemoteButton("numpad_dot", "Num .", ButtonCategory.NUMPAD, 0x4f, 166, "KEYCODE_NUMPAD_DOT")

    val TAB = RemoteButton("tab", "Tab", ButtonCategory.EXTRA, 0x4e, 165, "KEYCODE_TAB")
    val AT = RemoteButton("at", "@", ButtonCategory.EXTRA, 0x48, 229, "KEYCODE_AT")

    val EXPLORER = RemoteButton("explorer", "Explorer", ButtonCategory.APPS, 0x57, 151, "KEYCODE_EXPLORER")
    val MUSIC = RemoteButton("music", "Music", ButtonCategory.APPS, 0x5b, 152, "KEYCODE_MUSIC")
    val VIDEO_PLAY = RemoteButton("video_play", "Video", ButtonCategory.APPS, 0x5d, 154, null)
    val KODI = RemoteButton("kodi", "Kodi", ButtonCategory.APPS, 0x5e, 159, null)

    val PROG_RED = RemoteButton("prog_red", "Red", ButtonCategory.COLOR, 0x52, 169, "KEYCODE_PROG_RED")
    val PROG_GREEN = RemoteButton("prog_green", "Green", ButtonCategory.COLOR, 0x60, 170, "KEYCODE_PROG_GREEN")
    val PROG_YELLOW = RemoteButton("prog_yellow", "Yellow", ButtonCategory.COLOR, 0x61, 171, "KEYCODE_PROG_YELLOW")
    val PROG_BLUE = RemoteButton("prog_blue", "Blue", ButtonCategory.COLOR, 0x62, 172, "KEYCODE_PROG_BLUE")

    val ALL: List<RemoteButton> = listOf(
        POWER, TV_POWER, TV_INPUT,
        MUTE, VOL_UP, VOL_DOWN,
        UP, DOWN, LEFT, RIGHT, OK,
        HOME, BACK, MENU, MOUSE_TOGGLE,
        SETTINGS, ALL_APPS, INFO, SEARCH,
        CH_UP, CH_DOWN,
        PLAY_PAUSE, PLAY, PAUSE, STOP, REWIND, FAST_FORWARD, PREVIOUS, NEXT, RECORD,
        NUM_1, NUM_2, NUM_3, NUM_4, NUM_5, NUM_6, NUM_7, NUM_8, NUM_9, DEL, NUM_0, PERIOD, NUMPAD_DOT,
        PROG_RED, PROG_GREEN, PROG_YELLOW, PROG_BLUE,
        EXPLORER, MUSIC, VIDEO_PLAY, KODI, TAB, AT
    )
}
