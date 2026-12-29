package jp.kaleidot725.adbpad.domain.model.mirror

import jp.kaleidot725.adbpad.domain.model.error.AdbPadError

sealed interface MirrorSessionState {
    data object Idle : MirrorSessionState

    data class Connecting(
        val deviceSerial: String,
    ) : MirrorSessionState

    data class Streaming(
        val deviceSerial: String,
        val deviceName: String,
        val width: Int,
        val height: Int,
    ) : MirrorSessionState

    data class Error(
        val error: AdbPadError,
    ) : MirrorSessionState
}
