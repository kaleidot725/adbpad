package jp.kaleidot725.adbpad.feature.mirror.content.mirror.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Monitor
import com.composables.icons.lucide.Smartphone
import com.composables.icons.lucide.X
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorSessionState
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorStream
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorStreamTarget
import jp.kaleidot725.adbpad.domain.model.scrcpy.ScrcpyNewDisplayProfile
import jp.kaleidot725.adbpad.ui.modifier.clickableBackground
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor

@Composable
fun MirrorTabBar(
    streams: List<MirrorStream>,
    activeStreamId: String?,
    onSelectStream: (String) -> Unit,
    onCloseStream: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        streams.forEach { stream ->
            val selected = stream.id == activeStreamId
            MirrorTabItem(
                stream = stream,
                selected = selected,
                onSelect = { onSelectStream(stream.id) },
                onClose = { onCloseStream(stream.id) },
            )
        }
    }
}

@Composable
private fun MirrorTabItem(
    stream: MirrorStream,
    selected: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    val statusColor =
        when (stream.sessionState) {
            is MirrorSessionState.Streaming -> UserColor.getStatusOnlineColor()
            is MirrorSessionState.Connecting -> MaterialTheme.colorScheme.primary
            is MirrorSessionState.Error -> MaterialTheme.colorScheme.error
            MirrorSessionState.Idle -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        }
    val icon =
        when (stream.target) {
            MirrorStreamTarget.DeviceDisplay -> Lucide.Smartphone
            is MirrorStreamTarget.VirtualDisplay -> Lucide.Monitor
        }

    Surface(
        shape = shape,
        color =
            if (selected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
            } else {
                Color.Transparent
            },
        border =
            BorderStroke(
                width = 1.dp,
                color =
                    if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                    } else {
                        UserColor.getSplitterColor()
                    },
            ),
        modifier =
            Modifier
                .height(28.dp)
                .clip(shape)
                .clickableBackground(shape = shape)
                .clickable(onClick = onSelect),
    ) {
        Row(
            modifier = Modifier.padding(start = 8.dp, end = if (stream.isClosable) 4.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(6.dp)
                        .background(statusColor, CircleShape),
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint =
                    if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = stream.deviceName,
                style =
                    MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                color =
                    if (selected) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 120.dp),
            )
            if (stream.isClosable) {
                val closeShape = RoundedCornerShape(4.dp)
                Box(
                    modifier =
                        Modifier
                            .size(18.dp)
                            .clip(closeShape)
                            .clickableBackground(shape = closeShape)
                            .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Lucide.X,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(11.dp),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun MirrorTabBar_Preview() {
    AdbPadTheme {
        val device = Device("emulator-5554", "Pixel 9a", DeviceState.DEVICE)
        val profile =
            ScrcpyNewDisplayProfile(
                id = "tablet",
                displayName = "Tablet",
                width = 1600,
                height = 2560,
                densityDpi = 320,
                refreshRateHz = 60,
            )
        MirrorTabBar(
            streams =
                listOf(
                    MirrorStream(
                        id = "device-main",
                        deviceName = "Pixel 9a",
                        device = device,
                        target = MirrorStreamTarget.DeviceDisplay,
                        sessionState = MirrorSessionState.Streaming(device.serial, "Pixel 9a", 1080, 2400),
                    ),
                    MirrorStream(
                        id = "virtual-tablet",
                        deviceName = "Tablet",
                        device = device,
                        target = MirrorStreamTarget.VirtualDisplay(profile),
                        sessionState = MirrorSessionState.Connecting(device.serial),
                    ),
                ),
            activeStreamId = "virtual-tablet",
            onSelectStream = {},
            onCloseStream = {},
        )
    }
}
