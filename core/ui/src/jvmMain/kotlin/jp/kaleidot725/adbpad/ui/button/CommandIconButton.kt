package jp.kaleidot725.adbpad.ui.button

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Power
import jp.kaleidot725.adbpad.ui.modifier.clickableBackground
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme

@Composable
fun CommandIconButton(
    modifier: Modifier = Modifier,
    image: ImageVector,
    onClick: () -> Unit,
    degrees: Float = 0f,
    padding: Dp = 0.dp,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier =
            modifier
                .size(32.dp)
                .clip(shape)
                .clickableBackground(shape = shape, isDarker = true)
                .clickable(enabled = enabled, onClick = onClick)
                .padding(5.dp + padding),
    ) {
        Icon(
            imageVector = image,
            tint =
                if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                },
            contentDescription = null,
            modifier = Modifier.align(Alignment.Center).rotate(degrees),
        )
    }
}

@Preview
@Composable
private fun CommandIconButton_Preview() {
    AdbPadTheme {
        CommandIconButton(
            image = Lucide.Power,
            onClick = {},
            enabled = true,
        )
    }
}
