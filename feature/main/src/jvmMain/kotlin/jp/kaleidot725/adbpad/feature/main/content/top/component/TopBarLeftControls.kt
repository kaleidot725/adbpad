package jp.kaleidot725.adbpad.feature.main.content.top.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.TooltipArea
import androidx.compose.foundation.TooltipPlacement
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.RefreshCcw
import com.composables.icons.lucide.Settings2
import com.composables.icons.lucide.Smartphone
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.feature.main.content.top.TopAction
import jp.kaleidot725.adbpad.feature.main.content.top.TopState
import jp.kaleidot725.adbpad.ui.modifier.clickableBackground
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor

@Composable
fun TopBarLeftControls(
    topState: TopState,
    onTopAction: (TopAction) -> Unit,
    onOpenDeviceSettings: (Device) -> Unit,
    isMirrorPaneVisible: Boolean = false,
    onToggleMirrorPane: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        DropDownDeviceMenu(
            devices = topState.devices,
            selectedDevice = topState.selectedDevice,
            onSelectDevice = { onTopAction(TopAction.SelectDevice(it)) },
            modifier = Modifier.width(176.dp),
        )

        Box(
            modifier =
                Modifier
                    .width(1.dp)
                    .height(16.dp)
                    .background(UserColor.getSplitterColor()),
        )

        TitleBarCompactIconButton(
            tooltip = strings.tooltipRefresh,
            icon = Lucide.RefreshCcw,
            onClick = { onTopAction(TopAction.Refresh) },
            rotateOnPress = true,
        )

        TitleBarCompactIconButton(
            tooltip = strings.mirrorToggleTooltip,
            icon = Lucide.Smartphone,
            onClick = onToggleMirrorPane,
            isSelected = isMirrorPaneVisible,
        )

        TitleBarCompactIconButton(
            tooltip = strings.tooltipSetting,
            icon = Lucide.Settings2,
            onClick = {
                topState.selectedDevice?.let(onOpenDeviceSettings)
            },
            enabled = topState.selectedDevice != null,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun TitleBarCompactIconButton(
    tooltip: String?,
    icon: ImageVector,
    onClick: () -> Unit,
    enabled: Boolean = true,
    isSelected: Boolean = false,
    rotateOnPress: Boolean = false,
) {
    val shape = remember { RoundedCornerShape(6.dp) }
    var isPressed by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (rotateOnPress && isPressed) -90f else 0f)

    val button =
        @Composable {
            Box(
                modifier =
                    Modifier
                        .size(26.dp)
                        .clip(shape)
                        .clickableBackground(isSelected = isSelected, shape = shape)
                        .onPointerEvent(PointerEventType.Press) { if (rotateOnPress) isPressed = true }
                        .onPointerEvent(PointerEventType.Release) { if (rotateOnPress) isPressed = false }
                        .clickable(enabled = enabled) {
                            if (rotateOnPress) isPressed = false
                            onClick()
                        },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp).graphicsLayer(rotationZ = rotation),
                    tint =
                        when {
                            !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.32f)
                            isSelected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                )
            }
        }

    if (tooltip != null) {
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
            button()
        }
    } else {
        button()
    }
}

@Preview
@Composable
private fun TopBarLeftControls_Preview() {
    AdbPadTheme {
        TopBarLeftControls(
            topState =
                TopState(
                    selectedDevice = Device(serial = "emulator-5554", name = "Pixel 8", state = DeviceState.DEVICE),
                ),
            onTopAction = {},
            onOpenDeviceSettings = {},
        )
    }
}
