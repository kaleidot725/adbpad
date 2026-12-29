package jp.kaleidot725.adbpad.ui.topbar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.AdbPadThemeVariant
import jp.kaleidot725.adbpad.ui.theme.paletteFor
import kotlin.math.abs

@Composable
fun AdbTopBarBackdrop(
    variant: AdbPadThemeVariant,
    modifier: Modifier = Modifier,
    rightIllustrationInsetDp: Float = 74f,
) {
    Box(modifier = modifier.fillMaxSize().adbTopBarBackdrop(variant, rightIllustrationInsetDp))
}

fun Modifier.adbTopBarBackdrop(
    variant: AdbPadThemeVariant,
    rightIllustrationInsetDp: Float = 74f,
): Modifier {
    val palette = paletteFor(variant)
    val dotColor =
        when (variant) {
            AdbPadThemeVariant.LIGHT, AdbPadThemeVariant.DARK, AdbPadThemeVariant.PAPER -> palette.fgMuted.copy(alpha = 0.08f)
            else -> palette.accentFg.copy(alpha = 0.09f)
        }
    val primaryIllustColor =
        if (variant.isDark) {
            palette.accentFg.copy(alpha = 0.60f)
        } else {
            palette.accentFg.copy(alpha = 0.54f)
        }
    val secondaryIllustColor =
        when (variant) {
            AdbPadThemeVariant.LIGHT, AdbPadThemeVariant.SKY -> palette.fgMuted.copy(alpha = 0.28f)
            AdbPadThemeVariant.FOREST, AdbPadThemeVariant.NIGHT_SEA, AdbPadThemeVariant.MATCHA, AdbPadThemeVariant.DRACULA ->
                palette.successFg.copy(alpha = 0.36f)
            AdbPadThemeVariant.SAND, AdbPadThemeVariant.PAPER, AdbPadThemeVariant.MIDNIGHT, AdbPadThemeVariant.ESPRESSO ->
                palette.attentionFg.copy(alpha = 0.38f)
            else -> palette.doneFg.copy(alpha = 0.38f)
        }

    return drawBehind {
        drawRect(color = palette.canvasSubtle)
        val spacing = 11.dp.toPx()
        val dotRadius = 0.85.dp.toPx()
        val centerX = size.width * 0.5f

        var row = 0
        var y = spacing * 0.5f
        while (y < size.height) {
            val offsetX = if (row % 2 == 1) spacing * 0.5f else 0f
            var x = offsetX + spacing * 0.5f
            while (x < size.width) {
                val distFromCenter = abs(x - centerX)
                val centerFade = ((distFromCenter - 80.dp.toPx()) / 90.dp.toPx()).coerceIn(0.15f, 1f)
                drawCircle(
                    color = dotColor.copy(alpha = dotColor.alpha * centerFade),
                    radius = dotRadius,
                    center = Offset(x, y),
                )
                x += spacing
            }
            y += spacing
            row++
        }

        val illustCenterX = (size.width - rightIllustrationInsetDp.dp.toPx()).coerceAtLeast(size.width * 0.7f)
        val illustCenterY = size.height * 0.5f
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(primaryIllustColor.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(illustCenterX, illustCenterY),
                    radius = 44.dp.toPx(),
                ),
            radius = 44.dp.toPx(),
            center = Offset(illustCenterX, illustCenterY),
        )

        drawThemeTopBarIllustration(
            variant = variant,
            cx = illustCenterX,
            cy = illustCenterY,
            primary = primaryIllustColor,
            secondary = secondaryIllustColor,
        )
    }
}

@Preview
@Composable
private fun AdbTopBarBackdrop_Preview() {
    AdbPadTheme {
        Box(modifier = Modifier.fillMaxWidth().height(36.dp)) {
            AdbTopBarBackdrop(variant = AdbPadThemeVariant.FOREST)
        }
    }
}
