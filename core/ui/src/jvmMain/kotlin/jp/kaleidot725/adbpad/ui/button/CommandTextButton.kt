package jp.kaleidot725.adbpad.ui.button

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.kaleidot725.adbpad.ui.modifier.clickableBackground
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme

@Composable
fun CommandTextButton(
    modifier: Modifier = Modifier,
    text: String,
    onClick: () -> Unit,
    padding: Dp = 0.dp,
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier =
            modifier
                .size(32.dp)
                .clip(shape)
                .clickableBackground(shape = shape, isDarker = true)
                .clickable { onClick() }
                .padding(padding),
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Preview
@Composable
private fun CommandTextButton_Preview() {
    AdbPadTheme {
        CommandTextButton(
            text = "100%",
            onClick = {},
        )
    }
}
