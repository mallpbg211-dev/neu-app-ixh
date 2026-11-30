package com.example.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.LayerBackdrop

// ============================================================================
// IX-H HUB 1.0 — HYBRID PREMIUM NEUBRUTALISM DESIGN TOKENS
// Sumber Kebenaran: MASTER_PROMPT_V2_IXH_HUB_1.0_REFERENSI_FINAL.md (§3.3–3.5)
// & referensi_desain_system.png
// ============================================================================

enum class VisualThemeStyle {
    NEUBRUTALISM,
    LIQUID_GLASS
}

/**
 * Spacing System (Basis 4dp / 8dp — Master Prompt V2 §3.3 & referensi_desain_system.png)
 */
@Immutable
data class IxhSpacingTokens(
    val space4: Dp = 4.dp,   // Mikro
    val space8: Dp = 8.dp,   // Kecil
    val space12: Dp = 12.dp, // Jarak komponen
    val space16: Dp = 16.dp, // Padding standar
    val space20: Dp = 20.dp, // Antarkelompok
    val space24: Dp = 24.dp, // Antarseksi
    val space32: Dp = 32.dp  // Jarak besar
)

/**
 * Radius System (Master Prompt V2 §3.4 & referensi_desain_system.png)
 */
@Immutable
data class IxhRadiusTokens(
    val small: Dp = 8.dp,       // Small: 8dp
    val medium: Dp = 12.dp,     // Medium: 12dp
    val large: Dp = 16.dp,      // Large: 16dp
    val extraLarge: Dp = 24.dp, // Extra Large: 24dp
    val full: Dp = 999.dp       // Full: Pill
) {
    val smallShape: RoundedCornerShape get() = RoundedCornerShape(small)
    val mediumShape: RoundedCornerShape get() = RoundedCornerShape(medium)
    val largeShape: RoundedCornerShape get() = RoundedCornerShape(large)
    val extraLargeShape: RoundedCornerShape get() = RoundedCornerShape(extraLarge)
    val fullPillShape: Shape get() = CircleShape
}

/**
 * Border & Outline System (Master Prompt V2 §3.5 & referensi_desain_system.png)
 */
@Immutable
data class IxhBorderTokens(
    val thin: Dp = 1.5.dp,
    val regular: Dp = 2.dp,
    val thick: Dp = 2.6.dp,
    val primaryOutline: Color = IxhCharcoal,
    val mutedOutline: Color = IxhCharcoal
)

/**
 * Elevation / Tactile Shadow System (Master Prompt V2 §3.5 & referensi_desain_system.png)
 * - Low: 2.5 dp
 * - Medium: 4.5 dp
 * - High: 8 dp
 */
enum class IxhElevationLevel(val offsetDp: Dp, val label: String) {
    NONE(0.dp, "None (0 dp)"),
    LOW(2.5.dp, "Low (2.5 dp)"),
    MEDIUM(4.5.dp, "Medium (4.5 dp)"),
    HIGH(8.dp, "High (8 dp)")
}

@Immutable
data class IxhElevationTokens(
    val low: Dp = 2.5.dp,
    val medium: Dp = 4.5.dp,
    val high: Dp = 8.dp
)

@Immutable
data class IxhDesignTokens(
    val style: VisualThemeStyle = VisualThemeStyle.NEUBRUTALISM,
    val darkMode: Boolean = false,
    val lowRamSolidMode: Boolean = true,
    val glassEffectEnabled: Boolean = true,
    val isLowRamHardware: Boolean = false,
    val spacing: IxhSpacingTokens = IxhSpacingTokens(),
    val radius: IxhRadiusTokens = IxhRadiusTokens(),
    val border: IxhBorderTokens = IxhBorderTokens(),
    val elevation: IxhElevationTokens = IxhElevationTokens(),
    // Token spesifik komponen & kompatibilitas mundur
    val cardCornerRadius: Dp = 18.dp,
    val buttonCornerRadius: Dp = 999.dp,
    val inputCornerRadius: Dp = 999.dp,
    val primaryStrokeWidth: Dp = 2.4.dp,
    val secondaryStrokeWidth: Dp = 2.dp,
    val shadowOffsetY: Dp = 4.dp
) {
    val isGlass: Boolean get() = style == VisualThemeStyle.LIQUID_GLASS
    val canUseHeavyGlass: Boolean
        get() = isGlass && glassEffectEnabled && !lowRamSolidMode && !isLowRamHardware

    fun shouldUseKyantBackdrop(sdkInt: Int = android.os.Build.VERSION.SDK_INT): Boolean =
        canUseHeavyGlass && sdkInt >= android.os.Build.VERSION_CODES.TIRAMISU

    fun shouldUseCompatMagnifier(sdkInt: Int = android.os.Build.VERSION.SDK_INT): Boolean =
        canUseHeavyGlass && sdkInt in android.os.Build.VERSION_CODES.O..android.os.Build.VERSION_CODES.S_V2

    val resolvedBackground: Color
        get() = if (darkMode) Color(0xFF161519) else IxhBackgroundCream
    val resolvedSurface: Color
        get() = when {
            darkMode && isGlass && !lowRamSolidMode -> Color(0xFF26242C).copy(alpha = 0.88f)
            darkMode -> Color(0xFF232127)
            isGlass && !lowRamSolidMode -> Color(0xFFFFFFFF).copy(alpha = 0.86f)
            else -> IxhSurfacePrimary
        }
    val resolvedSurfaceMuted: Color
        get() = if (darkMode) Color(0xFF322F38) else IxhSurfaceSecondary
    val resolvedInk: Color
        get() = if (darkMode) Color(0xFFF7F2E4) else IxhCharcoal
    val resolvedTextSecondary: Color
        get() = if (darkMode) Color(0xFFC5BCAE) else IxhTextSecondary
    val resolvedOutline: Color
        get() = when {
            darkMode && isGlass -> Color(0xFF5D5647)
            darkMode -> Color(0xFFE0B422)
            isGlass -> IxhGlassBorder
            else -> IxhCharcoal
        }
    val resolvedShadowColor: Color
        get() = if (darkMode) Color(0xFFA68216) else IxhCharcoal
    val resolvedYellowSoft: Color
        get() = if (darkMode) Color(0xFF3A3114) else IxhLightYellow
    val resolvedPopMintBg: Color
        get() = if (darkMode) Color(0xFF133D29) else IxhPopMintBg
    val resolvedPopSkyBg: Color
        get() = if (darkMode) Color(0xFF14314E) else IxhPopSkyBg
    val resolvedPopCoralBg: Color
        get() = if (darkMode) Color(0xFF472115) else IxhPopCoralBg
    val resolvedPopLavenderBg: Color
        get() = if (darkMode) Color(0xFF2D1F4B) else IxhPopLavenderBg
    val resolvedPopPinkBg: Color
        get() = if (darkMode) Color(0xFF461B33) else IxhPopPinkBg
    val resolvedSuccessBg: Color
        get() = if (darkMode) Color(0xFF133D29) else IxhPopMintBg
    val resolvedSuccessText: Color
        get() = if (darkMode) Color(0xFF7DE2AD) else IxhSuccessText
    val resolvedWarningBg: Color
        get() = if (darkMode) Color(0xFF3D2E10) else IxhWarningBg
    val resolvedWarningText: Color
        get() = if (darkMode) Color(0xFFFFCF70) else IxhWarningText
    val resolvedErrorBg: Color
        get() = if (darkMode) Color(0xFF421C1F) else IxhErrorBg
    val resolvedErrorText: Color
        get() = if (darkMode) Color(0xFFFF8E94) else IxhErrorText
    val resolvedInfoBg: Color
        get() = if (darkMode) Color(0xFF14314E) else IxhPopSkyBg
    val resolvedInfoText: Color
        get() = if (darkMode) Color(0xFF8BC4FF) else IxhInfoText
}

val LocalIxhDesign = staticCompositionLocalOf { IxhDesignTokens() }

val LocalLayerBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

private val LightColorScheme = lightColorScheme(
    primary = IxhPrimaryYellow,
    onPrimary = IxhCharcoal,
    primaryContainer = IxhLightYellow,
    onPrimaryContainer = IxhCharcoal,
    secondary = IxhSecondaryYellow,
    onSecondary = IxhCharcoal,
    secondaryContainer = IxhInfoBg,
    onSecondaryContainer = IxhCharcoal,
    tertiary = IxhSuccess,
    onTertiary = Color.White,
    tertiaryContainer = IxhSuccessBg,
    onTertiaryContainer = IxhCharcoal,
    background = IxhBackgroundCream,
    onBackground = IxhCharcoal,
    surface = IxhSurfacePrimary,
    onSurface = IxhCharcoal,
    surfaceVariant = IxhSurfaceSecondary,
    onSurfaceVariant = IxhTextSecondary,
    error = IxhError,
    onError = Color.White,
    errorContainer = IxhErrorBg,
    onErrorContainer = IxhCharcoal,
    outline = IxhCharcoal,
    outlineVariant = IxhMutedBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = IxhPrimaryYellow,
    onPrimary = IxhCharcoal,
    primaryContainer = Color(0xFF4B3B00),
    onPrimaryContainer = IxhLightYellow,
    secondary = IxhSecondaryYellow,
    onSecondary = IxhCharcoal,
    secondaryContainer = Color(0xFF172F49),
    onSecondaryContainer = Color(0xFFD4E8FC),
    tertiary = IxhSuccess,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF173626),
    onTertiaryContainer = Color(0xFF7DE2AD),
    background = Color(0xFF161519),
    onBackground = Color(0xFFF7F2E4),
    surface = Color(0xFF232127),
    onSurface = Color(0xFFF7F2E4),
    surfaceVariant = Color(0xFF322F38),
    onSurfaceVariant = Color(0xFFC5BCAE),
    error = IxhError,
    onError = Color.White,
    errorContainer = Color(0xFF421C1F),
    onErrorContainer = Color(0xFFFFB4B8),
    outline = Color(0xFFE0B422),
    outlineVariant = Color(0xFF464239)
)

val IxhShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = CircleShape
)

@Composable
fun MyApplicationTheme(
    visualStyle: VisualThemeStyle = VisualThemeStyle.NEUBRUTALISM,
    darkTheme: Boolean = false,
    lowRamSolidMode: Boolean = true,
    glassEffectEnabled: Boolean = true,
    isLowRamHardware: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val tokens = remember(visualStyle, darkTheme, lowRamSolidMode, glassEffectEnabled, isLowRamHardware) {
        IxhDesignTokens(
            style = visualStyle,
            darkMode = darkTheme,
            lowRamSolidMode = lowRamSolidMode,
            glassEffectEnabled = glassEffectEnabled,
            isLowRamHardware = isLowRamHardware,
            cardCornerRadius = if (visualStyle == VisualThemeStyle.LIQUID_GLASS) 18.dp else 16.dp,
            buttonCornerRadius = if (visualStyle == VisualThemeStyle.LIQUID_GLASS) 16.dp else 12.dp
        )
    }

    CompositionLocalProvider(LocalIxhDesign provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = IxhShapes,
            content = content
        )
    }
}
