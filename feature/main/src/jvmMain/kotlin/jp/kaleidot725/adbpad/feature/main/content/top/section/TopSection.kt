package jp.kaleidot725.adbpad.feature.main.content.top.section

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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
import com.composables.icons.lucide.Circle
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Menu
import com.composables.icons.lucide.Power
import com.composables.icons.lucide.RefreshCcw
import com.composables.icons.lucide.ScreenShare
import com.composables.icons.lucide.Settings2
import com.composables.icons.lucide.Square
import com.composables.icons.lucide.Triangle
import jp.kaleidot725.adbpad.domain.model.command.DeviceControlCommand
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.feature.main.content.top.TopAction
import jp.kaleidot725.adbpad.feature.main.content.top.TopState
import jp.kaleidot725.adbpad.feature.main.content.top.component.DropDownDeviceMenu
import jp.kaleidot725.adbpad.ui.button.CommandIconButton
import jp.kaleidot725.adbpad.ui.modifier.clickableBackground
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TopSection(
    topState: TopState,
    onTopAction: (TopAction) -> Unit,
    onOpenDeviceSettings: (Device) -> Unit,
    onToggleNavigationRail: () -> Unit,
) {
    val pillShape = RoundedCornerShape(12.dp)
    val pillColor = UserColor.getGlassToolbarColor()
    val pillBorder = BorderStroke(1.dp, UserColor.getIslandBorderBrush())

    Box(
        modifier = Modifier.fillMaxWidth().height(52.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Left: Navigation Toggle + Device Selector & Actions Capsule
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = pillShape,
                    color = pillColor,
                    border = pillBorder,
                ) {
                    TopSectionIconButton(
                        tooltip = null,
                        icon = Lucide.Menu,
                        onClick = onToggleNavigationRail,
                    )
                }

                Surface(
                    shape = pillShape,
                    color = pillColor,
                    border = pillBorder,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    ) {
                        DropDownDeviceMenu(
                            devices = topState.devices,
                            selectedDevice = topState.selectedDevice,
                            onSelectDevice = { onTopAction(TopAction.SelectDevice(it)) },
                            modifier = Modifier.width(210.dp),
                        )

                        Box(
                            modifier =
                                Modifier
                                    .width(1.dp)
                                    .height(20.dp)
                                    .background(UserColor.getSplitterColor()),
                        )

                        TopSectionIconButton(
                            tooltip = LocalAppStrings.current.tooltipRefresh,
                            icon = Lucide.RefreshCcw,
                            onClick = { onTopAction(TopAction.Refresh) },
                            rotateOnPress = true,
                        )

                        TopSectionIconButton(
                            tooltip = LocalAppStrings.current.tooltipScrcpy,
                            icon = Lucide.ScreenShare,
                            onClick = { onTopAction(TopAction.LaunchScrcpy) },
                        )

                        TopSectionIconButton(
                            tooltip = LocalAppStrings.current.tooltipSetting,
                            icon = Lucide.Settings2,
                            onClick = {
                                topState.selectedDevice?.let { onOpenDeviceSettings(it) }
                            },
                            enabled = topState.selectedDevice != null,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Right: Device Control Commands Capsule
            Surface(
                shape = pillShape,
                color = pillColor,
                border = pillBorder,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                ) {
                    val enabled = topState.selectedDevice != null

                    CommandTooltip(text = LocalAppStrings.current.tooltipPower) {
                        CommandIconButton(
                            modifier = Modifier.wrapContentSize(),
                            image = Lucide.Power,
                            onClick = { onTopAction(TopAction.ExecuteCommand(DeviceControlCommand.Power)) },
                            padding = 2.dp,
                            enabled = enabled,
                        )
                    }

                    Box(
                        modifier =
                            Modifier
                                .width(1.dp)
                                .height(18.dp)
                                .background(UserColor.getSplitterColor()),
                    )

                    CommandTooltip(text = LocalAppStrings.current.tooltipVolumeUp) {
                        CommandIconButton(
                            modifier = Modifier.wrapContentSize(),
                            image = Icons.AutoMirrored.Filled.VolumeUp,
                            onClick = { onTopAction(TopAction.ExecuteCommand(DeviceControlCommand.VolumeUp)) },
                            padding = 0.dp,
                            enabled = enabled,
                        )
                    }

                    CommandTooltip(text = LocalAppStrings.current.tooltipVolumeDown) {
                        CommandIconButton(
                            modifier = Modifier.wrapContentSize(),
                            image = Icons.AutoMirrored.Filled.VolumeDown,
                            onClick = { onTopAction(TopAction.ExecuteCommand(DeviceControlCommand.VolumeDown)) },
                            padding = 0.dp,
                            enabled = enabled,
                        )
                    }

                    CommandTooltip(text = LocalAppStrings.current.tooltipVolumeMute) {
                        CommandIconButton(
                            modifier = Modifier.wrapContentSize(),
                            image = Icons.AutoMirrored.Filled.VolumeOff,
                            onClick = { onTopAction(TopAction.ExecuteCommand(DeviceControlCommand.VolumeMute)) },
                            padding = 0.dp,
                            enabled = enabled,
                        )
                    }

                    Box(
                        modifier =
                            Modifier
                                .width(1.dp)
                                .height(18.dp)
                                .background(UserColor.getSplitterColor()),
                    )

                    CommandTooltip(text = LocalAppStrings.current.tooltipBack) {
                        CommandIconButton(
                            modifier = Modifier.wrapContentSize(),
                            image = Lucide.Triangle,
                            degrees = -90f,
                            onClick = { onTopAction(TopAction.ExecuteCommand(DeviceControlCommand.Back)) },
                            padding = 2.dp,
                            enabled = enabled,
                        )
                    }

                    CommandTooltip(text = LocalAppStrings.current.tooltipHome) {
                        CommandIconButton(
                            modifier = Modifier.wrapContentSize(),
                            image = Lucide.Circle,
                            onClick = { onTopAction(TopAction.ExecuteCommand(DeviceControlCommand.Home)) },
                            padding = 2.dp,
                            enabled = enabled,
                        )
                    }

                    CommandTooltip(text = LocalAppStrings.current.tooltipRecents) {
                        CommandIconButton(
                            modifier = Modifier.wrapContentSize(),
                            image = Lucide.Square,
                            onClick = { onTopAction(TopAction.ExecuteCommand(DeviceControlCommand.Recents)) },
                            padding = 2.dp,
                            enabled = enabled,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun TopSectionIconButton(
    tooltip: String?,
    icon: ImageVector,
    onClick: () -> Unit,
    enabled: Boolean = true,
    rotateOnPress: Boolean = false,
) {
    val backgroundShape = remember { RoundedCornerShape(8.dp) }
    var isPressed by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (rotateOnPress && isPressed) -90f else 0f)

    val buttonContent =
        @Composable {
            Box(
                modifier =
                    Modifier
                        .size(36.dp)
                        .clip(backgroundShape)
                        .clickableBackground(isSelected = false, shape = backgroundShape)
                        .onPointerEvent(PointerEventType.Press) { if (rotateOnPress) isPressed = true }
                        .onPointerEvent(PointerEventType.Release) { if (rotateOnPress) isPressed = false }
                        .clickable(enabled = enabled) {
                            if (rotateOnPress) isPressed = false
                            onClick()
                        }.padding(8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = tooltip,
                    modifier = Modifier.size(17.dp).graphicsLayer(rotationZ = rotation),
                    tint =
                        if (enabled) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                        },
                )
            }
        }

    if (tooltip != null) {
        TooltipArea(
            delayMillis = 300,
            tooltip = {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = UserColor.getDropdownBackgroundColor(),
                    border = BorderStroke(1.dp, UserColor.getGlassBorderColor()),
                    shadowElevation = 6.dp,
                ) {
                    Text(
                        text = tooltip,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 5.dp, horizontal = 10.dp),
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
            buttonContent()
        }
    } else {
        buttonContent()
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CommandTooltip(
    text: String,
    tooltipPlacement: TooltipPlacement =
        TooltipPlacement.ComponentRect(
            anchor = Alignment.BottomCenter,
            alignment = Alignment.BottomCenter,
            offset = DpOffset(0.dp, 6.dp),
        ),
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    TooltipArea(
        delayMillis = 300,
        tooltip = {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = UserColor.getDropdownBackgroundColor(),
                border = BorderStroke(1.dp, UserColor.getGlassBorderColor()),
                shadowElevation = 6.dp,
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 5.dp, horizontal = 10.dp),
                )
            }
        },
        tooltipPlacement = tooltipPlacement,
        modifier = modifier,
        content = content,
    )
}

@Preview
@Composable
private fun TopSection_Preview() {
    AdbPadTheme {
        TopSection(
            topState =
                TopState(
                    selectedDevice = Device(serial = "test", name = "Test Device", state = DeviceState.DEVICE),
                ),
            onTopAction = {},
            onOpenDeviceSettings = {},
            onToggleNavigationRail = {},
        )
    }
}
