package com.uistb.remote.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uistb.remote.BuildConfig
import com.uistb.remote.R
import com.uistb.remote.model.AccentPresets
import com.uistb.remote.model.AppearanceMode
import com.uistb.remote.model.ButtonShapeStyle
import com.uistb.remote.model.HapticStrength
import com.uistb.remote.model.ScrollMode
import com.uistb.remote.model.ThemeStyle
import com.uistb.remote.ui.components.ThemedPanel
import com.uistb.remote.ui.theme.LocalRemoteVisualTokens
import kotlin.math.roundToInt

enum class SettingsSection(val title: String) {
    APPEARANCE("Appearance & Glass"),
    HAPTICS("Haptics & Button Feel"),
    POINTER("Touchpad, Air Mouse & Voice"),
    DISPLAY("Display & Navigation Bar"),
    ABOUT("Connection, Updates & About")
}

@Composable
fun SettingsHomeTab(
    state: RemoteUiState,
    contentPadding: PaddingValues,
    onOpenSection: (SettingsSection) -> Unit,
    onOpenConnectionSheet: () -> Unit
) {
    val tokens = LocalRemoteVisualTokens.current
    val settings = state.settings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Settings",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = tokens.fontFamily,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )

        SettingsMenuCard(
            icon = Icons.Default.Palette,
            title = "Appearance & Liquid Glass",
            subtitle = "${settings.themeStyle.displayName} • ${settings.appearanceMode.displayName} • ${settings.buttonShapeStyle.displayName}",
            accent = tokens.accent,
            onClick = { onOpenSection(SettingsSection.APPEARANCE) }
        )

        SettingsMenuCard(
            icon = Icons.Default.Vibration,
            title = "Haptics & Button Feel",
            subtitle = "${if (settings.hapticsEnabled) settings.hapticStrength.displayName else "Off"} • Repeat ${settings.repeatDelayMs} ms",
            accent = tokens.accent,
            onClick = { onOpenSection(SettingsSection.HAPTICS) }
        )

        SettingsMenuCard(
            icon = Icons.Default.TouchApp,
            title = "Touchpad, Air Mouse & Voice",
            subtitle = "Pad ${"%.1f".format(settings.touchpadSensitivity)}x • ${settings.scrollMode.displayName} • ${if (settings.shibmaBridgeEnabled) "UDP Bridge On" else "ADB/BT"}",
            accent = tokens.accent,
            onClick = { onOpenSection(SettingsSection.POINTER) }
        )

        SettingsMenuCard(
            icon = Icons.Default.Smartphone,
            title = "Display & Navigation Bar",
            subtitle = "Nav bar: ${if (settings.hideSystemNavBar) "Hidden (Immersive)" else "Visible"} • ${if (settings.highRefreshRate120Fps) "Max Hz" else "Auto Hz"}",
            accent = tokens.accent,
            onClick = { onOpenSection(SettingsSection.DISPLAY) }
        )

        SettingsMenuCard(
            icon = Icons.Default.Wifi,
            title = "Switch Connection Mode",
            subtitle = "Active: ${state.mode.label} • Tap to change Wi-Fi ADB / BT / IR",
            accent = tokens.accent,
            onClick = onOpenConnectionSheet
        )

        SettingsMenuCard(
            icon = Icons.Default.Info,
            title = "Updates, Feedback & About",
            subtitle = "v${BuildConfig.VERSION_NAME} • Initiated by Shivam",
            accent = tokens.accent,
            onClick = { onOpenSection(SettingsSection.ABOUT) }
        )
    }
}

@Composable
private fun SettingsMenuCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit
) {
    val tokens = LocalRemoteVisualTokens.current
    ThemedPanel(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = tokens.fontFamily,
                    fontSize = 14.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitle,
                    fontSize = 11.5.sp,
                    fontFamily = tokens.fontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SettingsDetailPage(
    section: SettingsSection,
    state: RemoteUiState,
    viewModel: RemoteViewModel,
    contentPadding: PaddingValues,
    onOpenConnectionSheet: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (section) {
            SettingsSection.APPEARANCE -> AppearanceSettingsContent(state, viewModel)
            SettingsSection.HAPTICS -> HapticsSettingsContent(state, viewModel)
            SettingsSection.POINTER -> PointerSettingsContent(state, viewModel)
            SettingsSection.DISPLAY -> DisplaySettingsContent(state, viewModel)
            SettingsSection.ABOUT -> AboutSettingsContent(state, viewModel, onOpenConnectionSheet)
        }
    }
}

@Composable
private fun AppearanceSettingsContent(state: RemoteUiState, viewModel: RemoteViewModel) {
    val tokens = LocalRemoteVisualTokens.current
    val settings = state.settings
    var showCustomRgb by remember { mutableStateOf(false) }

    ThemedPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "Theme Style",
                fontWeight = FontWeight.Bold,
                fontFamily = tokens.fontFamily,
                fontSize = 15.sp
            )
            ThemeStyle.entries.forEach { style ->
                val selected = settings.themeStyle == style
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (selected) tokens.accent.copy(alpha = 0.18f) else Color.Transparent
                        )
                        .border(
                            BorderStroke(
                                1.dp,
                                if (selected) tokens.accent else tokens.rimDark.copy(alpha = 0.4f)
                            ),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { viewModel.updateSettings { it.copy(themeStyle = style) } }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            style.displayName,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = if (style == ThemeStyle.NOTHING) FontFamily.Monospace else tokens.fontFamily
                        )
                        Text(
                            style.subtitle,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selected) {
                        Icon(Icons.Default.Check, contentDescription = "Selected", tint = tokens.accent)
                    }
                }
            }
        }
    }

    ThemedPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Appearance & Glass", fontWeight = FontWeight.Bold, fontFamily = tokens.fontFamily, fontSize = 15.sp)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(if (tokens.isDark) Color(0x1FFFFFFF) else Color(0x14000000))
                    .padding(4.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    AppearanceMode.entries.forEach { mode ->
                        val selected = settings.appearanceMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (selected) {
                                        if (tokens.isDark) Color(0x3DFFFFFF) else Color.White
                                    } else Color.Transparent
                                )
                                .clickable { viewModel.updateSettings { it.copy(appearanceMode = mode) } }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                mode.displayName,
                                fontSize = 12.5.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                fontFamily = tokens.fontFamily,
                                color = if (selected) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            SettingToggleRow(
                title = "AMOLED Pure Black",
                subtitle = "Deepest pure-black canvas in Dark mode",
                icon = Icons.Default.Contrast,
                checked = settings.amoledBlack,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(amoledBlack = v) } }
            )

            if (settings.themeStyle == ThemeStyle.LIQUID_GLASS) {
                SettingToggleRow(
                    title = "Reduce animation",
                    subtitle = "Freezes the ambient backdrop gradient instead of drifting",
                    icon = Icons.Default.Animation,
                    checked = settings.reduceAnimation,
                    onCheckedChange = { v -> viewModel.updateSettings { it.copy(reduceAnimation = v) } }
                )
                SettingToggleRow(
                    title = "Reduce dynamic blur",
                    subtitle = "Swaps frosted glass blur for clean solid fills across the app",
                    icon = Icons.Default.WaterDrop,
                    checked = settings.reduceDynamicBlur,
                    onCheckedChange = { v -> viewModel.updateSettings { it.copy(reduceDynamicBlur = v) } }
                )
                SettingToggleRow(
                    title = "Liquid Glass",
                    subtitle = "Real optical lens refraction & chromatic rim on dock (Android 12/13+; uses more GPU)",
                    icon = Icons.Default.AutoAwesome,
                    checked = settings.realTimeLiquidGlass,
                    onCheckedChange = { v -> viewModel.updateSettings { it.copy(realTimeLiquidGlass = v) } }
                )
                SettingToggleRow(
                    title = "Better Performance for Glass",
                    subtitle = "Lighter blur pass without multi-sample lens shader",
                    icon = Icons.Default.Speed,
                    checked = settings.glassBetterPerformance,
                    onCheckedChange = { v -> viewModel.updateSettings { it.copy(glassBetterPerformance = v) } }
                )
                SettingToggleRow(
                    title = "Progressive Blur",
                    subtitle = "Soft gradient blur fade behind the floating top bar and dock",
                    icon = Icons.Default.BlurOn,
                    checked = settings.progressiveBlur,
                    onCheckedChange = { v -> viewModel.updateSettings { it.copy(progressiveBlur = v) } }
                )

                Text(
                    "Glass Opacity: ${(settings.glassIntensity * 100).roundToInt()}%",
                    fontSize = 12.sp,
                    fontFamily = tokens.fontFamily
                )
                Slider(
                    value = settings.glassIntensity,
                    onValueChange = { v -> viewModel.updateSettings { it.copy(glassIntensity = v) } },
                    valueRange = 0.4f..1.6f
                )

                if (!settings.reduceDynamicBlur) {
                    Text(
                        "Glass Blur Strength: ${settings.glassBlurRadiusDp.roundToInt()} dp",
                        fontSize = 12.sp,
                        fontFamily = tokens.fontFamily
                    )
                    Slider(
                        value = settings.glassBlurRadiusDp,
                        onValueChange = { v -> viewModel.updateSettings { it.copy(glassBlurRadiusDp = v) } },
                        valueRange = 2f..20f
                    )
                }

                if (settings.realTimeLiquidGlass && !settings.reduceDynamicBlur && !settings.glassBetterPerformance) {
                    Text(
                        "Optical Lens Refraction: ${"%.2f".format(settings.glassRefractionStrength)}x",
                        fontSize = 12.sp,
                        fontFamily = tokens.fontFamily
                    )
                    Slider(
                        value = settings.glassRefractionStrength,
                        onValueChange = { v -> viewModel.updateSettings { it.copy(glassRefractionStrength = v) } },
                        valueRange = 0.35f..1.9f
                    )
                }
            }

            Text("Button Shape", fontWeight = FontWeight.Medium, fontFamily = tokens.fontFamily, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ButtonShapeStyle.entries.forEach { shapeStyle ->
                    FilterChip(
                        selected = settings.buttonShapeStyle == shapeStyle,
                        onClick = { viewModel.updateSettings { it.copy(buttonShapeStyle = shapeStyle) } },
                        label = { Text(shapeStyle.displayName, fontFamily = tokens.fontFamily, fontSize = 12.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    ThemedPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Accent Color",
                    fontWeight = FontWeight.Bold,
                    fontFamily = tokens.fontFamily,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "#%06X".format(settings.accentColorArgb and 0xFFFFFF),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = tokens.accent
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(AccentPresets.ALL) { preset ->
                    val selected = (settings.accentColorArgb and 0xFFFFFF) == (preset.argb and 0xFFFFFF)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(preset.argb))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else tokens.rimLight,
                                    shape = CircleShape
                                )
                                .clickable {
                                    viewModel.updateSettings { it.copy(accentColorArgb = preset.argb) }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(preset.name, fontSize = 10.sp)
                    }
                }
            }

            OutlinedButton(
                onClick = { showCustomRgb = !showCustomRgb },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (showCustomRgb) "Hide Custom RGB Sliders" else "Custom RGB Color Picker")
            }

            if (showCustomRgb) {
                val currentR = ((settings.accentColorArgb shr 16) and 0xFF).toFloat()
                val currentG = ((settings.accentColorArgb shr 8) and 0xFF).toFloat()
                val currentB = (settings.accentColorArgb and 0xFF).toFloat()
                ColorChannelSlider("Red", currentR, Color(0xFFEF4444)) { r ->
                    val next = (0xFFL shl 24) or (r.roundToInt().toLong() shl 16) or
                        (currentG.roundToInt().toLong() shl 8) or currentB.roundToInt().toLong()
                    viewModel.updateSettings { it.copy(accentColorArgb = next) }
                }
                ColorChannelSlider("Green", currentG, Color(0xFF22C55E)) { g ->
                    val next = (0xFFL shl 24) or (currentR.roundToInt().toLong() shl 16) or
                        (g.roundToInt().toLong() shl 8) or currentB.roundToInt().toLong()
                    viewModel.updateSettings { it.copy(accentColorArgb = next) }
                }
                ColorChannelSlider("Blue", currentB, Color(0xFF3B82F6)) { b ->
                    val next = (0xFFL shl 24) or (currentR.roundToInt().toLong() shl 16) or
                        (currentG.roundToInt().toLong() shl 8) or b.roundToInt().toLong()
                    viewModel.updateSettings { it.copy(accentColorArgb = next) }
                }
            }
        }
    }
}

@Composable
private fun HapticsSettingsContent(state: RemoteUiState, viewModel: RemoteViewModel) {
    val tokens = LocalRemoteVisualTokens.current
    val settings = state.settings

    ThemedPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Vibration & Tactile Clicks", fontWeight = FontWeight.Bold, fontFamily = tokens.fontFamily, fontSize = 15.sp)

            SettingToggleRow(
                title = "Button Haptics",
                subtitle = "Crisp hardware click on button taps (never while scrolling)",
                checked = settings.hapticsEnabled,
                onCheckedChange = { v ->
                    viewModel.updateSettings { it.copy(hapticsEnabled = v) }
                    if (v) viewModel.performButtonHaptic()
                }
            )
            SettingToggleRow(
                title = "Touchpad Tap Haptics",
                subtitle = "Click feedback only when tapping touchpad (never while sliding/scrolling)",
                checked = settings.touchpadHapticsEnabled,
                onCheckedChange = { v ->
                    viewModel.updateSettings { it.copy(touchpadHapticsEnabled = v) }
                    if (v) viewModel.performTouchpadTapHaptic()
                }
            )

            Text("Haptic Feel", fontWeight = FontWeight.Medium, fontFamily = tokens.fontFamily, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HapticStrength.entries.forEach { strength ->
                    FilterChip(
                        selected = settings.hapticStrength == strength,
                        onClick = {
                            viewModel.updateSettings { it.copy(hapticStrength = strength) }
                            viewModel.testHapticNow()
                        },
                        label = { Text(strength.displayName, fontFamily = tokens.fontFamily, fontSize = 12.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            SettingToggleRow(
                title = "LRA Predefined Effect Mode",
                subtitle = "Enable for Pixel/Nothing LRA motors; keep OFF for standard pulse",
                checked = settings.usePredefinedLraHaptics,
                onCheckedChange = { v ->
                    viewModel.updateSettings { it.copy(usePredefinedLraHaptics = v) }
                    viewModel.testHapticNow()
                }
            )

            OutlinedButton(
                onClick = { viewModel.testHapticNow() },
                modifier = Modifier.fillMaxWidth(),
                shape = tokens.buttonShape
            ) {
                Text(
                    if (viewModel.hasHardwareVibrator()) "Test Vibration Now" else "No Hardware Vibrator Reported",
                    fontSize = 12.sp
                )
            }
        }
    }

    ThemedPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Hold Repeat Speed", fontWeight = FontWeight.Bold, fontFamily = tokens.fontFamily, fontSize = 15.sp)
            Text(
                "Hold Repeat Delay: ${settings.repeatDelayMs} ms",
                fontSize = 12.sp,
                fontFamily = tokens.fontFamily
            )
            Slider(
                value = settings.repeatDelayMs.toFloat(),
                onValueChange = { v -> viewModel.updateSettings { it.copy(repeatDelayMs = v.roundToInt().toLong()) } },
                valueRange = 80f..400f
            )

            Text(
                "Hold Repeat Interval: ${settings.repeatPeriodMs} ms",
                fontSize = 12.sp,
                fontFamily = tokens.fontFamily
            )
            Slider(
                value = settings.repeatPeriodMs.toFloat(),
                onValueChange = { v -> viewModel.updateSettings { it.copy(repeatPeriodMs = v.roundToInt().toLong()) } },
                valueRange = 50f..300f
            )
        }
    }
}

@Composable
private fun PointerSettingsContent(state: RemoteUiState, viewModel: RemoteViewModel) {
    val tokens = LocalRemoteVisualTokens.current
    val settings = state.settings

    ThemedPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Touchpad & Scrolling", fontWeight = FontWeight.Bold, fontFamily = tokens.fontFamily, fontSize = 15.sp)
            Text(
                "Touchpad Scroll Mode",
                fontWeight = FontWeight.Medium,
                fontFamily = tokens.fontFamily,
                fontSize = 13.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ScrollMode.entries.forEach { sm ->
                    FilterChip(
                        selected = settings.scrollMode == sm,
                        onClick = { viewModel.updateSettings { it.copy(scrollMode = sm) } },
                        label = { Text(sm.displayName, fontFamily = tokens.fontFamily, fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Text(
                "Touchpad Sensitivity: %.1fx".format(settings.touchpadSensitivity),
                fontSize = 12.sp,
                fontFamily = tokens.fontFamily
            )
            Slider(
                value = settings.touchpadSensitivity,
                onValueChange = { v -> viewModel.updateSettings { it.copy(touchpadSensitivity = v) } },
                valueRange = 0.8f..4.0f
            )

            Text(
                "Touchpad Scroll Speed: %.1fx".format(settings.scrollSpeed),
                fontSize = 12.sp,
                fontFamily = tokens.fontFamily
            )
            Slider(
                value = settings.scrollSpeed,
                onValueChange = { v -> viewModel.updateSettings { it.copy(scrollSpeed = v) } },
                valueRange = 0.5f..3.0f
            )

            SettingToggleRow(
                title = "Natural Scrolling",
                subtitle = "Content follows finger direction (turn off for classic mouse wheel)",
                checked = settings.naturalScrolling,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(naturalScrolling = v) } }
            )
        }
    }

    ThemedPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Air Mouse & Bridge",
                fontWeight = FontWeight.Bold,
                fontFamily = tokens.fontFamily,
                fontSize = 15.sp
            )
            Text(
                "Air Mouse Sensitivity: %.1fx".format(settings.airMouseSensitivity),
                fontSize = 12.sp,
                fontFamily = tokens.fontFamily
            )
            Slider(
                value = settings.airMouseSensitivity,
                onValueChange = { v -> viewModel.updateSettings { it.copy(airMouseSensitivity = v) } },
                valueRange = 0.5f..4.0f
            )

            Text(
                "Air Mouse Smoothing: ${(settings.airMouseSmoothing * 100f).roundToInt()}%",
                fontSize = 12.sp,
                fontFamily = tokens.fontFamily
            )
            Slider(
                value = settings.airMouseSmoothing,
                onValueChange = { v -> viewModel.updateSettings { it.copy(airMouseSmoothing = v) } },
                valueRange = 0.0f..0.75f
            )

            SettingToggleRow(
                title = "Invert Air Mouse Vertical Axis",
                subtitle = "Reverse tilt up/down pointer direction",
                checked = settings.airMouseInvertY,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(airMouseInvertY = v) } }
            )

            SettingToggleRow(
                title = "Shibma Launcher UDP Bridge (Port ${settings.shibmaBridgePort})",
                subtitle = "Send sub-ms Air Mouse packets to Shibma Launcher on TV (turn off for system ADB cursor)",
                checked = settings.shibmaBridgeEnabled,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(shibmaBridgeEnabled = v) } }
            )
        }
    }

    ThemedPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Voice Typing", fontWeight = FontWeight.Bold, fontFamily = tokens.fontFamily, fontSize = 15.sp)
            SettingToggleRow(
                title = "Auto-Send Voice Typing",
                subtitle = "Speak and immediately type on TV (turn off to review in keyboard box)",
                checked = settings.autoSendVoiceText,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(autoSendVoiceText = v) } }
            )

            SettingToggleRow(
                title = "Submit Enter After Voice",
                subtitle = "Automatically press Enter/Search after voice typing",
                checked = settings.voiceAutoSubmitEnter,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(voiceAutoSubmitEnter = v) } }
            )
        }
    }
}

@Composable
private fun DisplaySettingsContent(state: RemoteUiState, viewModel: RemoteViewModel) {
    val tokens = LocalRemoteVisualTokens.current
    val settings = state.settings

    ThemedPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Navigation Bar & Screen", fontWeight = FontWeight.Bold, fontFamily = tokens.fontFamily, fontSize = 15.sp)

            SettingToggleRow(
                title = "Hide System Navigation Bar",
                subtitle = "Sticky immersive full-screen mode so the bottom dock sits flush at the edge (swipe up anytime to peek)",
                checked = settings.hideSystemNavBar,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(hideSystemNavBar = v) } }
            )
            SettingToggleRow(
                title = "Maximize 120 FPS Animations",
                subtitle = "Requests highest display refresh rate (90/120 Hz if supported)",
                checked = settings.highRefreshRate120Fps,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(highRefreshRate120Fps = v) } }
            )
            SettingToggleRow(
                title = "Keep Screen Awake",
                subtitle = "Prevent screen sleep while remote is open",
                checked = settings.keepScreenOn,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(keepScreenOn = v) } }
            )
        }
    }

    ThemedPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Restore Defaults", fontWeight = FontWeight.Bold, fontFamily = tokens.fontFamily, fontSize = 15.sp)
            Text(
                "Resets themes, glass sliders, touchpad tuning, and haptics while keeping your saved TV box IP.",
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = { viewModel.resetSettings() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Reset All Settings to Default", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun AboutSettingsContent(
    state: RemoteUiState,
    viewModel: RemoteViewModel,
    onOpenConnectionSheet: () -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalRemoteVisualTokens.current

    ThemedPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Connection Mode", fontWeight = FontWeight.Bold, fontFamily = tokens.fontFamily, fontSize = 15.sp)
            Text(
                "Currently using ${state.mode.label} • ${state.statusText}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = onOpenConnectionSheet,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Wifi, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Manage Wi-Fi ADB, Bluetooth & IR", fontSize = 12.sp)
            }
        }
    }

    ThemedPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "Updates & Feedback (v${BuildConfig.VERSION_NAME})",
                fontWeight = FontWeight.Bold,
                fontFamily = tokens.fontFamily,
                fontSize = 15.sp
            )
            state.updateMessage?.let { msg ->
                Text(msg, fontSize = 12.sp, color = tokens.accent)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.checkForUpdates() },
                    enabled = !state.checkingUpdate,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (state.checkingUpdate) "Checking..." else "Check Updates", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = {
                        val uri = Uri.parse("https://github.com/Shibmagit/caro-tv-remote/issues/new/choose")
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.BugReport, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Feedback", fontSize = 12.sp)
                }
            }
            state.availableRelease?.takeIf { it.isNewer }?.let { rel ->
                OutlinedButton(
                    onClick = {
                        val target = rel.apkDownloadUrl ?: rel.releaseUrl
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Download ${rel.latestTag} APK")
                }
            }
        }
    }

    ThemedPanel(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.caro_logo),
                    contentDescription = "CARO TV Remote Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "About CARO TV Remote",
                        fontWeight = FontWeight.Bold,
                        fontFamily = tokens.fontFamily,
                        fontSize = 15.sp
                    )
                    Text(
                        "Initiated by Shivam",
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = tokens.fontFamily,
                        fontSize = 13.sp,
                        color = tokens.accent
                    )
                }
            }
            Text(
                "Version ${BuildConfig.VERSION_NAME} • Open-source remote for CARO TV (UiSTB-20F) under the MIT License.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = {
                    val uri = Uri.parse("https://github.com/Shibmagit/caro-tv-remote")
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("View Project on GitHub", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null
) {
    val tokens = LocalRemoteVisualTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium, fontFamily = tokens.fontFamily, fontSize = 13.sp)
            Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ColorChannelSlider(
    label: String,
    value: Float,
    color: Color,
    onChange: (Float) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            "$label ${value.roundToInt()}",
            color = color,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.width(64.dp)
        )
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = 0f..255f,
            modifier = Modifier.weight(1f)
        )
    }
}
