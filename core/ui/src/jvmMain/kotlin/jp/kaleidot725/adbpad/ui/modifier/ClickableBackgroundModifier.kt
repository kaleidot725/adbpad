package jp.kaleidot725.adbpad.ui.modifier

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.ui.theme.UserColor

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun Modifier.clickableBackground(
    isSelected: Boolean = false,
    selectedColor: Color = UserColor.getContentBackgroundColor(),
    shape: Shape = RectangleShape,
    isDarker: Boolean = false,
): Modifier {
    var isMouseOver by remember { mutableStateOf(false) }
    val isLight = UserColor.isLightTheme()
    val targetBackground =
        when {
            isSelected -> selectedColor
            isMouseOver ->
                if (isDarker) {
                    if (isLight) Color(0xFF0F172A).copy(alpha = 0.07f) else Color.White.copy(alpha = 0.10f)
                } else {
                    if (isLight) Color(0xFF0F172A).copy(alpha = 0.05f) else Color.White.copy(alpha = 0.07f)
                }
            else -> Color.Transparent
        }
    val animatedBackground by animateColorAsState(targetBackground)
    val selectedBorderColor = if (isSelected) UserColor.getGlassSelectedBorderColor() else Color.Transparent

    return this
        .background(color = animatedBackground, shape = shape)
        .then(
            if (isSelected && shape != RectangleShape) {
                Modifier.border(width = 1.dp, color = selectedBorderColor, shape = shape)
            } else {
                Modifier
            },
        ).onPointerEvent(PointerEventType.Enter) { isMouseOver = true }
        .onPointerEvent(PointerEventType.Exit) { isMouseOver = false }
}
