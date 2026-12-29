package jp.kaleidot725.adbpad.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.strings.toAppStrings

@Composable
fun AdbPadTheme(
    isDark: Boolean = false,
    appearance: Appearance? = null,
    accentColor: AccentColor = AccentColor.GREEN,
    fontScale: FontScale = FontScale.SCALE_100,
    language: LanguageType = LanguageType.ENGLISH,
    content: @Composable () -> Unit,
) {
    val variant =
        if (appearance != null) {
            resolveThemeVariant(appearance, systemDark = isDark)
        } else {
            if (isDark) AdbPadThemeVariant.DARK else AdbPadThemeVariant.LIGHT
        }
    val palette = paletteFor(variant)
    val colorScheme = createPaletteColorScheme(palette, variant.isDark)
    val baseDensity = LocalDensity.current
    val scaledDensity =
        Density(
            density = baseDensity.density * fontScale.scale,
            fontScale = baseDensity.fontScale,
        )

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalAppStrings provides language.toAppStrings(),
        LocalAdbPadPalette provides palette,
        LocalAdbPadThemeVariant provides variant,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AdbPadTypography,
            shapes = AdbPadShapes,
            content = content,
        )
    }
}

private val AdbPadShapes =
    Shapes(
        extraSmall = RoundedCornerShape(6.dp),
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(16.dp),
        extraLarge = RoundedCornerShape(20.dp),
    )

private val AdbPadTypography =
    Typography(
        titleLarge =
            TextStyle(
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                letterSpacing = (-0.2).sp,
            ),
        titleMedium =
            TextStyle(
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                letterSpacing = (-0.1).sp,
            ),
        titleSmall =
            TextStyle(
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                letterSpacing = 0.sp,
            ),
        bodyLarge =
            TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
        bodyMedium =
            TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            ),
        bodySmall =
            TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            ),
        labelLarge =
            TextStyle(
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            ),
        labelMedium =
            TextStyle(
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            ),
        labelSmall =
            TextStyle(
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 14.sp,
            ),
    )

private fun createPaletteColorScheme(
    palette: AdbPadPalette,
    isDark: Boolean,
): ColorScheme {
    val onPrimary = if (isDark) Color(0xFF04101A) else Color(0xFFFFFFFF)
    val onError = if (isDark) Color(0xFF1C0505) else Color(0xFFFFFFFF)
    return ColorScheme(
        primary = palette.accentFg,
        onPrimary = onPrimary,
        primaryContainer = palette.accentFg.copy(alpha = if (isDark) 0.18f else 0.12f),
        onPrimaryContainer = palette.accentFg,
        inversePrimary = palette.accentFg.copy(alpha = 0.8f),
        secondary = palette.fgMuted,
        onSecondary = onPrimary,
        secondaryContainer = palette.canvasInset,
        onSecondaryContainer = palette.fgDefault,
        tertiary = palette.doneFg,
        onTertiary = onPrimary,
        tertiaryContainer = palette.canvasInset,
        onTertiaryContainer = palette.fgDefault,
        background = palette.canvasSubtle,
        onBackground = palette.fgDefault,
        surface = palette.canvasDefault,
        onSurface = palette.fgDefault,
        surfaceVariant = palette.canvasSubtle,
        onSurfaceVariant = palette.fgMuted,
        surfaceTint = palette.accentFg,
        inverseSurface = palette.fgDefault,
        inverseOnSurface = palette.canvasDefault,
        error = palette.dangerFg,
        onError = onError,
        errorContainer = palette.dangerFg.copy(alpha = if (isDark) 0.18f else 0.10f),
        onErrorContainer = palette.dangerFg,
        outline = palette.borderDefault,
        outlineVariant = palette.borderMuted,
        scrim = Color.Black.copy(alpha = if (isDark) 0.62f else 0.45f),
        surfaceBright = palette.canvasDefault,
        surfaceDim = palette.canvasSubtle,
        surfaceContainer = palette.canvasSubtle,
        surfaceContainerHigh = palette.canvasInset,
        surfaceContainerHighest = palette.canvasInset,
        surfaceContainerLow = palette.canvasSubtle,
        surfaceContainerLowest = palette.canvasDefault,
    )
}

@Preview
@Composable
private fun AdbPadTheme_Preview() {
    AdbPadTheme {
        Surface {
            Text("AdbPad Theme")
        }
    }
}
