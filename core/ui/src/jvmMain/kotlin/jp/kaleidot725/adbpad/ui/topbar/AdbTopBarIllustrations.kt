package jp.kaleidot725.adbpad.ui.topbar

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.ui.theme.AdbPadThemeVariant

internal fun DrawScope.drawThemeTopBarIllustration(
    variant: AdbPadThemeVariant,
    cx: Float,
    cy: Float,
    primary: Color,
    secondary: Color,
) {
    when (variant) {
        AdbPadThemeVariant.LIGHT -> drawLightFountainStarIllustration(cx, cy, primary, secondary)
        AdbPadThemeVariant.DARK -> drawDarkMoonStarIllustration(cx, cy, primary, secondary)
        AdbPadThemeVariant.FOREST -> drawForestPineIllustration(cx, cy, primary, secondary)
        AdbPadThemeVariant.SAND -> drawSandDuneSunIllustration(cx, cy, primary, secondary)
        AdbPadThemeVariant.NIGHT_SEA -> drawNightSeaWaveIllustration(cx, cy, primary, secondary)
        AdbPadThemeVariant.SAKURA -> drawSakuraPetalIllustration(cx, cy, primary, secondary)
        AdbPadThemeVariant.MATCHA -> drawMatchaLeafIllustration(cx, cy, primary, secondary)
        AdbPadThemeVariant.SKY -> drawSkyCloudIllustration(cx, cy, primary, secondary)
        AdbPadThemeVariant.PAPER -> drawPaperBookIllustration(cx, cy, primary, secondary)
        AdbPadThemeVariant.LAVENDER -> drawLavenderSprigIllustration(cx, cy, primary, secondary)
        AdbPadThemeVariant.MIDNIGHT -> drawMidnightConstellationIllustration(cx, cy, primary, secondary)
        AdbPadThemeVariant.ESPRESSO -> drawEspressoCupIllustration(cx, cy, primary, secondary)
        AdbPadThemeVariant.SUNSET -> drawSunsetHorizonIllustration(cx, cy, primary, secondary)
        AdbPadThemeVariant.DRACULA -> drawDraculaBatMoonIllustration(cx, cy, primary, secondary)
        AdbPadThemeVariant.NORD -> drawNordSnowflakeIllustration(cx, cy, primary, secondary)
    }
}

private fun DrawScope.drawFourPointStar(
    cx: Float,
    cy: Float,
    outerR: Float,
    innerR: Float,
    color: Color,
) {
    val path =
        Path().apply {
            moveTo(cx, cy - outerR)
            quadraticTo(cx + innerR * 0.5f, cy - innerR * 0.5f, cx + outerR, cy)
            quadraticTo(cx + innerR * 0.5f, cy + innerR * 0.5f, cx, cy + outerR)
            quadraticTo(cx - innerR * 0.5f, cy + innerR * 0.5f, cx - outerR, cy)
            quadraticTo(cx - innerR * 0.5f, cy - innerR * 0.5f, cx, cy - outerR)
            close()
        }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawLightFountainStarIllustration(
    cx: Float,
    cy: Float,
    primary: Color,
    secondary: Color,
) {
    val nib =
        Path().apply {
            moveTo(cx - 22.dp.toPx(), cy + 7.dp.toPx())
            lineTo(cx - 12.dp.toPx(), cy - 6.dp.toPx())
            lineTo(cx - 5.dp.toPx(), cy - 3.dp.toPx())
            lineTo(cx - 9.dp.toPx(), cy + 7.dp.toPx())
            close()
        }
    drawPath(
        path = nib,
        color = secondary,
        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawLine(
        color = secondary,
        start = Offset(cx - 15.dp.toPx(), cy + 7.dp.toPx()),
        end = Offset(cx - 11.dp.toPx(), cy + 1.dp.toPx()),
        strokeWidth = 1.1.dp.toPx(),
        cap = StrokeCap.Round,
    )
    drawCircle(color = primary, radius = 1.4.dp.toPx(), center = Offset(cx - 11.dp.toPx(), cy + 1.dp.toPx()))
    drawFourPointStar(cx = cx + 4.dp.toPx(), cy = cy - 1.dp.toPx(), outerR = 7.5.dp.toPx(), innerR = 2.4.dp.toPx(), color = primary)
    drawFourPointStar(cx = cx + 15.dp.toPx(), cy = cy - 6.dp.toPx(), outerR = 3.5.dp.toPx(), innerR = 1.2.dp.toPx(), color = secondary)
    drawCircle(color = primary.copy(alpha = 0.5f), radius = 1.2.dp.toPx(), center = Offset(cx + 14.dp.toPx(), cy + 5.dp.toPx()))
}

private fun DrawScope.drawDarkMoonStarIllustration(
    cx: Float,
    cy: Float,
    primary: Color,
    secondary: Color,
) {
    val moon =
        Path().apply {
            moveTo(cx - 12.dp.toPx(), cy - 8.dp.toPx())
            cubicTo(
                cx - 20.dp.toPx(),
                cy - 4.dp.toPx(),
                cx - 20.dp.toPx(),
                cy + 6.dp.toPx(),
                cx - 11.dp.toPx(),
                cy + 8.dp.toPx(),
            )
            cubicTo(
                cx - 15.dp.toPx(),
                cy + 4.dp.toPx(),
                cx - 15.dp.toPx(),
                cy - 4.dp.toPx(),
                cx - 12.dp.toPx(),
                cy - 8.dp.toPx(),
            )
            close()
        }
    drawPath(path = moon, color = secondary)
    drawFourPointStar(cx = cx + 3.dp.toPx(), cy = cy - 1.dp.toPx(), outerR = 8.dp.toPx(), innerR = 2.5.dp.toPx(), color = primary)
    drawFourPointStar(
        cx = cx + 15.dp.toPx(),
        cy = cy - 6.dp.toPx(),
        outerR = 3.6.dp.toPx(),
        innerR = 1.2.dp.toPx(),
        color = primary.copy(alpha = 0.7f),
    )
    drawCircle(color = secondary, radius = 1.3.dp.toPx(), center = Offset(cx - 4.dp.toPx(), cy + 6.dp.toPx()))
    drawCircle(color = primary.copy(alpha = 0.55f), radius = 1.1.dp.toPx(), center = Offset(cx + 13.dp.toPx(), cy + 5.dp.toPx()))
}

private fun DrawScope.drawForestPineIllustration(
    cx: Float,
    cy: Float,
    primary: Color,
    secondary: Color,
) {
    val baseY = size.height - 4.dp.toPx()
    val backTree =
        Path().apply {
            moveTo(cx - 16.dp.toPx(), baseY - 14.dp.toPx())
            lineTo(cx - 9.dp.toPx(), baseY)
            lineTo(cx - 23.dp.toPx(), baseY)
            close()
        }
    drawPath(path = backTree, color = secondary)
    val frontTree =
        Path().apply {
            moveTo(cx - 4.dp.toPx(), baseY - 19.dp.toPx())
            lineTo(cx + 4.dp.toPx(), baseY - 7.dp.toPx())
            lineTo(cx + 1.dp.toPx(), baseY - 7.dp.toPx())
            lineTo(cx + 6.dp.toPx(), baseY)
            lineTo(cx - 14.dp.toPx(), baseY)
            lineTo(cx - 9.dp.toPx(), baseY - 7.dp.toPx())
            lineTo(cx - 12.dp.toPx(), baseY - 7.dp.toPx())
            close()
        }
    drawPath(path = frontTree, color = primary.copy(alpha = 0.52f))
    drawFourPointStar(cx = cx + 12.dp.toPx(), cy = cy - 5.dp.toPx(), outerR = 5.5.dp.toPx(), innerR = 1.8.dp.toPx(), color = primary)
    drawCircle(color = secondary, radius = 1.3.dp.toPx(), center = Offset(cx + 19.dp.toPx(), cy + 1.dp.toPx()))
}

private fun DrawScope.drawSandDuneSunIllustration(
    cx: Float,
    cy: Float,
    primary: Color,
    secondary: Color,
) {
    val baseY = size.height - 2.dp.toPx()
    drawCircle(color = secondary, radius = 6.5.dp.toPx(), center = Offset(cx + 8.dp.toPx(), cy - 4.dp.toPx()))
    val backDune =
        Path().apply {
            moveTo(cx - 28.dp.toPx(), baseY)
            quadraticTo(cx - 12.dp.toPx(), baseY - 13.dp.toPx(), cx + 4.dp.toPx(), baseY)
            close()
        }
    drawPath(path = backDune, color = secondary)
    val frontDune =
        Path().apply {
            moveTo(cx - 12.dp.toPx(), baseY)
            quadraticTo(cx + 4.dp.toPx(), baseY - 11.dp.toPx(), cx + 22.dp.toPx(), baseY)
            close()
        }
    drawPath(path = frontDune, color = primary.copy(alpha = 0.52f))
    drawFourPointStar(cx = cx - 16.dp.toPx(), cy = cy - 6.dp.toPx(), outerR = 4.dp.toPx(), innerR = 1.4.dp.toPx(), color = primary)
}

private fun DrawScope.drawNightSeaWaveIllustration(
    cx: Float,
    cy: Float,
    primary: Color,
    secondary: Color,
) {
    val baseY = size.height - 2.dp.toPx()
    val backWave =
        Path().apply {
            moveTo(cx - 28.dp.toPx(), baseY)
            cubicTo(cx - 18.dp.toPx(), baseY - 9.dp.toPx(), cx - 6.dp.toPx(), baseY - 2.dp.toPx(), cx + 4.dp.toPx(), baseY - 8.dp.toPx())
            cubicTo(cx + 12.dp.toPx(), baseY - 12.dp.toPx(), cx + 18.dp.toPx(), baseY - 4.dp.toPx(), cx + 26.dp.toPx(), baseY)
            close()
        }
    drawPath(path = backWave, color = secondary)
    val frontWave =
        Path().apply {
            moveTo(cx - 22.dp.toPx(), baseY)
            cubicTo(cx - 10.dp.toPx(), baseY - 7.dp.toPx(), cx + 2.dp.toPx(), baseY - 1.dp.toPx(), cx + 14.dp.toPx(), baseY - 6.dp.toPx())
            lineTo(cx + 24.dp.toPx(), baseY)
            close()
        }
    drawPath(path = frontWave, color = primary.copy(alpha = 0.45f))
    drawFourPointStar(cx = cx + 6.dp.toPx(), cy = cy - 5.dp.toPx(), outerR = 6.dp.toPx(), innerR = 1.9.dp.toPx(), color = primary)
    drawCircle(color = secondary, radius = 1.2.dp.toPx(), center = Offset(cx - 10.dp.toPx(), cy - 7.dp.toPx()))
    drawCircle(color = primary.copy(alpha = 0.55f), radius = 1.0.dp.toPx(), center = Offset(cx + 17.dp.toPx(), cy - 6.dp.toPx()))
}

private fun DrawScope.drawSakuraPetalIllustration(
    cx: Float,
    cy: Float,
    primary: Color,
    secondary: Color,
) {
    fun drawPetal(
        px: Float,
        py: Float,
        rx: Float,
        ry: Float,
        color: Color,
    ) {
        val petal =
            Path().apply {
                moveTo(px, py - ry)
                quadraticTo(px + rx, py - ry * 0.3f, px + rx * 0.6f, py + ry * 0.7f)
                quadraticTo(px, py + ry, px - rx * 0.6f, py + ry * 0.7f)
                quadraticTo(px - rx, py - ry * 0.3f, px, py - ry)
                close()
            }
        drawPath(path = petal, color = color)
    }
    drawPetal(cx - 14.dp.toPx(), cy - 2.dp.toPx(), 4.5.dp.toPx(), 6.5.dp.toPx(), primary.copy(alpha = 0.55f))
    drawPetal(cx - 4.dp.toPx(), cy + 4.dp.toPx(), 3.8.dp.toPx(), 5.5.dp.toPx(), secondary)
    drawPetal(cx + 13.dp.toPx(), cy + 2.dp.toPx(), 3.2.dp.toPx(), 4.8.dp.toPx(), primary.copy(alpha = 0.42f))
    drawFourPointStar(cx = cx + 6.dp.toPx(), cy = cy - 5.dp.toPx(), outerR = 5.5.dp.toPx(), innerR = 1.8.dp.toPx(), color = primary)
}

private fun DrawScope.drawMatchaLeafIllustration(
    cx: Float,
    cy: Float,
    primary: Color,
    secondary: Color,
) {
    drawLine(
        color = primary.copy(alpha = 0.55f),
        start = Offset(cx - 8.dp.toPx(), cy + 8.dp.toPx()),
        end = Offset(cx - 8.dp.toPx(), cy - 3.dp.toPx()),
        strokeWidth = 1.4.dp.toPx(),
        cap = StrokeCap.Round,
    )
    val leftLeaf =
        Path().apply {
            moveTo(cx - 8.dp.toPx(), cy + 2.dp.toPx())
            quadraticTo(cx - 18.dp.toPx(), cy - 2.dp.toPx(), cx - 19.dp.toPx(), cy - 8.dp.toPx())
            quadraticTo(cx - 11.dp.toPx(), cy - 8.dp.toPx(), cx - 8.dp.toPx(), cy + 2.dp.toPx())
            close()
        }
    drawPath(path = leftLeaf, color = primary.copy(alpha = 0.55f))
    val rightLeaf =
        Path().apply {
            moveTo(cx - 8.dp.toPx(), cy)
            quadraticTo(cx + 1.dp.toPx(), cy - 2.dp.toPx(), cx + 3.dp.toPx(), cy - 9.dp.toPx())
            quadraticTo(cx - 5.dp.toPx(), cy - 9.dp.toPx(), cx - 8.dp.toPx(), cy)
            close()
        }
    drawPath(path = rightLeaf, color = secondary)
    drawFourPointStar(cx = cx + 11.dp.toPx(), cy = cy - 4.dp.toPx(), outerR = 5.5.dp.toPx(), innerR = 1.8.dp.toPx(), color = primary)
}

private fun DrawScope.drawSkyCloudIllustration(
    cx: Float,
    cy: Float,
    primary: Color,
    secondary: Color,
) {
    drawCircle(color = secondary, radius = 5.5.dp.toPx(), center = Offset(cx - 14.dp.toPx(), cy + 3.dp.toPx()))
    drawCircle(color = primary.copy(alpha = 0.42f), radius = 7.dp.toPx(), center = Offset(cx - 6.dp.toPx(), cy + 1.dp.toPx()))
    drawCircle(color = secondary, radius = 5.dp.toPx(), center = Offset(cx + 2.dp.toPx(), cy + 3.dp.toPx()))
    drawFourPointStar(cx = cx + 13.dp.toPx(), cy = cy - 4.dp.toPx(), outerR = 5.5.dp.toPx(), innerR = 1.8.dp.toPx(), color = primary)
    drawCircle(color = primary.copy(alpha = 0.45f), radius = 1.2.dp.toPx(), center = Offset(cx - 21.dp.toPx(), cy - 5.dp.toPx()))
}

private fun DrawScope.drawPaperBookIllustration(
    cx: Float,
    cy: Float,
    primary: Color,
    secondary: Color,
) {
    val leftPage =
        Path().apply {
            moveTo(cx - 6.dp.toPx(), cy + 6.dp.toPx())
            quadraticTo(cx - 13.dp.toPx(), cy + 3.dp.toPx(), cx - 19.dp.toPx(), cy + 5.dp.toPx())
            lineTo(cx - 19.dp.toPx(), cy - 5.dp.toPx())
            quadraticTo(cx - 13.dp.toPx(), cy - 7.dp.toPx(), cx - 6.dp.toPx(), cy - 4.dp.toPx())
            close()
        }
    val rightPage =
        Path().apply {
            moveTo(cx - 6.dp.toPx(), cy + 6.dp.toPx())
            quadraticTo(cx + 1.dp.toPx(), cy + 3.dp.toPx(), cx + 7.dp.toPx(), cy + 5.dp.toPx())
            lineTo(cx + 7.dp.toPx(), cy - 5.dp.toPx())
            quadraticTo(cx + 1.dp.toPx(), cy - 7.dp.toPx(), cx - 6.dp.toPx(), cy - 4.dp.toPx())
            close()
        }
    val stroke = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawPath(path = leftPage, color = primary.copy(alpha = 0.55f), style = stroke)
    drawPath(path = rightPage, color = secondary, style = stroke)
    drawFourPointStar(cx = cx + 15.dp.toPx(), cy = cy - 4.dp.toPx(), outerR = 5.2.dp.toPx(), innerR = 1.7.dp.toPx(), color = primary)
}

private fun DrawScope.drawLavenderSprigIllustration(
    cx: Float,
    cy: Float,
    primary: Color,
    secondary: Color,
) {
    drawLine(
        color = secondary,
        start = Offset(cx - 18.dp.toPx(), cy + 8.dp.toPx()),
        end = Offset(cx - 2.dp.toPx(), cy - 6.dp.toPx()),
        strokeWidth = 1.3.dp.toPx(),
        cap = StrokeCap.Round,
    )
    drawCircle(color = primary.copy(alpha = 0.65f), radius = 2.2.dp.toPx(), center = Offset(cx - 3.dp.toPx(), cy - 6.dp.toPx()))
    drawCircle(color = primary.copy(alpha = 0.55f), radius = 2.2.dp.toPx(), center = Offset(cx - 7.dp.toPx(), cy - 3.dp.toPx()))
    drawCircle(color = secondary, radius = 2.1.dp.toPx(), center = Offset(cx - 10.dp.toPx(), cy - 1.dp.toPx()))
    drawCircle(color = primary.copy(alpha = 0.50f), radius = 2.0.dp.toPx(), center = Offset(cx - 5.dp.toPx(), cy))
    drawCircle(color = secondary, radius = 1.9.dp.toPx(), center = Offset(cx - 13.dp.toPx(), cy + 2.dp.toPx()))
    drawFourPointStar(cx = cx + 10.dp.toPx(), cy = cy - 3.dp.toPx(), outerR = 5.8.dp.toPx(), innerR = 1.9.dp.toPx(), color = primary)
}

private fun DrawScope.drawMidnightConstellationIllustration(
    cx: Float,
    cy: Float,
    primary: Color,
    secondary: Color,
) {
    val p1 = Offset(cx - 20.dp.toPx(), cy + 4.dp.toPx())
    val p2 = Offset(cx - 10.dp.toPx(), cy - 4.dp.toPx())
    val p3 = Offset(cx + 3.dp.toPx(), cy - 1.dp.toPx())
    val p4 = Offset(cx + 15.dp.toPx(), cy - 6.dp.toPx())
    val lineColor = primary.copy(alpha = 0.30f)
    drawLine(color = lineColor, start = p1, end = p2, strokeWidth = 1.dp.toPx())
    drawLine(color = lineColor, start = p2, end = p3, strokeWidth = 1.dp.toPx())
    drawLine(color = lineColor, start = p3, end = p4, strokeWidth = 1.dp.toPx())
    drawCircle(color = primary, radius = 1.7.dp.toPx(), center = p1)
    drawCircle(color = secondary, radius = 2.0.dp.toPx(), center = p2)
    drawFourPointStar(cx = p3.x, cy = p3.y, outerR = 6.8.dp.toPx(), innerR = 2.2.dp.toPx(), color = secondary)
    drawFourPointStar(cx = p4.x, cy = p4.y, outerR = 3.6.dp.toPx(), innerR = 1.2.dp.toPx(), color = primary)
}

private fun DrawScope.drawEspressoCupIllustration(
    cx: Float,
    cy: Float,
    primary: Color,
    secondary: Color,
) {
    val cup =
        Path().apply {
            moveTo(cx - 16.dp.toPx(), cy - 1.dp.toPx())
            lineTo(cx - 4.dp.toPx(), cy - 1.dp.toPx())
            lineTo(cx - 6.dp.toPx(), cy + 7.dp.toPx())
            lineTo(cx - 14.dp.toPx(), cy + 7.dp.toPx())
            close()
        }
    drawPath(path = cup, color = primary.copy(alpha = 0.55f))
    drawLine(
        color = secondary,
        start = Offset(cx - 18.dp.toPx(), cy + 8.5.dp.toPx()),
        end = Offset(cx - 2.dp.toPx(), cy + 8.5.dp.toPx()),
        strokeWidth = 1.3.dp.toPx(),
        cap = StrokeCap.Round,
    )
    val steam =
        Path().apply {
            moveTo(cx - 12.dp.toPx(), cy - 3.dp.toPx())
            quadraticTo(cx - 14.dp.toPx(), cy - 6.dp.toPx(), cx - 11.dp.toPx(), cy - 9.dp.toPx())
            moveTo(cx - 8.dp.toPx(), cy - 3.dp.toPx())
            quadraticTo(cx - 6.dp.toPx(), cy - 6.dp.toPx(), cx - 9.dp.toPx(), cy - 9.dp.toPx())
        }
    drawPath(path = steam, color = secondary, style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round))
    drawFourPointStar(cx = cx + 10.dp.toPx(), cy = cy - 2.dp.toPx(), outerR = 5.5.dp.toPx(), innerR = 1.8.dp.toPx(), color = primary)
}

private fun DrawScope.drawSunsetHorizonIllustration(
    cx: Float,
    cy: Float,
    primary: Color,
    secondary: Color,
) {
    val horizonY = cy + 5.dp.toPx()
    drawCircle(color = primary.copy(alpha = 0.55f), radius = 7.dp.toPx(), center = Offset(cx - 6.dp.toPx(), horizonY))
    drawLine(
        color = secondary,
        start = Offset(cx - 22.dp.toPx(), horizonY),
        end = Offset(cx + 12.dp.toPx(), horizonY),
        strokeWidth = 1.3.dp.toPx(),
        cap = StrokeCap.Round,
    )
    drawLine(
        color = primary.copy(alpha = 0.35f),
        start = Offset(cx - 14.dp.toPx(), horizonY + 3.dp.toPx()),
        end = Offset(cx + 4.dp.toPx(), horizonY + 3.dp.toPx()),
        strokeWidth = 1.1.dp.toPx(),
        cap = StrokeCap.Round,
    )
    drawFourPointStar(cx = cx + 13.dp.toPx(), cy = cy - 5.dp.toPx(), outerR = 5.2.dp.toPx(), innerR = 1.7.dp.toPx(), color = primary)
}

private fun DrawScope.drawDraculaBatMoonIllustration(
    cx: Float,
    cy: Float,
    primary: Color,
    secondary: Color,
) {
    val bat =
        Path().apply {
            moveTo(cx - 20.dp.toPx(), cy - 2.dp.toPx())
            quadraticTo(cx - 14.dp.toPx(), cy - 7.dp.toPx(), cx - 10.dp.toPx(), cy - 1.dp.toPx())
            lineTo(cx - 8.dp.toPx(), cy - 3.dp.toPx())
            lineTo(cx - 6.dp.toPx(), cy - 1.dp.toPx())
            quadraticTo(cx - 2.dp.toPx(), cy - 7.dp.toPx(), cx + 4.dp.toPx(), cy - 2.dp.toPx())
            quadraticTo(cx - 2.dp.toPx(), cy + 2.dp.toPx(), cx - 8.dp.toPx(), cy + 3.dp.toPx())
            quadraticTo(cx - 14.dp.toPx(), cy + 2.dp.toPx(), cx - 20.dp.toPx(), cy - 2.dp.toPx())
            close()
        }
    drawPath(path = bat, color = primary.copy(alpha = 0.58f))
    drawFourPointStar(cx = cx + 12.dp.toPx(), cy = cy - 4.dp.toPx(), outerR = 5.6.dp.toPx(), innerR = 1.8.dp.toPx(), color = secondary)
    drawCircle(color = primary.copy(alpha = 0.55f), radius = 1.2.dp.toPx(), center = Offset(cx + 18.dp.toPx(), cy + 4.dp.toPx()))
}

private fun DrawScope.drawNordSnowflakeIllustration(
    cx: Float,
    cy: Float,
    primary: Color,
    secondary: Color,
) {
    val scx = cx - 8.dp.toPx()
    val scy = cy
    val r = 7.dp.toPx()
    val dx = r * 0.866f
    val dy = r * 0.5f
    val strokeW = 1.3.dp.toPx()
    drawLine(
        color = primary.copy(alpha = 0.65f),
        start = Offset(scx, scy - r),
        end = Offset(scx, scy + r),
        strokeWidth = strokeW,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = primary.copy(alpha = 0.65f),
        start = Offset(scx - dx, scy - dy),
        end = Offset(scx + dx, scy + dy),
        strokeWidth = strokeW,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = primary.copy(alpha = 0.65f),
        start = Offset(scx - dx, scy + dy),
        end = Offset(scx + dx, scy - dy),
        strokeWidth = strokeW,
        cap = StrokeCap.Round,
    )
    drawCircle(color = secondary, radius = 1.8.dp.toPx(), center = Offset(scx, scy))
    drawFourPointStar(cx = cx + 11.dp.toPx(), cy = cy - 4.dp.toPx(), outerR = 5.4.dp.toPx(), innerR = 1.8.dp.toPx(), color = primary)
}
