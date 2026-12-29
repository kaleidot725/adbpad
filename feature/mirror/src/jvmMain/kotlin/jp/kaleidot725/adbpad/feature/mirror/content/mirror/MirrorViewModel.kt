package jp.kaleidot725.adbpad.feature.mirror.content.mirror

import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorSessionState
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorStreamTarget
import jp.kaleidot725.adbpad.domain.repository.DeviceMirrorRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.feature.mirror.MirrorBroadcast
import jp.kaleidot725.adbpad.feature.mirror.MirrorUnicast
import jp.kaleidot725.pulse.mvi.PulseViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MirrorViewModel(
    private val deviceRepository: DeviceRepository,
    private val deviceMirrorRepository: DeviceMirrorRepository,
) : PulseViewModel<MirrorState, MirrorAction, MirrorEvent, MirrorBroadcast, MirrorUnicast>(
        initialUiState = MirrorState(),
    ) {
    override fun onSetup() {
        coroutineScope.launch {
            try {
                deviceRepository.selectedDevice.collectLatest { device ->
                    val previousSerial = currentState.selectedDevice?.serial
                    update { copy(selectedDevice = device) }
                    if (device != null && device.state == DeviceState.DEVICE) {
                        val existingMain =
                            deviceMirrorRepository.streams.value.firstOrNull {
                                it.target is MirrorStreamTarget.DeviceDisplay
                            }
                        val isDifferentDevice =
                            previousSerial != null &&
                                previousSerial != device.serial ||
                                (existingMain != null && existingMain.device.serial != device.serial)
                        val needsMainStart =
                            isDifferentDevice ||
                                existingMain == null ||
                                existingMain.sessionState is MirrorSessionState.Idle
                        if (needsMainStart) {
                            val activeId = deviceMirrorRepository.activeStreamId.value
                            val keepExistingVirtualActive =
                                !isDifferentDevice &&
                                    activeId != null &&
                                    deviceMirrorRepository.streams.value.any {
                                        it.id == activeId &&
                                            it.target is MirrorStreamTarget.VirtualDisplay &&
                                            it.device.serial == device.serial
                                    }
                            deviceMirrorRepository.start(
                                device = device,
                                activate = !keepExistingVirtualActive,
                            )
                        }
                    } else {
                        deviceMirrorRepository.stop()
                    }
                }
            } finally {
                withContext(NonCancellable) {
                    deviceMirrorRepository.stop()
                }
            }
        }

        coroutineScope.launch {
            deviceMirrorRepository.streams.collectLatest { streams ->
                update { copy(streams = streams) }
            }
        }

        coroutineScope.launch {
            deviceMirrorRepository.activeStreamId.collectLatest { activeId ->
                update { copy(activeStreamId = activeId) }
            }
        }

        coroutineScope.launch {
            deviceMirrorRepository.latestFrames.collectLatest { frames ->
                update { copy(latestFrames = frames) }
            }
        }
    }

    override fun onAction(uiAction: MirrorAction) {
        coroutineScope.launch {
            when (uiAction) {
                MirrorAction.Connect -> {
                    val active = currentState.activeStream
                    if (active != null) {
                        deviceMirrorRepository.reconnectStream(active.id)
                    } else {
                        currentState.selectedDevice?.let { device ->
                            deviceMirrorRepository.start(device, activate = true)
                        }
                    }
                }
                MirrorAction.Disconnect -> {
                    deviceMirrorRepository.stop()
                }
                is MirrorAction.SelectStream -> {
                    deviceMirrorRepository.selectStream(uiAction.streamId)
                }
                is MirrorAction.CloseStream -> {
                    deviceMirrorRepository.closeStream(uiAction.streamId)
                }
                is MirrorAction.Touch -> {
                    val streamId = currentState.activeStream?.id ?: return@launch
                    deviceMirrorRepository.sendTouch(
                        streamId = streamId,
                        action = uiAction.action,
                        x = uiAction.x,
                        y = uiAction.y,
                        screenWidth = uiAction.screenWidth,
                        screenHeight = uiAction.screenHeight,
                    )
                }
                is MirrorAction.Scroll -> {
                    val streamId = currentState.activeStream?.id ?: return@launch
                    deviceMirrorRepository.sendScroll(
                        streamId = streamId,
                        x = uiAction.x,
                        y = uiAction.y,
                        screenWidth = uiAction.screenWidth,
                        screenHeight = uiAction.screenHeight,
                        horizontalScroll = uiAction.horizontalScroll,
                        verticalScroll = uiAction.verticalScroll,
                    )
                }
                is MirrorAction.KeyPress -> {
                    val streamId = currentState.activeStream?.id ?: return@launch
                    deviceMirrorRepository.sendKeyCode(
                        streamId = streamId,
                        keyCode = uiAction.keyCode,
                        isDown = uiAction.isDown,
                        metaState = uiAction.metaState,
                    )
                }
                is MirrorAction.SendKeyTap -> {
                    val streamId = currentState.activeStream?.id ?: return@launch
                    deviceMirrorRepository.sendKeyCode(streamId = streamId, keyCode = uiAction.keyCode, isDown = true)
                    deviceMirrorRepository.sendKeyCode(streamId = streamId, keyCode = uiAction.keyCode, isDown = false)
                }
                is MirrorAction.InputText -> {
                    val streamId = currentState.activeStream?.id ?: return@launch
                    deviceMirrorRepository.sendText(streamId = streamId, text = uiAction.text)
                }
            }
        }
    }
}
