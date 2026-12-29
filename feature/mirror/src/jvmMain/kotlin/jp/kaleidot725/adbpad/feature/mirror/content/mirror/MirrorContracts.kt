package jp.kaleidot725.adbpad.feature.mirror.content.mirror

import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorFrame
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorSessionState
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorStream
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorTouchAction
import jp.kaleidot725.pulse.mvi.PulseAction
import jp.kaleidot725.pulse.mvi.PulseEvent
import jp.kaleidot725.pulse.mvi.PulseState

data class MirrorState(
    val selectedDevice: Device? = null,
    val streams: List<MirrorStream> = emptyList(),
    val activeStreamId: String? = null,
    val latestFrames: Map<String, MirrorFrame> = emptyMap(),
) : PulseState {
    val activeStream: MirrorStream?
        get() = streams.firstOrNull { it.id == activeStreamId } ?: streams.firstOrNull()

    val sessionState: MirrorSessionState
        get() = activeStream?.sessionState ?: MirrorSessionState.Idle

    val latestFrame: MirrorFrame?
        get() = activeStream?.let { latestFrames[it.id] }
}

sealed class MirrorAction : PulseAction {
    data object Connect : MirrorAction()

    data object Disconnect : MirrorAction()

    data class SelectStream(
        val streamId: String,
    ) : MirrorAction()

    data class CloseStream(
        val streamId: String,
    ) : MirrorAction()

    data class Touch(
        val action: MirrorTouchAction,
        val x: Int,
        val y: Int,
        val screenWidth: Int,
        val screenHeight: Int,
    ) : MirrorAction()

    data class Scroll(
        val x: Int,
        val y: Int,
        val screenWidth: Int,
        val screenHeight: Int,
        val horizontalScroll: Float,
        val verticalScroll: Float,
    ) : MirrorAction()

    data class KeyPress(
        val keyCode: Int,
        val isDown: Boolean,
        val metaState: Int = 0,
    ) : MirrorAction()

    data class SendKeyTap(
        val keyCode: Int,
    ) : MirrorAction()

    data class InputText(
        val text: String,
    ) : MirrorAction()
}

data object MirrorEvent : PulseEvent
