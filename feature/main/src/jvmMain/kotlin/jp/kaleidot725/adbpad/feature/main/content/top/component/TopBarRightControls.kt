package jp.kaleidot725.adbpad.feature.main.content.top.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.TooltipArea
import androidx.compose.foundation.TooltipPlacement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Settings
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.feature.main.content.top.TopAction
import jp.kaleidot725.adbpad.feature.main.content.top.TopState
import jp.kaleidot725.adbpad.ui.modifier.clickableBackground
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor

@Composable
fun TopBarRightControls(
    topState: TopState,
    onTopAction: (TopAction) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        TitleBarCommandButton(
            tooltip = strings.tooltipSetting,
            icon = Lucide.Settings,
            enabled = true,
            onClick = onOpenSettings,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TitleBarCommandButton(
    tooltip: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    degrees: Float = 0f,
) {
    val shape = remember { RoundedCornerShape(6.dp) }
    TooltipArea(
        delayMillis = 300,
        tooltip = {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = UserColor.getDropdownBackgroundColor(),
                border = BorderStroke(1.dp, UserColor.getGlassBorderColor()),
                shadowElevation = 4.dp,
            ) {
                Text(
                    text = tooltip,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp),
                )
            }
        },
        tooltipPlacement =
            TooltipPlacement.ComponentRect(
                anchor = Alignment.BottomCenter,
                alignment = Alignment.BottomCenter,
                offset = DpOffset(0.dp, 6.dp),
            ),
    ) {
        Box(
            modifier =
                Modifier
                    .size(26.dp)
                    .clip(shape)
                    .clickableBackground(isSelected = false, shape = shape)
                    .clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint =
                    if (enabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                    },
                modifier = Modifier.size(14.dp).rotate(degrees),
            )
        }
    }
}

@Preview
@Composable
private fun TopBarRightControls_Preview() {
    AdbPadTheme {
        TopBarRightControls(
            topState =
                TopState(
                    selectedDevice = Device(serial = "emulator-5554", name = "Pixel 8", state = DeviceState.DEVICE),
                ),
            onTopAction = {},
            onOpenSettings = {},
        )
    }
}
