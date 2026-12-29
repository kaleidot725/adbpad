package jp.kaleidot725.adbpad.feature.main.content.top.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor

@Composable
fun DropDownDeviceMenu(
    devices: List<Device>,
    selectedDevice: Device?,
    onSelectDevice: (Device) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    var dropDownWidth by remember { mutableStateOf(0) }
    val menuShape = RoundedCornerShape(10.dp)

    Box(modifier) {
        DeviceSelector(
            selectedDevice = selectedDevice,
            onClick = { if (!expanded && devices.isNotEmpty()) expanded = true },
            modifier =
                Modifier
                    .wrapContentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .onSizeChanged { dropDownWidth = it.width },
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier =
                Modifier
                    .widthIn(min = with(LocalDensity.current) { dropDownWidth.toDp() })
                    .background(
                        color = UserColor.getDropdownBackgroundColor(),
                        shape = menuShape,
                    ).border(
                        width = 1.dp,
                        color = UserColor.getGlassBorderColor(),
                        shape = menuShape,
                    ),
        ) {
            devices.forEach { device ->
                val isSelected = device.serial == selectedDevice?.serial
                val dotColor =
                    if (device.state == DeviceState.DEVICE) {
                        UserColor.getStatusOnlineColor()
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                    }
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 4.dp),
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(7.dp)
                                        .background(dotColor, CircleShape),
                            )
                            Text(
                                text = device.displayName,
                                color = MaterialTheme.colorScheme.onSurface,
                                style =
                                    if (isSelected) {
                                        MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                                    } else {
                                        MaterialTheme.typography.bodySmall
                                    },
                                modifier = Modifier.weight(1f),
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Lucide.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    },
                    onClick = {
                        onSelectDevice(device)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Preview
@Composable
private fun DropDownDeviceMenu_Preview() {
    AdbPadTheme {
        val sample = Device("DEVICE", "NAME", DeviceState.DEVICE)
        DropDownDeviceMenu(
            devices = listOf(sample),
            selectedDevice = sample,
            onSelectDevice = {},
        )
    }
}
