package jp.kaleidot725.adbpad.domain.repository

import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorFrame
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorSessionState
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorStream
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorTouchAction
import jp.kaleidot725.adbpad.domain.model.scrcpy.ScrcpyNewDisplayProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface DeviceMirrorRepository {
    val isEmbeddedSupported: StateFlow<Boolean>
    val streams: StateFlow<List<MirrorStream>>
    val activeStreamId: StateFlow<String?>
    val latestFrames: StateFlow<Map<String, MirrorFrame>>
    val openPaneRequests: Flow<Unit>

    val sessionState: StateFlow<MirrorSessionState>
    val latestFrame: StateFlow<MirrorFrame?>

    suspend fun start(
        device: Device,
        activate: Boolean = true,
    ): Result<Unit, AdbPadError>

    suspend fun startVirtualDisplay(
        device: Device,
        profile: ScrcpyNewDisplayProfile,
    ): Result<Unit, AdbPadError>

    fun selectStream(streamId: String)

    suspend fun reconnectStream(streamId: String): Result<Unit, AdbPadError>

    suspend fun closeStream(streamId: String)

    suspend fun stop()

    suspend fun sendTouch(
        streamId: String,
        action: MirrorTouchAction,
        x: Int,
        y: Int,
        screenWidth: Int,
        screenHeight: Int,
    )

    suspend fun sendScroll(
        streamId: String,
        x: Int,
        y: Int,
        screenWidth: Int,
        screenHeight: Int,
        horizontalScroll: Float,
        verticalScroll: Float,
    )

    suspend fun sendKeyCode(
        streamId: String,
        keyCode: Int,
        isDown: Boolean,
        metaState: Int = 0,
    )

    suspend fun sendText(
        streamId: String,
        text: String,
    )
}
