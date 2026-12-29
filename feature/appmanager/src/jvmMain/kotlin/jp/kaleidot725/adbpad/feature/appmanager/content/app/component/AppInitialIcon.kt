package jp.kaleidot725.adbpad.feature.appmanager.content.app.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.ui.indicator.RunningIndicator
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme

@Composable
fun AppInitialIcon(
    name: String,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val initial =
        remember(name) {
            name
                .trim()
                .firstOrNull()
                ?.toString()
                ?.uppercase() ?: "#"
        }

    Box(
        modifier =
            modifier
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        when {
            isLoading -> {
                RunningIndicator(color = MaterialTheme.colorScheme.onPrimaryContainer)
            }

            else -> {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                )
            }
        }
    }
}

@Preview
@Composable
private fun AppInitialIcon_Preview() {
    AdbPadTheme {
        AppInitialIcon(name = "AdbPad")
    }
}
