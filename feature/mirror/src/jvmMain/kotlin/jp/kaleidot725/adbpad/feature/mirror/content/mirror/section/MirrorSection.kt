package jp.kaleidot725.adbpad.feature.mirror.content.mirror.section

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.Smartphone
import com.composables.icons.lucide.X
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorSessionState
import jp.kaleidot725.adbpad.feature.mirror.content.mirror.MirrorAction
import jp.kaleidot725.adbpad.feature.mirror.content.mirror.MirrorState
import jp.kaleidot725.adbpad.feature.mirror.content.mirror.component.MirrorCanvas
import jp.kaleidot725.adbpad.feature.mirror.content.mirror.component.MirrorControlRail
import jp.kaleidot725.adbpad.feature.mirror.content.mirror.component.MirrorTabBar
import jp.kaleidot725.adbpad.ui.layout.cursorForHorizontalResize
import jp.kaleidot725.adbpad.ui.modifier.clickableBackground
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor
import java.awt.MouseInfo

@Composable
fun MirrorSection(
    state: MirrorState,
    onAction: (MirrorAction) -> Unit,
    onClose: () -> Unit,
    paneWidth: Dp = 380.dp,
    onResizeDelta: (Dp) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val islandShape = RoundedCornerShape(14.dp)
    val isStreaming = state.sessionState is MirrorSessionState.Streaming
    val activeStream = state.activeStream

    Row(
        modifier =
            modifier
                .fillMaxHeight()
                .padding(end = 10.dp, top = 10.dp, bottom = 10.dp),
    ) {
        MirrorResizeHandle(onDragDelta = onResizeDelta)

        Surface(
            shape = islandShape,
            color = UserColor.getIslandColor(),
            border = BorderStroke(1.dp, UserColor.getIslandBorderBrush()),
            modifier = Modifier.width(paneWidth).fillMaxHeight(),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val statusColor =
                        when (state.sessionState) {
                            is MirrorSessionState.Streaming -> UserColor.getStatusOnlineColor()
                            is MirrorSessionState.Error -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        }
                    Box(
                        modifier =
                            Modifier
                                .size(8.dp)
                                .background(statusColor, CircleShape),
                    )
                    Text(
                        text =
                            when (val session = state.sessionState) {
                                is MirrorSessionState.Streaming -> {
                                    val title = activeStream?.deviceName ?: session.deviceName
                                    if (session.width > 0 && session.height > 0) {
                                        "$title (${session.width}×${session.height})"
                                    } else {
                                        title
                                    }
                                }
                                else -> activeStream?.deviceName ?: state.selectedDevice?.displayName ?: strings.mirrorTitle
                            },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (state.selectedDevice != null || activeStream != null) {
                        MirrorHeaderIconButton(
                            icon = Lucide.RefreshCw,
                            onClick = { onAction(MirrorAction.Connect) },
                        )
                    }
                    MirrorHeaderIconButton(
                        icon = Lucide.X,
                        onClick = onClose,
                    )
                }

                HorizontalDivider(color = UserColor.getSplitterColor())

                if (state.streams.size > 1 || state.streams.any { it.isClosable }) {
                    MirrorTabBar(
                        streams = state.streams,
                        activeStreamId = activeStream?.id,
                        onSelectStream = { onAction(MirrorAction.SelectStream(it)) },
                        onCloseStream = { onAction(MirrorAction.CloseStream(it)) },
                    )
                    HorizontalDivider(color = UserColor.getSplitterColor())
                }

                Row(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        when (val session = state.sessionState) {
                            is MirrorSessionState.Streaming -> {
                                val frame = state.latestFrame
                                if (frame != null) {
                                    MirrorCanvas(
                                        frame = frame,
                                        onTouch = { action, x, y, w, h ->
                                            onAction(MirrorAction.Touch(action, x, y, w, h))
                                        },
                                        onScroll = { x, y, w, h, hScroll, vScroll ->
                                            onAction(MirrorAction.Scroll(x, y, w, h, hScroll, vScroll))
                                        },
                                        onKeyPress = { keyCode, isDown ->
                                            onAction(MirrorAction.KeyPress(keyCode, isDown))
                                        },
                                        onInputText = { text ->
                                            onAction(MirrorAction.InputText(text))
                                        },
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
                                }
                            }

                            is MirrorSessionState.Connecting -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.5.dp)
                                    Text(
                                        text = strings.mirrorConnecting,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            is MirrorSessionState.Error -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(16.dp),
                                ) {
                                    Icon(
                                        imageVector = Lucide.Smartphone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(28.dp),
                                    )
                                    Text(
                                        text = session.error.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                    if (state.selectedDevice != null || activeStream != null) {
                                        Button(
                                            onClick = { onAction(MirrorAction.Connect) },
                                            shape = RoundedCornerShape(8.dp),
                                        ) {
                                            Text(
                                                text = strings.mirrorStart,
                                                style = MaterialTheme.typography.labelMedium,
                                            )
                                        }
                                    }
                                }
                            }

                            MirrorSessionState.Idle -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(16.dp),
                                ) {
                                    Icon(
                                        imageVector = Lucide.Smartphone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(28.dp),
                                    )
                                    Text(
                                        text = strings.mirrorNoDevice,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                    if (state.selectedDevice != null) {
                                        Button(
                                            onClick = { onAction(MirrorAction.Connect) },
                                            shape = RoundedCornerShape(8.dp),
                                        ) {
                                            Text(
                                                text = strings.mirrorStart,
                                                style = MaterialTheme.typography.labelMedium,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    VerticalDivider(color = UserColor.getSplitterColor())

                    MirrorControlRail(
                        enabled = isStreaming,
                        onSendKeyTap = { keyCode -> onAction(MirrorAction.SendKeyTap(keyCode)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MirrorResizeHandle(onDragDelta: (Dp) -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    var isDragging by remember { mutableStateOf(false) }
    val handleColor by animateColorAsState(
        if (isHovered || isDragging) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        } else {
            Color.Transparent
        },
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .fillMaxHeight()
                .width(10.dp)
                .cursorForHorizontalResize()
                .hoverable(interactionSource)
                .pointerInput(Unit) {
                    var lastScreenX = 0
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDragging = true
                            lastScreenX = MouseInfo.getPointerInfo()?.location?.x ?: 0
                        },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val currentScreenX = MouseInfo.getPointerInfo()?.location?.x ?: lastScreenX
                            val deltaPx = currentScreenX - lastScreenX
                            if (deltaPx != 0) {
                                lastScreenX = currentScreenX
                                onDragDelta(deltaPx.dp)
                            }
                        },
                    )
                },
    ) {
        Box(
            modifier =
                Modifier
                    .width(3.dp)
                    .height(48.dp)
                    .background(handleColor, RoundedCornerShape(999.dp)),
        )
    }
}

@Composable
private fun MirrorHeaderIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier =
            Modifier
                .size(26.dp)
                .clip(shape)
                .clickableBackground(shape = shape)
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
        )
    }
}

@Preview
@Composable
private fun MirrorSection_Preview() {
    AdbPadTheme {
        MirrorSection(
            state = MirrorState(),
            onAction = {},
            onClose = {},
        )
    }
}
