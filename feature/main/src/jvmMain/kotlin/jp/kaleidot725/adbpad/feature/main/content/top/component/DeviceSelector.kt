package jp.kaleidot725.adbpad.feature.main.content.top.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.Lucide
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.ui.modifier.clickableBackground
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor

@Composable
fun DeviceSelector(
    selectedDevice: Device?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isConnected = selectedDevice != null && selectedDevice.state == DeviceState.DEVICE
    val statusColor =
        if (isConnected) {
            UserColor.getStatusOnlineColor()
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        }
    val shape = RoundedCornerShape(6.dp)

    Box(modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .widthIn(min = 140.dp)
                    .heightIn(min = 26.dp)
                    .clip(shape)
                    .clickableBackground(shape = shape, isDarker = !UserColor.isLightTheme())
                    .clickable(onClick = onClick)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(8.dp)
                        .background(statusColor, CircleShape),
            )

            Text(
                text = selectedDevice?.displayName ?: LocalAppStrings.current.notFoundDevice,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color =
                    if (selectedDevice != null) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1.0f),
            )

            Icon(
                imageVector = Lucide.ChevronDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Preview
@Composable
private fun DeviceSelector_Preview() {
    AdbPadTheme {
        val sample = Device("DEVICE", "NAME", DeviceState.DEVICE)
        DeviceSelector(
            selectedDevice = sample,
            onClick = {},
        )
    }
}
