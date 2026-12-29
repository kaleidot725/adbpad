package jp.kaleidot725.adbpad.feature.mirror.content.mirror.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.TooltipArea
import androidx.compose.foundation.TooltipPlacement
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Circle
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Power
import com.composables.icons.lucide.Square
import com.composables.icons.lucide.Triangle
import com.composables.icons.lucide.Volume1
import com.composables.icons.lucide.Volume2
import com.composables.icons.lucide.VolumeX
import jp.kaleidot725.adbpad.ui.modifier.clickableBackground
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor

private const val KEYCODE_HOME = 3
private const val KEYCODE_BACK = 4
private const val KEYCODE_VOLUME_UP = 24
private const val KEYCODE_VOLUME_DOWN = 25
private const val KEYCODE_POWER = 26
private const val KEYCODE_VOLUME_MUTE = 164
private const val KEYCODE_APP_SWITCH = 187

@Composable
fun MirrorControlRail(
    enabled: Boolean,
    onSendKeyTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Column(
        modifier =
            modifier
                .fillMaxHeight()
                .width(42.dp)
                .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        MirrorNavButton(
            tooltip = strings.tooltipPower,
            icon = Lucide.Power,
            enabled = enabled,
            onClick = { onSendKeyTap(KEYCODE_POWER) },
        )

        MirrorRailDivider()

        MirrorNavButton(
            tooltip = strings.tooltipVolumeUp,
            icon = Lucide.Volume2,
            enabled = enabled,
            onClick = { onSendKeyTap(KEYCODE_VOLUME_UP) },
        )
        MirrorNavButton(
            tooltip = strings.tooltipVolumeDown,
            icon = Lucide.Volume1,
            enabled = enabled,
            onClick = { onSendKeyTap(KEYCODE_VOLUME_DOWN) },
        )
        MirrorNavButton(
            tooltip = strings.tooltipVolumeMute,
            icon = Lucide.VolumeX,
            enabled = enabled,
            onClick = { onSendKeyTap(KEYCODE_VOLUME_MUTE) },
        )

        MirrorRailDivider()

        MirrorNavButton(
            tooltip = strings.tooltipBack,
            icon = Lucide.Triangle,
            degrees = -90f,
            enabled = enabled,
            onClick = { onSendKeyTap(KEYCODE_BACK) },
        )
        MirrorNavButton(
            tooltip = strings.tooltipHome,
            icon = Lucide.Circle,
            enabled = enabled,
            onClick = { onSendKeyTap(KEYCODE_HOME) },
        )
        MirrorNavButton(
            tooltip = strings.tooltipRecents,
            icon = Lucide.Square,
            enabled = enabled,
            onClick = { onSendKeyTap(KEYCODE_APP_SWITCH) },
        )
    }
}

@Composable
private fun MirrorRailDivider() {
    Box(
        modifier =
            Modifier
                .padding(vertical = 4.dp)
                .width(18.dp)
                .height(1.dp)
                .background(UserColor.getSplitterColor()),
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MirrorNavButton(
    tooltip: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    degrees: Float = 0f,
) {
    val shape = remember { RoundedCornerShape(8.dp) }
    TooltipArea(
        delayMillis = 300,
        tooltipPlacement = TooltipPlacement.ComponentRect(offset = DpOffset((-8).dp, 0.dp)),
        tooltip = {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                border = BorderStroke(1.dp, UserColor.getSplitterColor()),
                shadowElevation = 4.dp,
            ) {
                Text(
                    text = tooltip,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        },
    ) {
        Box(
            modifier =
                Modifier
                    .size(30.dp)
                    .clip(shape)
                    .clickableBackground(shape = shape)
                    .clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tooltip,
                tint =
                    if (enabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                    },
                modifier = Modifier.size(15.dp).rotate(degrees),
            )
        }
    }
}

@Preview
@Composable
private fun MirrorControlRail_Preview() {
    AdbPadTheme {
        MirrorControlRail(
            enabled = true,
            onSendKeyTap = {},
            modifier = Modifier.height(320.dp),
        )
    }
}
