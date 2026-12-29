package jp.kaleidot725.adbpad.ui.modifier

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.ui.theme.UserColor

@Composable
fun Modifier.defaultBorder(): Modifier =
    this.border(
        shape = RoundedCornerShape(10.dp),
        color = UserColor.getGlassBorderColor(),
        width = 1.dp,
    )
