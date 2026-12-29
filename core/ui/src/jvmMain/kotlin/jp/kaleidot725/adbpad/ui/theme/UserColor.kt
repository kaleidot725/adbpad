package jp.kaleidot725.adbpad.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor

object UserColor {
    @Composable
    fun isLightTheme(): Boolean = MaterialTheme.colorScheme.surface.luminance() > 0.5

    @Composable
    fun getSplitterColor(): Color = LocalAdbPadPalette.current.borderDefault

    @Composable
    fun getGlassBorderColor(): Color = LocalAdbPadPalette.current.borderDefault

    @Composable
    fun getIslandBorderBrush(): Brush {
        val palette = LocalAdbPadPalette.current
        return if (isLightTheme()) {
            Brush.verticalGradient(
                colors =
                    listOf(
                        Color.White.copy(alpha = 0.85f),
                        palette.borderDefault,
                    ),
            )
        } else {
            Brush.verticalGradient(
                colors =
                    listOf(
                        Color.White.copy(alpha = 0.14f),
                        palette.borderDefault.copy(alpha = 0.85f),
                    ),
            )
        }
    }

    @Composable
    fun getIslandColor(): Color = LocalAdbPadPalette.current.canvasDefault.copy(alpha = if (isLightTheme()) 0.92f else 0.88f)

    @Composable
    fun getGlassToolbarColor(): Color = LocalAdbPadPalette.current.canvasSubtle.copy(alpha = if (isLightTheme()) 0.86f else 0.82f)

    @Composable
    fun getCanvasBrush(): Brush {
        val palette = LocalAdbPadPalette.current
        val accent = palette.accentFg
        val base = palette.canvasSubtle
        return Brush.linearGradient(
            colors =
                listOf(
                    base,
                    Color(
                        red = (base.red * 0.94f + accent.red * 0.06f).coerceIn(0f, 1f),
                        green = (base.green * 0.94f + accent.green * 0.06f).coerceIn(0f, 1f),
                        blue = (base.blue * 0.94f + accent.blue * 0.06f).coerceIn(0f, 1f),
                        alpha = 1f,
                    ),
                    base,
                ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )
    }

    @Composable
    fun getFloatingBackgroundColor(): Color = LocalAdbPadPalette.current.canvasDefault

    @Composable
    fun getContentBackgroundColor(): Color =
        if (isLightTheme()) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        } else {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
        }

    @Composable
    fun getGlassSelectedBorderColor(): Color =
        if (isLightTheme()) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
        } else {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
        }

    @Composable
    fun getDropdownBackgroundColor(): Color = LocalAdbPadPalette.current.canvasDefault

    @Composable
    fun getStatusOnlineColor(): Color = LocalAdbPadPalette.current.successFg

    fun AccentColor.getColor(isLight: Boolean): Color = Color(if (isLight) lightColorHex else darkColorHex)

    object Light {
        val PRIMARY = Color(0xFF2563EB)
        val PRIMARY_VARIANT = Color(0xFFDBEAFE)
        val ON_PRIMARY = Color(0xFFFFFFFF)
        val SECONDARY = Color(0xFF64748B)
        val SECONDARY_VARIANT = Color(0xFFE2E8F0)
        val ON_SECONDARY = Color(0xFFFFFFFF)
        val ERROR = Color(0xFFDC2626)
        val ON_ERROR = Color(0xFFFFFFFF)
        val BACKGROUND = Color(0xFFF6F8FA)
        val ON_BACKGROUND = Color(0xFF1F2328)
        val SURFACE = Color(0xFFFFFFFF)
        val ON_SURFACE = Color(0xFF1F2328)
        val ON_SURFACE_VARIANT = Color(0xFF656D76)
        val SURFACE_CONTAINER = Color(0xFFF6F8FA)
    }

    object Dark {
        val PRIMARY = Color(0xFF60A5FA)
        val PRIMARY_VARIANT = Color(0xFF1E3A8A)
        val ON_PRIMARY = Color(0xFF04101A)
        val SECONDARY = Color(0xFF8B949E)
        val SECONDARY_VARIANT = Color(0xFF21262D)
        val ON_SECONDARY = Color(0xFFFFFFFF)
        val ERROR = Color(0xFFF85149)
        val ON_ERROR = Color(0xFF1C0505)
        val BACKGROUND = Color(0xFF0D1117)
        val ON_BACKGROUND = Color(0xFFE6EDF3)
        val SURFACE = Color(0xFF161B22)
        val ON_SURFACE = Color(0xFFE6EDF3)
        val ON_SURFACE_VARIANT = Color(0xFF8B949E)
        val SURFACE_CONTAINER = Color(0xFF21262D)
    }
}
