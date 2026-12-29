package jp.kaleidot725.adbpad.feature.command.content.command.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.ui.indicator.RunningIndicator
import jp.kaleidot725.adbpad.ui.modifier.clickableBackground
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor

@Composable
fun CommandItemCard(
    title: String,
    detail: String,
    isRunning: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    canExecute: Boolean,
    onExecute: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(12.dp)
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
        border =
            BorderStroke(
                width = 1.dp,
                color = if (isRunning) UserColor.getGlassSelectedBorderColor() else UserColor.getGlassBorderColor(),
            ),
        shape = cardShape,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickableBackground(isSelected = isRunning, shape = cardShape)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isRunning) FontWeight.SemiBold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(24.dp),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isFavorite) Color(0xFFFF4081) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.weight(1f, fill = true))

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                Button(
                    onClick = onExecute,
                    enabled = canExecute,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Box(
                        modifier = Modifier.width(60.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isRunning) {
                            RunningIndicator(modifier = Modifier.size(16.dp))
                        } else {
                            Text(
                                text = LocalAppStrings.current.execute,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun CommandItemCard_Preview() {
    AdbPadTheme {
        CommandItemCard(
            title = "ダークテーマON",
            detail = "端末のダークテーマ設定をONにします",
            isRunning = true,
            isFavorite = true,
            onToggleFavorite = {},
            canExecute = true,
            onExecute = {},
            modifier = Modifier.height(200.dp).wrapContentWidth().padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun CommandItemCard_Preview_2() {
    AdbPadTheme {
        CommandItemCard(
            title = "ダークテーマON",
            detail = "端末のダークテーマ設定をONにします",
            isRunning = false,
            isFavorite = false,
            onToggleFavorite = {},
            canExecute = true,
            onExecute = {},
            modifier = Modifier.height(200.dp).wrapContentWidth().padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun CommandItemCard_Preview_3() {
    AdbPadTheme {
        CommandItemCard(
            title = "ダークテーマON",
            detail = "端末のダークテーマ設定をONにします",
            isRunning = false,
            isFavorite = false,
            onToggleFavorite = {},
            canExecute = false,
            onExecute = {},
            modifier = Modifier.height(200.dp).wrapContentWidth().padding(16.dp),
        )
    }
}
