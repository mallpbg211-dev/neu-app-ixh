package com.example

import android.os.Build
import androidx.compose.ui.geometry.Offset
import com.example.ui.theme.IxhLiquidGlassSupport
import com.example.ui.theme.LiquidGlassRenderTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IxhLiquidGlassSupportTest {

    @Test
    fun resolveRenderTierSelectsKyantShaderOnAndroid13Plus() {
        val tier = IxhLiquidGlassSupport.resolveRenderTier(
            sdkInt = Build.VERSION_CODES.TIRAMISU,
            isGlassTheme = true,
            glassEffectEnabled = true,
            lowRamSolidMode = false,
            isLowRamDevice = false,
            isHardwareAccelerated = true,
            hasKyantBackdrop = true,
            hasCompatBackdrop = true
        )
        assertEquals(LiquidGlassRenderTier.KYANT_SHADER_API33, tier)
    }

    @Test
    fun resolveRenderTierSelectsCompatMagnifierOnAndroid8To12() {
        val android8 = IxhLiquidGlassSupport.resolveRenderTier(
            sdkInt = Build.VERSION_CODES.O,
            isGlassTheme = true,
            glassEffectEnabled = true,
            lowRamSolidMode = false,
            isLowRamDevice = false,
            isHardwareAccelerated = true,
            hasKyantBackdrop = true,
            hasCompatBackdrop = true
        )
        val android12 = IxhLiquidGlassSupport.resolveRenderTier(
            sdkInt = Build.VERSION_CODES.S_V2,
            isGlassTheme = true,
            glassEffectEnabled = true,
            lowRamSolidMode = false,
            isLowRamDevice = false,
            isHardwareAccelerated = true,
            hasKyantBackdrop = true,
            hasCompatBackdrop = true
        )
        assertEquals(LiquidGlassRenderTier.COMPAT_MAGNIFIER_API26_32, android8)
        assertEquals(LiquidGlassRenderTier.COMPAT_MAGNIFIER_API26_32, android12)
    }

    @Test
    fun resolveRenderTierFallsBackOnLowRamDisabledEffectOrSoftwareCanvas() {
        val lowRamTier = IxhLiquidGlassSupport.resolveRenderTier(
            sdkInt = Build.VERSION_CODES.UPSIDE_DOWN_CAKE,
            isGlassTheme = true,
            glassEffectEnabled = true,
            lowRamSolidMode = false,
            isLowRamDevice = true,
            isHardwareAccelerated = true,
            hasKyantBackdrop = true,
            hasCompatBackdrop = true
        )
        val toggleOffTier = IxhLiquidGlassSupport.resolveRenderTier(
            sdkInt = Build.VERSION_CODES.UPSIDE_DOWN_CAKE,
            isGlassTheme = true,
            glassEffectEnabled = false,
            lowRamSolidMode = false,
            isLowRamDevice = false,
            isHardwareAccelerated = true,
            hasKyantBackdrop = true,
            hasCompatBackdrop = true
        )
        val softwareTier = IxhLiquidGlassSupport.resolveRenderTier(
            sdkInt = Build.VERSION_CODES.S,
            isGlassTheme = true,
            glassEffectEnabled = true,
            lowRamSolidMode = false,
            isLowRamDevice = false,
            isHardwareAccelerated = false,
            hasKyantBackdrop = true,
            hasCompatBackdrop = true
        )
        assertEquals(LiquidGlassRenderTier.SIMPLE_FALLBACK, lowRamTier)
        assertEquals(LiquidGlassRenderTier.SIMPLE_FALLBACK, toggleOffTier)
        assertEquals(LiquidGlassRenderTier.SIMPLE_FALLBACK, softwareTier)
    }

    @Test
    fun snapshotThrottleLimitsRefreshRateToAround18Fps() {
        assertTrue(IxhLiquidGlassSupport.shouldRefreshBackdropSnapshot(hasRecorded = false, nowUptimeMs = 100L, lastRecordUptimeMs = 0L))
        assertFalse(IxhLiquidGlassSupport.shouldRefreshBackdropSnapshot(hasRecorded = true, nowUptimeMs = 130L, lastRecordUptimeMs = 100L))
        assertTrue(IxhLiquidGlassSupport.shouldRefreshBackdropSnapshot(hasRecorded = true, nowUptimeMs = 155L, lastRecordUptimeMs = 100L))
    }

    @Test
    fun magnifiedTransformPivotClampsSafelyWithinGlassBounds() {
        val centered = IxhLiquidGlassSupport.computeMagnifiedTransformPivot(200f, 100f, Offset.Zero)
        assertEquals(Offset(100f, 50f), centered)

        val extremeRight = IxhLiquidGlassSupport.computeMagnifiedTransformPivot(200f, 100f, Offset(500f, -500f))
        assertEquals(Offset(170f, 20f), extremeRight)
    }
}
