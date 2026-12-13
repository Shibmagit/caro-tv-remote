package com.uistb.remote.ui.components

import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.uistb.remote.model.RemoteButton
import com.uistb.remote.ui.TransportMode
import com.uistb.remote.ui.theme.LocalRemoteVisualTokens
import kotlin.math.roundToInt

/**
 * Full-screen adaptive backdrop:
 * - Liquid Glass: slowly drifting ambient light orbs blurred with RenderEffect (API 31+).
 * - Nothing OS: crisp micro-dot matrix grid.
 * - Classic/Compact: solid theme surface.
 */
@Composable
fun AmbientBackdrop(modifier: Modifier = Modifier) {
    val tokens = LocalRemoteVisualTokens.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.backgroundBase)
    ) {
        if (tokens.isGlass) {
            val transition = rememberInfiniteTransition(label = "liquid_orbs")
            val phase by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 14000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "orb_phase"
            )
            val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.blur(54.dp)
            } else {
                Modifier
            }
            Canvas(modifier = Modifier.fillMaxSize().then(blurModifier)) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.ambientBlob1, Color.Transparent),
                        center = Offset(w * (0.20f + 0.14f * phase), h * (0.18f + 0.06f * phase)),
                        radius = w * 0.65f
                    ),
                    radius = w * 0.65f,
                    center = Offset(w * (0.20f + 0.14f * phase), h * (0.18f + 0.06f * phase))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.ambientBlob2, Color.Transparent),
                        center = Offset(w * (0.85f - 0.18f * phase), h * (0.48f - 0.08f * phase)),
                        radius = w * 0.72f
                    ),
                    radius = w * 0.72f,
                    center = Offset(w * (0.85f - 0.18f * phase), h * (0.48f - 0.08f * phase))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.ambientBlob3, Color.Transparent),
                        center = Offset(w * (0.35f + 0.25f * phase), h * 0.85f),
                        radius = w * 0.60f
                    ),
                    radius = w * 0.60f,
                    center = Offset(w * (0.35f + 0.25f * phase), h * 0.85f)
                )
            }
        } else if (tokens.isNothing) {
            val dotColor = if (tokens.isDark) Color(0x18FFFFFF) else Color(0x16000000)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 22.dp.toPx()
                var x = step * 0.5f
                while (x < size.width) {
                    var y = step * 0.5f
                    while (y < size.height) {
                        drawCircle(color = dotColor, radius = 1.1.dp.toPx(), center = Offset(x, y))
                        y += step
                    }
                    x += step
                }
            }
        }
    }
}

/**
 * Apple-style Liquid Glass / Nothing / Classic adaptive card container.
 */
@Composable
fun ThemedPanel(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    elevated: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalRemoteVisualTokens.current
    val resolvedShape = shape ?: RoundedCornerShape(tokens.cardCornerRadius)
    val fill = if (elevated) tokens.glassElevatedFill else tokens.glassFill

    val borderBrush = if (tokens.isGlass) {
        Brush.linearGradient(
            colors = listOf(tokens.rimLight, tokens.rimDark, tokens.rimLight.copy(alpha = 0.28f))
        )
    } else {
        Brush.linearGradient(colors = listOf(tokens.rimLight, tokens.rimDark))
    }

    Box(
        modifier = modifier
            .clip(resolvedShape)
            .background(
                if (tokens.isGlass) {
                    Brush.verticalGradient(
                        colors = listOf(fill.copy(alpha = (fill.alpha + 0.08f).coerceAtMost(0.95f)), fill)
                    )
                } else {
                    Brush.verticalGradient(colors = listOf(fill, fill))
                }
            )
            .border(BorderStroke(tokens.borderWidth, borderBrush), resolvedShape),
        content = content
    )
}

/**
 * High-frame-rate (120 FPS-ready) GPU-scaled pressable button with optional hold-to-repeat.
 */
@Composable
fun SpringHoldButton(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    containerColor: Color? = null,
    hapticsEnabled: Boolean = true,
    onPressStart: () -> Unit,
    onPressEnd: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalRemoteVisualTokens.current
    val resolvedShape = shape ?: RoundedCornerShape(tokens.buttonCornerRadius)
    var pressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "btn_scale"
    )
    val fill = containerColor ?: tokens.glassElevatedFill
    val borderColor = if (pressed && tokens.isGlass) tokens.accent.copy(alpha = 0.75f) else tokens.rimLight

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(resolvedShape)
            .background(
                if (tokens.isGlass) {
                    Brush.verticalGradient(
                        colors = listOf(
                            fill.copy(alpha = (fill.alpha + if (pressed) 0.16f else 0.07f).coerceAtMost(0.98f)),
                            fill
                        )
                    )
                } else {
                    Brush.verticalGradient(colors = listOf(fill, fill))
                }
            )
            .border(
                width = tokens.borderWidth,
                brush = Brush.linearGradient(listOf(borderColor, tokens.rimDark)),
                shape = resolvedShape
            )
            .pointerInput(hapticsEnabled) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onPressStart()
                        tryAwaitRelease()
                        pressed = false
                        onPressEnd()
                    }
                )
            },
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
fun TouchpadCard(
    mode: TransportMode,
    size: Dp,
    sensitivity: Float,
    scrollSpeed: Float,
    hapticsEnabled: Boolean,
    onMove: (Int, Int) -> Unit,
    onDragEnd: () -> Unit,
    onClick: () -> Unit,
    onRightClick: () -> Unit,
    onScroll: (Int) -> Unit,
    onScrollHoldStart: (Int) -> Unit,
    onScrollHoldEnd: () -> Unit,
    onIrMouseToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalRemoteVisualTokens.current
    val touchSlop = LocalViewConfiguration.current.touchSlop

    ThemedPanel(
        modifier = modifier.fillMaxWidth().height(size),
        elevated = true
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Main trackpad surface (1-finger move/tap, 2-finger vertical scroll)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (tokens.isDark) Color(0x22000000) else Color(0x14000000)
                        )
                        .border(
                            width = 0.75.dp,
                            color = tokens.rimLight.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .pointerInput(mode, sensitivity, scrollSpeed) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                down.consume()
                                var totalTravel = 0f
                                var carryX = 0f
                                var carryY = 0f
                                var scrollCarry = 0f
                                var dragged = false
                                var usedMultiTouch = false
                                val downTime = down.uptimeMillis

                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    val pressed = event.changes.filter { it.pressed }
                                    if (pressed.isEmpty()) {
                                        event.changes.forEach { it.consume() }
                                        carryX = 0f
                                        carryY = 0f
                                        scrollCarry = 0f
                                        onDragEnd()
                                        if (!dragged && !usedMultiTouch && (event.changes.firstOrNull()?.uptimeMillis?.minus(downTime) ?: 999L) < 320L) {
                                            onClick()
                                        }
                                        break
                                    }

                                    if (pressed.size >= 2) {
                                        usedMultiTouch = true
                                        dragged = true
                                        val avgDy = pressed.map { it.positionChange().y }.average().toFloat()
                                        pressed.forEach { it.consume() }
                                        scrollCarry += (avgDy * scrollSpeed) / 26f
                                        val ticks = scrollCarry.toInt()
                                        if (ticks != 0) {
                                            scrollCarry -= ticks
                                            onScroll(ticks)
                                        }
                                    } else {
                                        val change = pressed.first()
                                        val delta = change.positionChange()
                                        change.consume()
                                        val dist = delta.getDistance()
                                        totalTravel += dist
                                        if (totalTravel >= touchSlop * 0.45f) {
                                            dragged = true
                                        }
                                        if (!usedMultiTouch) {
                                            val gain = sensitivity * (1.0f + (dist / 10f).coerceAtMost(2.2f))
                                            carryX += delta.x * gain
                                            carryY += delta.y * gain
                                            val dx = carryX.roundToInt()
                                            val dy = carryY.roundToInt()
                                            if (dx != 0 || dy != 0) {
                                                carryX -= dx
                                                carryY -= dy
                                                onMove(dx, dy)
                                            }
                                        }
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.TouchApp,
                            contentDescription = null,
                            tint = tokens.accent,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            when (mode) {
                                TransportMode.IR_BLASTER -> "IR mode: Tap IR Mouse (0x47) below & use D-Pad"
                                TransportMode.BLUETOOTH_HID -> "1 finger move/tap • 2 fingers or right bar to scroll\n(If Android 7 box ignores BT mouse, use Wi-Fi ADB)"
                                TransportMode.WIFI_ADB -> "1 finger move/tap • 2 fingers or right bar to scroll"
                            },
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontFamily = tokens.fontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                    }
                }

                // Dedicated one-thumb vertical scroll strip along the right edge
                if (mode != TransportMode.IR_BLASTER) {
                    Column(
                        modifier = Modifier
                            .width(42.dp)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(tokens.accent.copy(alpha = 0.14f))
                            .border(
                                width = 0.75.dp,
                                color = tokens.accent.copy(alpha = 0.50f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .pointerInput(mode, scrollSpeed) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                    down.consume()
                                    var scrollCarry = 0f
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed) {
                                            change.consume()
                                            scrollCarry = 0f
                                            onDragEnd()
                                            break
                                        }
                                        val dy = change.positionChange().y
                                        change.consume()
                                        scrollCarry += (dy * scrollSpeed) / 18f
                                        val ticks = scrollCarry.toInt()
                                        if (ticks != 0) {
                                            scrollCarry -= ticks
                                            onScroll(ticks)
                                        }
                                    }
                                }
                            }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            Icons.Default.KeyboardArrowUp,
                            contentDescription = "Scroll Up",
                            tint = tokens.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            "S\nC\nR\nL",
                            fontSize = 8.sp,
                            lineHeight = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            color = tokens.accent
                        )
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = "Scroll Down",
                            tint = tokens.accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onClick,
                    modifier = Modifier.weight(1.1f).height(42.dp),
                    shape = tokens.buttonShape
                ) {
                    Text("Click", fontSize = 12.sp, fontFamily = tokens.fontFamily)
                }
                if (mode == TransportMode.IR_BLASTER) {
                    OutlinedButton(
                        onClick = onIrMouseToggle,
                        modifier = Modifier.weight(1.7f).height(42.dp),
                        shape = tokens.buttonShape
                    ) {
                        Icon(Icons.Default.Mouse, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("IR Mouse (0x47)", fontSize = 11.sp, fontFamily = tokens.fontFamily)
                    }
                } else {
                    OutlinedButton(
                        onClick = onRightClick,
                        modifier = Modifier.weight(1.1f).height(42.dp),
                        shape = tokens.buttonShape
                    ) {
                        Text("Back", fontSize = 12.sp, fontFamily = tokens.fontFamily)
                    }
                    SpringHoldButton(
                        shape = tokens.buttonShape,
                        hapticsEnabled = hapticsEnabled,
                        onPressStart = { onScrollHoldStart(1) },
                        onPressEnd = onScrollHoldEnd,
                        modifier = Modifier.weight(0.75f).height(42.dp)
                    ) {
                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Scroll Up")
                    }
                    SpringHoldButton(
                        shape = tokens.buttonShape,
                        hapticsEnabled = hapticsEnabled,
                        onPressStart = { onScrollHoldStart(-1) },
                        onPressEnd = onScrollHoldEnd,
                        modifier = Modifier.weight(0.75f).height(42.dp)
                    ) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Scroll Down")
                    }
                }
            }
        }
    }
}

/**
 * Centered/top-floating keyboard modal with imePadding so the text box is ALWAYS visible
 * above the Android soft keyboard (fixes the v1.0.0 bottom-hidden input issue).
 */
@Composable
fun KeyboardInputDialog(
    mode: TransportMode,
    onDismiss: () -> Unit,
    onSendText: (String, Boolean) -> Unit,
    onBackspace: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val tokens = LocalRemoteVisualTokens.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                tonalElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, tokens.rimLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Type to CARO TV (${mode.label})",
                                fontWeight = FontWeight.Bold,
                                fontFamily = tokens.fontFamily,
                                fontSize = 16.sp
                            )
                            Text(
                                when (mode) {
                                    TransportMode.WIFI_ADB -> "Sends full text directly over Wi-Fi ADB"
                                    TransportMode.BLUETOOTH_HID -> "Types as Bluetooth HID keyboard"
                                    TransportMode.IR_BLASTER -> "IR supports 0-9, ., @, Tab & Enter (use BT/Wi-Fi for A-Z)"
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text("Enter text, URL, or digits") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBackspace,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Del")
                        }
                        OutlinedButton(
                            onClick = {
                                onSendText(text, false)
                                text = ""
                            },
                            enabled = text.isNotEmpty(),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Send")
                        }
                        Button(
                            onClick = {
                                onSendText(text, true)
                                text = ""
                            },
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardReturn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (text.isEmpty()) "Enter" else "Send + Go")
                        }
                    }
                }
            }
        }
    }
}
