package com.uistb.remote.ui.components

import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.uistb.remote.sensor.AirMouseStatus
import com.uistb.remote.ui.TransportMode
import com.uistb.remote.ui.theme.LocalRemoteVisualTokens
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Full-screen adaptive backdrop:
 * - Apple Liquid Glass: luminous multi-orb ambient refraction blurred via RenderEffect (API 31+).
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
            val phase = if (tokens.reduceAnimation) {
                0.35f
            } else {
                val transition = rememberInfiniteTransition(label = "liquid_orbs")
                val animatedPhase by transition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 16000, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "orb_phase"
                )
                animatedPhase
            }
            val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.blur(44.dp)
            } else {
                Modifier
            }
            Canvas(modifier = Modifier.fillMaxSize().then(blurModifier)) {
                val w = size.width
                val h = size.height
                val c1 = Offset(w * (0.18f + 0.16f * phase), h * (0.14f + 0.08f * phase))
                val c2 = Offset(w * (0.86f - 0.18f * phase), h * (0.46f - 0.08f * phase))
                val c3 = Offset(w * (0.28f + 0.28f * phase), h * (0.82f - 0.06f * phase))

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.ambientBlob1, Color.Transparent),
                        center = c1,
                        radius = w * 0.72f
                    ),
                    radius = w * 0.72f,
                    center = c1
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.ambientBlob2, Color.Transparent),
                        center = c2,
                        radius = w * 0.78f
                    ),
                    radius = w * 0.78f,
                    center = c2
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.ambientBlob3, Color.Transparent),
                        center = c3,
                        radius = w * 0.68f
                    ),
                    radius = w * 0.68f,
                    center = c3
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
 * Apple-style Liquid Glass / Nothing / Classic adaptive card container with
 * live backdrop blur/refraction, specular meniscus highlights, and caustic rim.
 */
@Composable
fun ThemedPanel(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    elevated: Boolean = false,
    usePageBackdrop: Boolean = false,
    cornerRadiusHint: Dp? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalRemoteVisualTokens.current
    val resolvedShape = shape ?: RoundedCornerShape(tokens.cardCornerRadius)
    val resolvedCorner = cornerRadiusHint ?: tokens.cardCornerRadius
    val fill = if (elevated) tokens.glassElevatedFill else tokens.glassFill

    val borderBrush = if (tokens.isGlass) {
        Brush.linearGradient(
            colors = listOf(
                tokens.rimLight,
                tokens.rimDark,
                tokens.rimLight.copy(alpha = 0.46f)
            )
        )
    } else {
        Brush.linearGradient(colors = listOf(tokens.rimLight, tokens.rimDark))
    }

    val useDynamicGlass = tokens.isGlass && !tokens.reduceDynamicBlur
    val useOpticalLens = useDynamicGlass && tokens.realTimeLiquidGlass && !tokens.glassBetterPerformance
    val resolvedBlur = (tokens.glassBlurRadiusDp * if (usePageBackdrop) 0.55f else 1.1f).coerceAtLeast(1f).dp
    val resolvedRefract = (15f * tokens.glassRefractionStrength * if (usePageBackdrop) 1.15f else 0.75f).dp
    val resolvedDispersion = (3.0f * tokens.glassRefractionStrength * if (usePageBackdrop) 1.2f else 0.75f).dp

    val surfaceTint = if (useDynamicGlass) {
        fill.copy(alpha = (fill.alpha * if (usePageBackdrop) 0.58f else 0.68f).coerceIn(0.05f, 0.70f))
    } else {
        fill
    }

    val elevationModifier = if (tokens.isGlass && usePageBackdrop) {
        Modifier.shadow(
            elevation = 18.dp,
            shape = resolvedShape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = 0.55f),
            spotColor = Color.Black.copy(alpha = 0.55f)
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(elevationModifier)
            .liveLiquidGlass(
                shape = resolvedShape,
                cornerRadius = resolvedCorner,
                tintColor = surfaceTint,
                usePageBackdrop = usePageBackdrop,
                blurRadius = resolvedBlur,
                refractDp = resolvedRefract,
                dispersionDp = resolvedDispersion,
                enableOpticalLens = useOpticalLens,
                enabled = useDynamicGlass
            )
            .then(
                if (!useDynamicGlass) {
                    Modifier.clip(resolvedShape).background(fill)
                } else {
                    Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(
                                tokens.glassSheenTop.copy(alpha = (tokens.glassSheenTop.alpha * 0.40f).coerceAtMost(0.36f)),
                                Color.Transparent,
                                tokens.glassSheenBottom.copy(alpha = 0.14f)
                            )
                        )
                    )
                }
            )
            .border(BorderStroke(tokens.borderWidth, borderBrush), resolvedShape),
        content = content
    )
}

/**
 * High-frame-rate (120 FPS-ready) GPU-scaled pressable button with Apple Liquid Glass
 * live backdrop refraction, specular press bloom, and spring physics.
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
    val resolvedShape = shape ?: tokens.buttonShape
    var pressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "btn_scale"
    )
    val bloomAlpha by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = tween(durationMillis = 120),
        label = "btn_bloom"
    )

    val fill = containerColor ?: tokens.glassElevatedFill
    val borderBrush = if (tokens.isGlass) {
        Brush.linearGradient(
            colors = listOf(
                if (pressed) tokens.accent.copy(alpha = 0.92f) else tokens.rimLight,
                tokens.rimDark,
                tokens.rimLight.copy(alpha = 0.44f + 0.38f * bloomAlpha)
            )
        )
    } else {
        val activeRim = if (pressed) tokens.accent else tokens.rimLight
        Brush.linearGradient(listOf(activeRim, tokens.rimDark))
    }

    val useDynamicGlass = tokens.isGlass && !tokens.reduceDynamicBlur
    val useOpticalLens = useDynamicGlass && tokens.realTimeLiquidGlass && !tokens.glassBetterPerformance

    val tint = if (useDynamicGlass) {
        fill.copy(alpha = (fill.alpha * 0.75f + 0.18f * bloomAlpha).coerceAtMost(0.92f))
    } else {
        fill
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .liveLiquidGlass(
                shape = resolvedShape,
                cornerRadius = tokens.buttonCornerRadius,
                tintColor = tint,
                usePageBackdrop = false,
                blurRadius = (tokens.glassBlurRadiusDp * 0.9f).coerceAtLeast(1f).dp,
                refractDp = (13f * tokens.glassRefractionStrength).dp,
                dispersionDp = (2.2f * tokens.glassRefractionStrength).dp,
                enableOpticalLens = useOpticalLens,
                enabled = useDynamicGlass
            )
            .then(
                if (!useDynamicGlass) {
                    Modifier.clip(resolvedShape).background(
                        if (pressed) fill.copy(alpha = (fill.alpha * 0.85f).coerceAtLeast(0.15f)) else fill
                    )
                } else {
                    Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(
                                tokens.glassSheenTop.copy(alpha = 0.22f + 0.20f * bloomAlpha),
                                Color.Transparent
                            )
                        )
                    )
                }
            )
            .border(BorderStroke(tokens.borderWidth, borderBrush), resolvedShape)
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
    onHorizontalScroll: (Int) -> Unit,
    onScrollHoldStart: (Int) -> Unit,
    onScrollHoldEnd: () -> Unit,
    onIrMouseToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalRemoteVisualTokens.current
    val touchSlop = LocalViewConfiguration.current.touchSlop

    ThemedPanel(
        modifier = modifier.fillMaxWidth().height(size + 36.dp),
        elevated = true
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Main trackpad surface: 1-finger move/tap, 2-finger vertical OR horizontal scroll
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (tokens.isDark) Color(0x22000000) else Color(0x12000000)
                        )
                        .border(
                            width = 0.85.dp,
                            color = tokens.rimLight.copy(alpha = 0.48f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .pointerInput(mode, sensitivity, scrollSpeed) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                down.consume()
                                var totalTravel = 0f
                                var carryX = 0f
                                var carryY = 0f
                                var scrollCarryV = 0f
                                var scrollCarryH = 0f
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
                                        scrollCarryV = 0f
                                        scrollCarryH = 0f
                                        onDragEnd()
                                        if (!dragged && !usedMultiTouch &&
                                            (event.changes.firstOrNull()?.uptimeMillis?.minus(downTime) ?: 999L) < 320L
                                        ) {
                                            onClick()
                                        }
                                        break
                                    }

                                    if (pressed.size >= 2) {
                                        usedMultiTouch = true
                                        dragged = true
                                        val avgDx = pressed.map { it.positionChange().x }.average().toFloat()
                                        val avgDy = pressed.map { it.positionChange().y }.average().toFloat()
                                        pressed.forEach { it.consume() }

                                        if (abs(avgDx) > abs(avgDy) * 1.15f) {
                                            scrollCarryH += (avgDx * scrollSpeed) / 28f
                                            val ticks = scrollCarryH.toInt()
                                            if (ticks != 0) {
                                                scrollCarryH -= ticks
                                                onHorizontalScroll(ticks)
                                            }
                                        } else {
                                            scrollCarryV += (avgDy * scrollSpeed) / 24f
                                            val ticks = scrollCarryV.toInt()
                                            if (ticks != 0) {
                                                scrollCarryV -= ticks
                                                onScroll(ticks)
                                            }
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
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            when (mode) {
                                TransportMode.IR_BLASTER -> "IR mode: Tap IR Mouse (0x47) below & use D-Pad"
                                TransportMode.BLUETOOTH_HID -> "1 finger move/tap • 2 fingers or edge bars scroll V/H\n(Some Android 7 boxes ignore BT mouse — use Wi-Fi ADB)"
                                TransportMode.WIFI_ADB -> "1 finger move/tap • 2 fingers or edge bars scroll V & H"
                            },
                            fontSize = 10.5.sp,
                            lineHeight = 14.sp,
                            textAlign = TextAlign.Center,
                            fontFamily = tokens.fontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                    }
                }

                // Right-edge Vertical Scroll Strip
                if (mode != TransportMode.IR_BLASTER) {
                    Column(
                        modifier = Modifier
                            .width(38.dp)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(tokens.accent.copy(alpha = 0.14f))
                            .border(
                                width = 0.75.dp,
                                color = tokens.accent.copy(alpha = 0.48f),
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
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            "V\nS\nC\nR\nL",
                            fontSize = 8.sp,
                            lineHeight = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            color = tokens.accent
                        )
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = "Scroll Down",
                            tint = tokens.accent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // Dedicated Horizontal (Sideways) Scroll Strip
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tokens.accent.copy(alpha = 0.14f))
                    .border(
                        width = 0.75.dp,
                        color = tokens.accent.copy(alpha = 0.48f),
                        shape = RoundedCornerShape(14.dp)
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
                                val dx = change.positionChange().x
                                change.consume()
                                scrollCarry += (dx * scrollSpeed) / 22f
                                val ticks = scrollCarry.toInt()
                                if (ticks != 0) {
                                    scrollCarry -= ticks
                                    onHorizontalScroll(ticks)
                                }
                            }
                        }
                    }
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Scroll Left",
                    tint = tokens.accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    "SIDEWAYS SCROLL",
                    fontSize = 9.sp,
                    letterSpacing = 1.4.sp,
                    fontFamily = FontFamily.Monospace,
                    color = tokens.accent
                )
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Scroll Right",
                    tint = tokens.accent,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onClick,
                    modifier = Modifier.weight(1.1f).height(40.dp),
                    shape = tokens.buttonShape
                ) {
                    Text("Click", fontSize = 12.sp, fontFamily = tokens.fontFamily)
                }
                if (mode == TransportMode.IR_BLASTER) {
                    OutlinedButton(
                        onClick = onIrMouseToggle,
                        modifier = Modifier.weight(1.7f).height(40.dp),
                        shape = tokens.buttonShape
                    ) {
                        Icon(Icons.Default.Mouse, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("IR Mouse (0x47)", fontSize = 11.sp, fontFamily = tokens.fontFamily)
                    }
                } else {
                    OutlinedButton(
                        onClick = onRightClick,
                        modifier = Modifier.weight(1.1f).height(40.dp),
                        shape = tokens.buttonShape
                    ) {
                        Text("Back", fontSize = 12.sp, fontFamily = tokens.fontFamily)
                    }
                    SpringHoldButton(
                        shape = tokens.buttonShape,
                        hapticsEnabled = hapticsEnabled,
                        onPressStart = { onScrollHoldStart(1) },
                        onPressEnd = onScrollHoldEnd,
                        modifier = Modifier.weight(0.7f).height(40.dp)
                    ) {
                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Scroll Up")
                    }
                    SpringHoldButton(
                        shape = tokens.buttonShape,
                        hapticsEnabled = hapticsEnabled,
                        onPressStart = { onScrollHoldStart(-1) },
                        onPressEnd = onScrollHoldEnd,
                        modifier = Modifier.weight(0.7f).height(40.dp)
                    ) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Scroll Down")
                    }
                }
            }
        }
    }
}

/**
 * Interactive Liquid Glass Air Mouse HUD:
 * streams tilt-invariant gyroscope aiming + supports fine touch drag, clutch pause, re-center,
 * stabilized Click, Back/Right-Click, and vertical/horizontal scrolling.
 */
@Composable
fun AirMouseCard(
    mode: TransportMode,
    bridgeEnabled: Boolean,
    bridgePort: Int,
    airStatus: AirMouseStatus,
    size: Dp,
    sensitivity: Float,
    scrollSpeed: Float,
    hapticsEnabled: Boolean,
    onTogglePause: () -> Unit,
    onRecenter: () -> Unit,
    onFineMove: (Int, Int) -> Unit,
    onDragEnd: () -> Unit,
    onClick: () -> Unit,
    onRightClick: () -> Unit,
    onScroll: (Int) -> Unit,
    onHorizontalScroll: (Int) -> Unit,
    onScrollHoldStart: (Int) -> Unit,
    onScrollHoldEnd: () -> Unit,
    onIrMouseToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalRemoteVisualTokens.current
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val rx by animateFloatAsState(
        targetValue = airStatus.reticleX,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "air_reticle_x"
    )
    val ry by animateFloatAsState(
        targetValue = airStatus.reticleY,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "air_reticle_y"
    )

    val transportLabel = when {
        mode == TransportMode.WIFI_ADB && bridgeEnabled -> "Shibma UDP :$bridgePort"
        mode == TransportMode.WIFI_ADB -> "Wi-Fi ADB"
        mode == TransportMode.BLUETOOTH_HID -> "Bluetooth HID"
        else -> "IR Mode"
    }

    ThemedPanel(
        modifier = modifier.fillMaxWidth().height(size + 36.dp),
        elevated = true
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            // Top Air Mouse status & clutch/re-center pill row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(if (tokens.isDark) Color(0x28000000) else Color(0x14000000))
                        .border(0.7.dp, tokens.rimLight.copy(alpha = 0.4f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val dotColor = when {
                        !airStatus.supported -> Color(0xFFEF4444)
                        airStatus.paused -> Color(0xFFF59E0B)
                        airStatus.active -> Color(0xFF4ADE80)
                        else -> tokens.accent
                    }
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Text(
                        text = when {
                            !airStatus.supported -> "No Gyro • Touch Trim"
                            airStatus.paused -> "PAUSED • $transportLabel"
                            else -> "AIR AIM • $transportLabel"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = tokens.fontFamily,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                OutlinedButton(
                    onClick = onTogglePause,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.height(28.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                ) {
                    Icon(
                        if (airStatus.paused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        if (airStatus.paused) "Aim" else "Hold",
                        fontSize = 10.sp,
                        fontFamily = tokens.fontFamily
                    )
                }

                OutlinedButton(
                    onClick = onRecenter,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.height(28.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Center", modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Center", fontSize = 10.sp, fontFamily = tokens.fontFamily)
                }
            }

            Spacer(Modifier.height(6.dp))

            // Interactive Gyroscope Reticle + Fine Touch Surface
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (tokens.isDark) Color(0x22000000) else Color(0x12000000))
                    .border(
                        width = 0.85.dp,
                        color = if (airStatus.active && !airStatus.paused) tokens.accent.copy(alpha = 0.58f)
                        else tokens.rimLight.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .pointerInput(mode, bridgeEnabled, sensitivity) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            down.consume()
                            var totalTravel = 0f
                            var carryX = 0f
                            var carryY = 0f
                            var dragged = false
                            val downTime = down.uptimeMillis

                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val pressed = event.changes.filter { it.pressed }
                                if (pressed.isEmpty()) {
                                    event.changes.forEach { it.consume() }
                                    onDragEnd()
                                    val elapsed = (event.changes.firstOrNull()?.uptimeMillis?.minus(downTime) ?: 999L)
                                    if (!dragged && elapsed < 320L) {
                                        onClick()
                                    }
                                    break
                                }
                                val change = pressed.first()
                                val delta = change.positionChange()
                                change.consume()
                                val dist = delta.getDistance()
                                totalTravel += dist
                                if (totalTravel >= touchSlop * 0.45f) {
                                    dragged = true
                                }
                                carryX += delta.x * sensitivity
                                carryY += delta.y * sensitivity
                                val dx = carryX.roundToInt()
                                val dy = carryY.roundToInt()
                                if (dx != 0 || dy != 0) {
                                    carryX -= dx
                                    carryY -= dy
                                    onFineMove(dx, dy)
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val canvasSize = this.size
                    val cx = canvasSize.width * 0.5f
                    val cy = canvasSize.height * 0.5f
                    val maxR = minOf(canvasSize.width, canvasSize.height) * 0.38f

                    drawCircle(
                        color = tokens.rimLight.copy(alpha = 0.22f),
                        radius = maxR,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.2f)
                    )
                    drawCircle(
                        color = tokens.rimLight.copy(alpha = 0.16f),
                        radius = maxR * 0.52f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.0f)
                    )
                    drawLine(
                        color = tokens.rimLight.copy(alpha = 0.14f),
                        start = Offset(cx - maxR, cy),
                        end = Offset(cx + maxR, cy),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = tokens.rimLight.copy(alpha = 0.14f),
                        start = Offset(cx, cy - maxR),
                        end = Offset(cx, cy + maxR),
                        strokeWidth = 1f
                    )

                    val dotCenter = Offset(
                        cx + rx * (maxR * 0.85f),
                        cy + ry * (maxR * 0.85f)
                    )
                    val glowColor = if (airStatus.paused) Color(0xFFF59E0B) else tokens.accent
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowColor.copy(alpha = 0.55f), Color.Transparent),
                            center = dotCenter,
                            radius = 24.dp.toPx()
                        ),
                        radius = 24.dp.toPx(),
                        center = dotCenter
                    )
                    drawCircle(
                        color = glowColor,
                        radius = 6.5.dp.toPx(),
                        center = dotCenter
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp)
                ) {
                    Text(
                        text = if (mode == TransportMode.IR_BLASTER && !bridgeEnabled) {
                            "Switch to Wi-Fi ADB or turn on Shibma UDP Bridge"
                        } else if (airStatus.paused) {
                            "Aiming paused — tap Aim or drag pad with thumb"
                        } else {
                            "Tilt wrist to point • Tap pad to Click • Drag to fine-tune"
                        },
                        fontSize = 10.sp,
                        fontFamily = tokens.fontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }

            // Sideways Scroll Strip
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tokens.accent.copy(alpha = 0.14f))
                    .border(
                        width = 0.75.dp,
                        color = tokens.accent.copy(alpha = 0.48f),
                        shape = RoundedCornerShape(12.dp)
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
                                val dx = change.positionChange().x
                                change.consume()
                                scrollCarry += (dx * scrollSpeed) / 22f
                                val ticks = scrollCarry.toInt()
                                if (ticks != 0) {
                                    scrollCarry -= ticks
                                    onHorizontalScroll(ticks)
                                }
                            }
                        }
                    }
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Scroll Left",
                    tint = tokens.accent,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    "SIDEWAYS SCROLL",
                    fontSize = 8.5.sp,
                    letterSpacing = 1.3.sp,
                    fontFamily = FontFamily.Monospace,
                    color = tokens.accent
                )
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Scroll Right",
                    tint = tokens.accent,
                    modifier = Modifier.size(15.dp)
                )
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onClick,
                    modifier = Modifier.weight(1.25f).height(38.dp),
                    shape = tokens.buttonShape
                ) {
                    Icon(Icons.Default.GpsFixed, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Click", fontSize = 12.sp, fontFamily = tokens.fontFamily)
                }
                if (mode == TransportMode.IR_BLASTER && !bridgeEnabled) {
                    OutlinedButton(
                        onClick = onIrMouseToggle,
                        modifier = Modifier.weight(1.55f).height(38.dp),
                        shape = tokens.buttonShape
                    ) {
                        Icon(Icons.Default.Mouse, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("IR Mouse", fontSize = 11.sp, fontFamily = tokens.fontFamily)
                    }
                } else {
                    OutlinedButton(
                        onClick = onRightClick,
                        modifier = Modifier.weight(1.05f).height(38.dp),
                        shape = tokens.buttonShape
                    ) {
                        Text("Back", fontSize = 12.sp, fontFamily = tokens.fontFamily)
                    }
                    SpringHoldButton(
                        shape = tokens.buttonShape,
                        hapticsEnabled = hapticsEnabled,
                        onPressStart = { onScrollHoldStart(1) },
                        onPressEnd = onScrollHoldEnd,
                        modifier = Modifier.weight(0.65f).height(38.dp)
                    ) {
                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Scroll Up")
                    }
                    SpringHoldButton(
                        shape = tokens.buttonShape,
                        hapticsEnabled = hapticsEnabled,
                        onPressStart = { onScrollHoldStart(-1) },
                        onPressEnd = onScrollHoldEnd,
                        modifier = Modifier.weight(0.65f).height(38.dp)
                    ) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Scroll Down")
                    }
                }
            }
        }
    }
}

/**
 * Centered/top-floating keyboard modal with imePadding and integrated Voice Typing trigger.
 */
@Composable
fun KeyboardInputDialog(
    mode: TransportMode,
    voiceTextDraft: String,
    onVoiceDraftConsumed: () -> Unit,
    onOpenVoiceTyping: () -> Unit,
    onDismiss: () -> Unit,
    onSendText: (String, Boolean) -> Unit,
    onBackspace: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val tokens = LocalRemoteVisualTokens.current

    LaunchedEffect(voiceTextDraft) {
        if (voiceTextDraft.isNotEmpty()) {
            text = if (text.isEmpty()) voiceTextDraft else "$text $voiceTextDraft"
            onVoiceDraftConsumed()
        }
    }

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
                shape = RoundedCornerShape(26.dp),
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
                                "Type or Speak to CARO TV (${mode.label})",
                                fontWeight = FontWeight.Bold,
                                fontFamily = tokens.fontFamily,
                                fontSize = 15.sp
                            )
                            Text(
                                when (mode) {
                                    TransportMode.WIFI_ADB -> "Sends full text or voice over Wi-Fi ADB"
                                    TransportMode.BLUETOOTH_HID -> "Types text or voice as Bluetooth keyboard"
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = text,
                            onValueChange = { text = it },
                            label = { Text("Enter text, URL, or speak") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(focusRequester)
                        )
                        FilledTonalIconButton(
                            onClick = onOpenVoiceTyping,
                            modifier = Modifier.size(50.dp)
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Type", tint = tokens.accent)
                        }
                    }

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

/**
 * Animated Liquid Glass live voice-typing overlay for hands-free TV typing & search.
 */
@Composable
fun VoiceListeningDialog(
    partialText: String,
    mode: TransportMode,
    onStop: () -> Unit,
    onCancel: () -> Unit
) {
    val tokens = LocalRemoteVisualTokens.current
    val pulseTransition = rememberInfiniteTransition(label = "voice_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_pulse"
    )

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            ThemedPanel(
                elevated = true,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        "Listening (${mode.label})",
                        fontWeight = FontWeight.Bold,
                        fontFamily = tokens.fontFamily,
                        fontSize = 16.sp
                    )
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .graphicsLayer {
                                scaleX = pulse
                                scaleY = pulse
                            }
                            .clip(CircleShape)
                            .background(tokens.accent.copy(alpha = 0.24f))
                            .border(1.5.dp, tokens.accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Mic,
                            contentDescription = "Listening",
                            tint = tokens.accent,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Text(
                        if (partialText.isBlank()) "Speak what you want to type on TV..." else "\"$partialText\"",
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        fontFamily = tokens.fontFamily,
                        color = if (partialText.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier.weight(1f),
                            shape = tokens.buttonShape
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = onStop,
                            modifier = Modifier.weight(1f),
                            shape = tokens.buttonShape
                        ) {
                            Text("Done")
                        }
                    }
                }
            }
        }
    }
}
