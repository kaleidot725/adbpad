package jp.kaleidot725.adbpad.feature.mirror.content.mirror

import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorFrame
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorSessionState
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorStream
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorStreamTarget
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorTouchAction
import jp.kaleidot725.adbpad.domain.model.scrcpy.ScrcpyNewDisplayProfile
import jp.kaleidot725.adbpad.domain.repository.DeviceMirrorRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MirrorViewModelTest {
    @Test
    fun `starts mirroring when device transitions from OFFLINE to DEVICE and stops on disconnect`() =
        runBlocking {
            val deviceRepo = FakeDeviceRepository()
            val mirrorRepo = FakeMirrorRepository()
            val viewModel = MirrorViewModel(deviceRepo, mirrorRepo)
            viewModel.onSetup()

            val offline = Device("emulator-5554", "Pixel", DeviceState.OFFLINE)
            val online = Device("emulator-5554", "Pixel", DeviceState.DEVICE)

            deviceRepo.selectDevice(offline)
            awaitCondition { mirrorRepo.stopCount >= 1 }
            assertEquals(emptyList<String>(), mirrorRepo.startedSerials)

            deviceRepo.selectDevice(online)
            awaitCondition { mirrorRepo.startedSerials == listOf("emulator-5554") }
            assertEquals(online, viewModel.state.value.selectedDevice)

            deviceRepo.selectDevice(null)
            awaitCondition { mirrorRepo.sessionState.value is MirrorSessionState.Idle }
            assertTrue(mirrorRepo.stopCount >= 2)
        }

    @Test
    fun `preserves active virtual display tab when pane opens and routes inputs to active stream`() =
        runBlocking {
            val device = Device("emulator-5554", "Pixel", DeviceState.DEVICE)
            val profile =
                ScrcpyNewDisplayProfile(
                    id = "tablet",
                    displayName = "Tablet",
                    width = 1600,
                    height = 2560,
                    densityDpi = 320,
                    refreshRateHz = 60,
                )
            val virtualId = "virtual-${device.serial}-${profile.id}"

            val deviceRepo = FakeDeviceRepository().apply { selectDevice(device) }
            val mirrorRepo = FakeMirrorRepository()
            mirrorRepo.startVirtualDisplay(device, profile)

            val viewModel = MirrorViewModel(deviceRepo, mirrorRepo)
            viewModel.onSetup()

            // Main stream starts in background without stealing active focus from virtual display
            awaitCondition { viewModel.state.value.streams.size == 2 }
            assertEquals(virtualId, viewModel.state.value.activeStreamId)

            // Inputs target the currently active virtual display stream
            viewModel.onAction(MirrorAction.Touch(MirrorTouchAction.DOWN, 10, 20, 1600, 2560))
            viewModel.onAction(MirrorAction.Scroll(10, 20, 1600, 2560, 0.5f, -0.5f))
            viewModel.onAction(MirrorAction.SendKeyTap(4))
            viewModel.onAction(MirrorAction.InputText("abc"))

            awaitCondition { mirrorRepo.sentTexts == listOf(virtualId to "abc") }
            assertEquals(listOf(virtualId), mirrorRepo.touchStreamIds)
            assertEquals(listOf(virtualId), mirrorRepo.scrollStreamIds)
            assertEquals(listOf(Triple(virtualId, 4, true), Triple(virtualId, 4, false)), mirrorRepo.sentKeys)

            // Switching and closing tabs works
            viewModel.onAction(MirrorAction.SelectStream("device-main"))
            awaitCondition { viewModel.state.value.activeStreamId == "device-main" }

            viewModel.onAction(MirrorAction.CloseStream(virtualId))
            awaitCondition { viewModel.state.value.streams.size == 1 }
        }

    private suspend fun awaitCondition(
        timeoutMs: Long = 2000L,
        predicate: () -> Boolean,
    ) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (!predicate() && System.currentTimeMillis() < deadline) {
            delay(10)
        }
        assertTrue(predicate(), "Timed out waiting for expected state")
    }

    private class FakeDeviceRepository : DeviceRepository {
        private val flow = MutableSharedFlow<Device?>(replay = 1)
        override val selectedDevice: Flow<Device?> = flow

        override suspend fun selectDevice(device: Device?): Result<Unit, AdbPadError> {
            flow.emit(device)
            return Ok(Unit)
        }

        override suspend fun updateDevices(): Result<List<Device>, AdbPadError> = Ok(emptyList())
    }

    private class FakeMirrorRepository : DeviceMirrorRepository {
        override val isEmbeddedSupported: StateFlow<Boolean> = MutableStateFlow(true)

        private val _streams = MutableStateFlow<List<MirrorStream>>(emptyList())
        override val streams: StateFlow<List<MirrorStream>> = _streams

        private val _activeStreamId = MutableStateFlow<String?>(null)
        override val activeStreamId: StateFlow<String?> = _activeStreamId

        private val _latestFrames = MutableStateFlow<Map<String, MirrorFrame>>(emptyMap())
        override val latestFrames: StateFlow<Map<String, MirrorFrame>> = _latestFrames

        override val openPaneRequests: Flow<Unit> = MutableSharedFlow(extraBufferCapacity = 4)

        private val _sessionState = MutableStateFlow<MirrorSessionState>(MirrorSessionState.Idle)
        override val sessionState: StateFlow<MirrorSessionState> = _sessionState

        private val _latestFrame = MutableStateFlow<MirrorFrame?>(null)
        override val latestFrame: StateFlow<MirrorFrame?> = _latestFrame

        val startedSerials = mutableListOf<String>()
        var stopCount = 0
        val touchStreamIds = mutableListOf<String>()
        val scrollStreamIds = mutableListOf<String>()
        val sentKeys = mutableListOf<Triple<String, Int, Boolean>>()
        val sentTexts = mutableListOf<Pair<String, String>>()

        override suspend fun start(
            device: Device,
            activate: Boolean,
        ): Result<Unit, AdbPadError> {
            startedSerials.add(device.serial)
            val stream =
                MirrorStream(
                    id = "device-main",
                    deviceName = device.displayName,
                    device = device,
                    target = MirrorStreamTarget.DeviceDisplay,
                    sessionState = MirrorSessionState.Streaming(device.serial, device.displayName, 1080, 2400),
                )
            _streams.value = listOf(stream) + _streams.value.filterNot { it.id == stream.id }
            if (activate || _activeStreamId.value == null) {
                _activeStreamId.value = stream.id
            }
            syncActive()
            return Ok(Unit)
        }

        override suspend fun startVirtualDisplay(
            device: Device,
            profile: ScrcpyNewDisplayProfile,
        ): Result<Unit, AdbPadError> {
            val id = "virtual-${device.serial}-${profile.id}"
            val stream =
                MirrorStream(
                    id = id,
                    deviceName = profile.displayName,
                    device = device,
                    target = MirrorStreamTarget.VirtualDisplay(profile),
                    sessionState = MirrorSessionState.Streaming(device.serial, profile.displayName, profile.width, profile.height),
                )
            _streams.value = _streams.value.filterNot { it.id == id } + stream
            _activeStreamId.value = id
            syncActive()
            return Ok(Unit)
        }

        override fun selectStream(streamId: String) {
            _activeStreamId.value = streamId
            syncActive()
        }

        override suspend fun reconnectStream(streamId: String): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun closeStream(streamId: String) {
            _streams.value = _streams.value.filterNot { it.id == streamId }
            if (_activeStreamId.value == streamId) {
                _activeStreamId.value = _streams.value.firstOrNull()?.id
            }
            syncActive()
        }

        override suspend fun stop() {
            stopCount++
            _streams.value = emptyList()
            _activeStreamId.value = null
            _latestFrames.value = emptyMap()
            syncActive()
        }

        override suspend fun sendTouch(
            streamId: String,
            action: MirrorTouchAction,
            x: Int,
            y: Int,
            screenWidth: Int,
            screenHeight: Int,
        ) {
            touchStreamIds.add(streamId)
        }

        override suspend fun sendScroll(
            streamId: String,
            x: Int,
            y: Int,
            screenWidth: Int,
            screenHeight: Int,
            horizontalScroll: Float,
            verticalScroll: Float,
        ) {
            scrollStreamIds.add(streamId)
        }

        override suspend fun sendKeyCode(
            streamId: String,
            keyCode: Int,
            isDown: Boolean,
            metaState: Int,
        ) {
            sentKeys.add(Triple(streamId, keyCode, isDown))
        }

        override suspend fun sendText(
            streamId: String,
            text: String,
        ) {
            sentTexts.add(streamId to text)
        }

        private fun syncActive() {
            val active = _streams.value.firstOrNull { it.id == _activeStreamId.value }
            _sessionState.value = active?.sessionState ?: MirrorSessionState.Idle
        }
    }
}
