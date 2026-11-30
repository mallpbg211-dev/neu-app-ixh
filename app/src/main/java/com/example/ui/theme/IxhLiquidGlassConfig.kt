package com.example.ui.theme

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy

/**
 * Tingkatan renderer Liquid Glass adaptif berdasarkan kemampuan perangkat & API level Android:
 * - KYANT_SHADER_API33: Android 13+ (API 33+) menggunakan Kyant0 Backdrop (`drawBackdrop`, `vibrancy`, `blur`, `lens`).
 * - COMPAT_MAGNIFIER_API26_32: Android 8–12 (API 26–32) menggunakan compatibility magnifier `GraphicsLayer`
 *   dengan skala pembesaran 1.20x dari titik tengah/gestur, tint putih transparan, highlight tepi, & blur khusus API 31+.
 * - SIMPLE_FALLBACK: Kaca sederhana tanpa capture/shader saat efek dimatikan, low-RAM, atau hardware acceleration tidak aktif.
 */
enum class LiquidGlassRenderTier(val displayLabel: String) {
    KYANT_SHADER_API33("Android 13+ • Kyant0 Shader & Lens"),
    COMPAT_MAGNIFIER_API26_32("Android 8–12 • Compatibility Magnifier 1,2x"),
    SIMPLE_FALLBACK("Fallback Kaca Sederhana")
}

object IxhLiquidGlassSupport {
    const val COMPAT_MAGNIFY_SCALE: Float = 1.20f
    const val SNAPSHOT_MIN_INTERVAL_MS: Long = 55L // ~18 FPS batas penyegaran latar

    /**
     * Memeriksa apakah perangkat masuk kategori low-RAM melalui ActivityManager.isLowRamDevice.
     */
    fun isLowRamDevice(context: Context): Boolean {
        return runCatching {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            am?.isLowRamDevice == true
        }.getOrDefault(false)
    }

    /**
     * Menelusuri ContextWrapper secara aman untuk menemukan Activity induk tanpa ClassCastException.
     */
    tailrec fun findActivity(context: Context): Activity? = when (context) {
        is Activity -> context
        is ContextWrapper -> context.baseContext?.let { findActivity(it) }
        else -> null
    }

    fun resolveRenderTier(
        sdkInt: Int = Build.VERSION.SDK_INT,
        isGlassTheme: Boolean,
        glassEffectEnabled: Boolean,
        lowRamSolidMode: Boolean,
        isLowRamDevice: Boolean,
        isHardwareAccelerated: Boolean,
        hasKyantBackdrop: Boolean,
        hasCompatBackdrop: Boolean
    ): LiquidGlassRenderTier {
        if (!isGlassTheme || !glassEffectEnabled || lowRamSolidMode || isLowRamDevice || !isHardwareAccelerated) {
            return LiquidGlassRenderTier.SIMPLE_FALLBACK
        }
        if (sdkInt >= Build.VERSION_CODES.TIRAMISU && hasKyantBackdrop) {
            return LiquidGlassRenderTier.KYANT_SHADER_API33
        }
        if (sdkInt >= Build.VERSION_CODES.O && hasCompatBackdrop) {
            return LiquidGlassRenderTier.COMPAT_MAGNIFIER_API26_32
        }
        return LiquidGlassRenderTier.SIMPLE_FALLBACK
    }

    fun shouldRefreshBackdropSnapshot(
        hasRecorded: Boolean,
        nowUptimeMs: Long,
        lastRecordUptimeMs: Long,
        minIntervalMs: Long = SNAPSHOT_MIN_INTERVAL_MS
    ): Boolean {
        if (!hasRecorded) return true
        if (nowUptimeMs < lastRecordUptimeMs) return true
        return (nowUptimeMs - lastRecordUptimeMs) >= minIntervalMs
    }

    fun computeMagnifiedTransformPivot(
        glassWidth: Float,
        glassHeight: Float,
        gestureFocalOffset: Offset
    ): Offset {
        if (glassWidth <= 0f || glassHeight <= 0f) return Offset.Zero
        val cx = (glassWidth * 0.5f + gestureFocalOffset.x).coerceIn(glassWidth * 0.15f, glassWidth * 0.85f)
        val cy = (glassHeight * 0.5f + gestureFocalOffset.y).coerceIn(glassHeight * 0.20f, glassHeight * 0.80f)
        return Offset(cx, cy)
    }
}

@Stable
class IxhCompatBackdropState(
    val graphicsLayer: GraphicsLayer
) {
    var rootOffset by mutableStateOf(Offset.Zero)
    var hasRecorded by mutableStateOf(false)
    var lastRecordUptimeMs: Long = 0L

    fun updateRootOffset(newOffset: Offset) {
        if (kotlin.math.abs(rootOffset.x - newOffset.x) > 0.5f ||
            kotlin.math.abs(rootOffset.y - newOffset.y) > 0.5f
        ) {
            rootOffset = newOffset
        }
    }
}

@Composable
fun rememberIxhCompatBackdropState(): IxhCompatBackdropState {
    val graphicsLayer = rememberGraphicsLayer()
    return remember(graphicsLayer) { IxhCompatBackdropState(graphicsLayer) }
}

val LocalCompatBackdrop = staticCompositionLocalOf<IxhCompatBackdropState?> { null }

/**
 * Menangkap konten latar ke dalam [GraphicsLayer] untuk Compatibility Magnifier (Android 8–12)
 * dengan pembatasan refresh ~18 FPS saat konten bergerak agar scrolling tetap halus dan tanpa alokasi per frame.
 */
fun Modifier.ixhCompatBackdropSource(
    state: IxhCompatBackdropState,
    enabled: Boolean
): Modifier = if (!enabled) {
    this
} else {
    this
        .onGloballyPositioned { coords ->
            state.updateRootOffset(coords.positionInRoot())
        }
        .drawWithContent {
            val now = SystemClock.uptimeMillis()
            if (size.width > 0f && size.height > 0f &&
                IxhLiquidGlassSupport.shouldRefreshBackdropSnapshot(
                    hasRecorded = state.hasRecorded,
                    nowUptimeMs = now,
                    lastRecordUptimeMs = state.lastRecordUptimeMs
                )
            ) {
                state.lastRecordUptimeMs = now
                state.graphicsLayer.record {
                    this@drawWithContent.drawContent()
                }
                if (!state.hasRecorded) {
                    state.hasRecorded = true
                }
            }
            this@drawWithContent.drawContent()
        }
}

/**
 * Layer kaca adaptif (maksimal digunakan pada 1–2 elemen utama seperti LiquidBottomTabs & pratinjau lensa).
 * - Android 13+: Kyant0 Backdrop (`drawBackdrop`, `vibrancy`, `blur`, `lens`).
 * - Android 8–12: `GraphicsLayer` Compatibility Magnifier (skala 1.20x dari titik tengah/gestur) + blur API 31+.
 * - Nonaktif / low-RAM / fallback: kaca semi-transparan ringan tanpa shader atau capture.
 */
@Composable
fun IxhAdaptiveGlassLayer(
    shape: Shape,
    surfaceTint: Color,
    modifier: Modifier = Modifier,
    blurDp: Dp = 18.dp,
    refractionHeightDp: Dp = 16.dp,
    refractionAmountDp: Dp = 30.dp,
    magnifyScale: Float = IxhLiquidGlassSupport.COMPAT_MAGNIFY_SCALE,
    gestureFocalOffset: Offset = Offset.Zero,
    overrideKyantBackdrop: com.kyant.backdrop.backdrops.LayerBackdrop? = null,
    overrideCompatBackdrop: IxhCompatBackdropState? = null
) {
    val design = LocalIxhDesign.current
    val view = LocalView.current
    val kyantBackdrop = overrideKyantBackdrop ?: LocalLayerBackdrop.current
    val compatBackdrop = overrideCompatBackdrop ?: LocalCompatBackdrop.current
    val tier = IxhLiquidGlassSupport.resolveRenderTier(
        sdkInt = Build.VERSION.SDK_INT,
        isGlassTheme = design.isGlass,
        glassEffectEnabled = design.glassEffectEnabled,
        lowRamSolidMode = design.lowRamSolidMode,
        isLowRamDevice = design.isLowRamHardware,
        isHardwareAccelerated = view.isHardwareAccelerated,
        hasKyantBackdrop = kyantBackdrop != null,
        hasCompatBackdrop = compatBackdrop != null
    )

    val rimHighlightBrush = remember(design.darkMode) {
        Brush.verticalGradient(
            colors = if (design.darkMode) {
                listOf(
                    Color.White.copy(alpha = 0.24f),
                    Color.White.copy(alpha = 0.05f),
                    Color.White.copy(alpha = 0.10f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.62f),
                    Color.White.copy(alpha = 0.14f),
                    Color.White.copy(alpha = 0.30f)
                )
            }
        )
    }
    val rimBorderColor = remember(design.darkMode) {
        if (design.darkMode) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.72f)
    }

    when (tier) {
        LiquidGlassRenderTier.KYANT_SHADER_API33 -> {
            val activeBackdrop = kyantBackdrop!!
            Box(
                modifier = modifier
                    .clip(shape)
                    .drawBackdrop(
                        backdrop = activeBackdrop,
                        shape = { shape },
                        effects = {
                            vibrancy()
                            blur(blurDp.toPx())
                            lens(refractionHeightDp.toPx(), refractionAmountDp.toPx())
                        },
                        onDrawSurface = {
                            drawRect(surfaceTint)
                        }
                    )
                    .border(1.3.dp, rimBorderColor, shape)
                    .drawBehind {
                        drawRect(brush = rimHighlightBrush)
                    }
            )
        }

        LiquidGlassRenderTier.COMPAT_MAGNIFIER_API26_32 -> {
            val activeCompat = compatBackdrop!!
            var glassRootOffset by remember { mutableStateOf(Offset.Zero) }
            val reusableClipPath = remember { Path() }
            val effectiveScale = magnifyScale.coerceIn(1.1f, 1.3f)
            val tintColor = if (design.darkMode) {
                Color(0xFF1F1D26).copy(alpha = 0.42f)
            } else {
                Color.White.copy(alpha = 0.34f)
            }

            Box(
                modifier = modifier
                    .clip(shape)
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot()
                        if (kotlin.math.abs(glassRootOffset.x - pos.x) > 0.5f ||
                            kotlin.math.abs(glassRootOffset.y - pos.y) > 0.5f
                        ) {
                            glassRootOffset = pos
                        }
                    }
            ) {
                // Layer pembesar latar: hanya layer ini yang dikenai blur pada API 31–32
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                Modifier.blur(blurDp, BlurredEdgeTreatment(shape))
                            } else {
                                Modifier
                            }
                        )
                        .drawBehind {
                            if (size.width > 0f && size.height > 0f && activeCompat.hasRecorded) {
                                val relX = glassRootOffset.x - activeCompat.rootOffset.x
                                val relY = glassRootOffset.y - activeCompat.rootOffset.y
                                val pivot = IxhLiquidGlassSupport.computeMagnifiedTransformPivot(
                                    glassWidth = size.width,
                                    glassHeight = size.height,
                                    gestureFocalOffset = gestureFocalOffset
                                )
                                reusableClipPath.rewind()
                                reusableClipPath.addOutline(
                                    shape.createOutline(size, layoutDirection, this)
                                )
                                withTransform({
                                    clipPath(reusableClipPath)
                                    translate(left = pivot.x, top = pivot.y)
                                    scale(scaleX = effectiveScale, scaleY = effectiveScale, pivot = Offset.Zero)
                                    translate(left = -(relX + pivot.x), top = -(relY + pivot.y))
                                }) {
                                    drawLayer(activeCompat.graphicsLayer)
                                }
                            }
                        }
                )
                // Overlay tint putih transparan + specular highlight tepi kaca
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(tintColor, shape)
                        .drawBehind {
                            drawRect(brush = rimHighlightBrush)
                        }
                        .border(1.4.dp, rimBorderColor, shape)
                )
            }
        }

        LiquidGlassRenderTier.SIMPLE_FALLBACK -> {
            val fallbackTint = if (design.darkMode) {
                Color(0xFF26242E).copy(alpha = 0.88f)
            } else {
                Color.White.copy(alpha = 0.84f)
            }
            Box(
                modifier = modifier
                    .clip(shape)
                    .background(fallbackTint, shape)
                    .drawBehind {
                        drawRect(brush = rimHighlightBrush)
                    }
                    .border(1.2.dp, rimBorderColor, shape)
            )
        }
    }
}
