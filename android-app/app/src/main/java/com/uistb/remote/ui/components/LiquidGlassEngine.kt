package com.uistb.remote.ui.components

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Layer 0: ambient background canvas (sampled by in-page cards/buttons with zero recursion).
 * Layer 1: full scrollable page layer (sampled by floating top/bottom glass chrome).
 */
internal val LocalAmbientBackdropLayer = compositionLocalOf<GraphicsLayer?> { null }
internal val LocalAmbientRootCoords = compositionLocalOf<LayoutCoordinates?> { null }
internal val LocalPageBackdropLayer = compositionLocalOf<GraphicsLayer?> { null }
internal val LocalPageRootCoords = compositionLocalOf<LayoutCoordinates?> { null }

fun Modifier.captureGlassBackdrop(
    layer: GraphicsLayer,
    onRootPositioned: (LayoutCoordinates) -> Unit
): Modifier = this
    .onGloballyPositioned(onRootPositioned)
    .drawWithContent {
        val w = size.width.roundToInt().coerceAtLeast(1)
        val h = size.height.roundToInt().coerceAtLeast(1)
        layer.record(this, layoutDirection, IntSize(w, h)) {
            this@drawWithContent.drawContent()
        }
        drawLayer(layer)
    }

/**
 * Samples [backdropLayer] behind this surface, applies Gaussian blur + saturation vibrancy
 * (API 31+) and rounded-box SDF edge lens refraction + dispersion via AGSL (API 33+).
 */
fun Modifier.liveLiquidGlass(
    shape: Shape,
    cornerRadius: Dp,
    tintColor: Color,
    usePageBackdrop: Boolean = false,
    blurRadius: Dp = 18.dp,
    refractDp: Dp = 12.dp,
    dispersionDp: Dp = 1.6.dp,
    saturation: Float = 1.40f,
    enabled: Boolean = true
): Modifier = composed {
    if (!enabled) return@composed this

    val backdropLayer = if (usePageBackdrop) {
        LocalPageBackdropLayer.current ?: LocalAmbientBackdropLayer.current
    } else {
        LocalAmbientBackdropLayer.current
    }
    val rootCoords = if (usePageBackdrop) {
        LocalPageRootCoords.current ?: LocalAmbientRootCoords.current
    } else {
        LocalAmbientRootCoords.current
    }

    if (backdropLayer == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return@composed this.clip(shape)
    }

    val density = LocalDensity.current
    val blurPx = with(density) { blurRadius.toPx() }.coerceAtLeast(1f)
    val radiusPx = with(density) { cornerRadius.toPx() }
    val refractPx = with(density) { refractDp.toPx() }
    val dispersionPx = with(density) { dispersionDp.toPx() }

    val glassLayer = rememberGraphicsLayer()
    var selfCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var lastSize by remember { mutableStateOf(IntSize.Zero) }

    val baseBlurAndColor = remember(blurPx, saturation) {
        buildVibrancyBlurEffect(blurPx, saturation)
    }
    val runtimeShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { RuntimeShader(LIQUID_LENS_AGSL) }.getOrNull()
        } else {
            null
        }
    }

    this
        .clip(shape)
        .onGloballyPositioned { coords ->
            selfCoords = coords
        }
        .drawBehind {
            val sc = selfCoords
            val relativeOffset = if (rootCoords != null && rootCoords.isAttached && sc != null && sc.isAttached) {
                rootCoords.localPositionOf(sc, Offset.Zero)
            } else {
                Offset.Zero
            }
            val w = size.width.roundToInt().coerceAtLeast(1)
            val h = size.height.roundToInt().coerceAtLeast(1)
            val intSize = IntSize(w, h)

            if (intSize != lastSize || glassLayer.renderEffect == null) {
                lastSize = intSize
                val androidEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && runtimeShader != null) {
                    buildLensChainEffect(
                        shader = runtimeShader,
                        baseEffect = baseBlurAndColor,
                        width = w.toFloat(),
                        height = h.toFloat(),
                        radiusPx = radiusPx,
                        refractPx = refractPx,
                        dispersionPx = dispersionPx
                    )
                } else {
                    baseBlurAndColor
                }
                glassLayer.renderEffect = androidEffect.asComposeRenderEffect()
            }

            glassLayer.record(this, layoutDirection, intSize) {
                translate(-relativeOffset.x, -relativeOffset.y) {
                    drawLayer(backdropLayer)
                }
            }
            drawLayer(glassLayer)
            drawRect(color = tintColor)
        }
}

@RequiresApi(Build.VERSION_CODES.S)
private fun buildVibrancyBlurEffect(blurPx: Float, saturation: Float): AndroidRenderEffect {
    val blur = AndroidRenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
    val matrix = ColorMatrix().apply { setSaturation(saturation) }
    val colorEffect = AndroidRenderEffect.createColorFilterEffect(ColorMatrixColorFilter(matrix))
    return AndroidRenderEffect.createChainEffect(colorEffect, blur)
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun buildLensChainEffect(
    shader: RuntimeShader,
    baseEffect: AndroidRenderEffect,
    width: Float,
    height: Float,
    radiusPx: Float,
    refractPx: Float,
    dispersionPx: Float
): AndroidRenderEffect {
    shader.setFloatUniform("size", width, height)
    shader.setFloatUniform("radius", radiusPx)
    shader.setFloatUniform("refractStrength", refractPx)
    shader.setFloatUniform("dispersion", dispersionPx)
    val lensEffect = AndroidRenderEffect.createRuntimeShaderEffect(shader, "content")
    return AndroidRenderEffect.createChainEffect(lensEffect, baseEffect)
}

private const val LIQUID_LENS_AGSL = """
uniform shader content;
uniform float2 size;
uniform float radius;
uniform float refractStrength;
uniform float dispersion;

float sdRoundedBox(float2 p, float2 b, float r) {
    float2 q = abs(p) - b + float2(r);
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
}

half4 main(float2 fragCoord) {
    float2 halfSize = max(size * 0.5, float2(1.0));
    float r = min(radius, min(halfSize.x, halfSize.y));
    float2 p = fragCoord - halfSize;
    float d = sdRoundedBox(p, halfSize, r);

    float edgeBand = clamp(min(halfSize.x, halfSize.y) * 0.48, 12.0, 34.0);
    float t = clamp(1.0 - (-d / edgeBand), 0.0, 1.0);
    float curve = t * t * (3.0 - 2.0 * t);

    float2 grad = normalize(p + float2(0.0001));
    float2 uv = fragCoord - grad * (curve * refractStrength);

    float2 maxCoord = max(size - float2(0.5), float2(0.5));
    float2 uvR = clamp(uv + grad * (curve * dispersion), float2(0.5), maxCoord);
    float2 uvG = clamp(uv, float2(0.5), maxCoord);
    float2 uvB = clamp(uv - grad * (curve * dispersion), float2(0.5), maxCoord);

    half4 cR = content.eval(uvR);
    half4 cG = content.eval(uvG);
    half4 cB = content.eval(uvB);

    float topLeft = clamp((-p.x / halfSize.x - p.y / halfSize.y) * 0.5 + 0.5, 0.0, 1.0);
    float sheen = curve * 0.14 * (0.35 + 0.65 * topLeft);
    return half4(
        clamp(float(cR.r) + sheen, 0.0, 1.0),
        clamp(float(cG.g) + sheen, 0.0, 1.0),
        clamp(float(cB.b) + sheen, 0.0, 1.0),
        float(cG.a)
    );
}
"""
