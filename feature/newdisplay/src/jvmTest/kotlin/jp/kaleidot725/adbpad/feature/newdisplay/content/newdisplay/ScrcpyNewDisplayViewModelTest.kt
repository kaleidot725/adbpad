package jp.kaleidot725.adbpad.feature.newdisplay.content.newdisplay

import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorFrame
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorSessionState
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorStream
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorTouchAction
import jp.kaleidot725.adbpad.domain.model.scrcpy.ScrcpyNewDisplayProfile
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceMirrorRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.domain.repository.ScrcpyNewDisplayProfileRepository
import jp.kaleidot725.adbpad.domain.repository.ScrcpyProcessRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ScrcpyNewDisplayViewModelTest {
    @Test
    fun `selectNextProfile and selectPreviousProfile keep editor inputs in sync`() =
        runBlocking {
            val profileA =
                ScrcpyNewDisplayProfile(
                    id = "a",
                    displayName = "Alpha",
                    width = 1080,
                    height = 1920,
                    densityDpi = 420,
                    refreshRateHz = 60,
                )
            val profileB =
                ScrcpyNewDisplayProfile(
                    id = "b",
                    displayName = "Beta",
                    width = 1440,
                    height = 3120,
                    densityDpi = 560,
                    refreshRateHz = 60,
                )
            val viewModel = createViewModel(listOf(profileA, profileB))
            viewModel.onSetup()

            awaitCondition { viewModel.state.value.selectedProfileId == "a" }
            assertEquals("Alpha", viewModel.state.value.inputName)
            assertEquals("1080", viewModel.state.value.inputWidth)

            viewModel.onAction(ScrcpyNewDisplayAction.SelectNextProfile)
            assertEquals("b", viewModel.state.value.selectedProfileId)
            assertEquals("Beta", viewModel.state.value.inputName)
            assertEquals("1440", viewModel.state.value.inputWidth)
            assertEquals("3120", viewModel.state.value.inputHeight)
            assertEquals("560", viewModel.state.value.inputDpi)

            viewModel.onAction(ScrcpyNewDisplayAction.SelectPreviousProfile)
            assertEquals("a", viewModel.state.value.selectedProfileId)
            assertEquals("Alpha", viewModel.state.value.inputName)
            assertEquals("420", viewModel.state.value.inputDpi)
        }

    @Test
    fun `deleteProfile respects active search filter and updates input fields`() =
        runBlocking {
            val profileA =
                ScrcpyNewDisplayProfile(
                    id = "a",
                    displayName = "Alpha",
                    width = 1080,
                    height = 1920,
                    densityDpi = 420,
                    refreshRateHz = 60,
                )
            val profileB =
                ScrcpyNewDisplayProfile(
                    id = "b",
                    displayName = "Tablet 1",
                    width = 1600,
                    height = 2560,
                    densityDpi = 320,
                    refreshRateHz = 60,
                )
            val profileC =
                ScrcpyNewDisplayProfile(
                    id = "c",
                    displayName = "Tablet 2",
                    width = 1200,
                    height = 1920,
                    densityDpi = 240,
                    refreshRateHz = 60,
                )
            val viewModel = createViewModel(listOf(profileA, profileB, profileC))
            viewModel.onSetup()

            awaitCondition { viewModel.state.value.profiles.size == 3 }
            viewModel.onAction(ScrcpyNewDisplayAction.UpdateSearchText("Tablet"))
            assertEquals("b", viewModel.state.value.selectedProfileId)

            viewModel.onAction(ScrcpyNewDisplayAction.DeleteProfile(profileB))
            awaitCondition { viewModel.state.value.profiles.size == 2 }

            assertEquals("c", viewModel.state.value.selectedProfileId)
            assertEquals("Tablet 2", viewModel.state.value.inputName)
            assertEquals("1200", viewModel.state.value.inputWidth)
        }

    @Test
    fun `clearing inputDpi persists null densityDpi`() =
        runBlocking {
            val profile =
                ScrcpyNewDisplayProfile(
                    id = "a",
                    displayName = "Phone",
                    width = 1080,
                    height = 1920,
                    densityDpi = 440,
                    refreshRateHz = 60,
                )
            val profileRepo = FakeProfileRepository(mutableListOf(profile))
            val viewModel = createViewModel(profileRepo = profileRepo)
            viewModel.onSetup()

            awaitCondition { viewModel.state.value.selectedProfileId == "a" }
            viewModel.onAction(ScrcpyNewDisplayAction.UpdateInputDpi(""))

            awaitCondition { profileRepo.profiles.first().densityDpi == null }
            assertNull(profileRepo.profiles.first().densityDpi)
        }

    @Test
    fun `launchSelectedProfile uses embedded mirror when supported and falls back to external scrcpy otherwise`() =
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
            val deviceRepo = FakeDeviceRepository().apply { selectDevice(device) }
            val scrcpyRepo = FakeScrcpyProcessRepository()
            val mirrorRepo = FakeMirrorRepository(embeddedSupported = true)

            val embeddedVm =
                createViewModel(
                    initialProfiles = listOf(profile),
                    deviceRepo = deviceRepo,
                    scrcpyRepo = scrcpyRepo,
                    mirrorRepo = mirrorRepo,
                )
            embeddedVm.onSetup()
            awaitCondition { embeddedVm.state.value.selectedDevice == device && embeddedVm.state.value.selectedProfile != null }

            embeddedVm.onAction(ScrcpyNewDisplayAction.LaunchSelectedProfile)
            awaitCondition { embeddedVm.state.value.feedback == ScrcpyNewDisplayFeedback.Success }
            assertEquals(listOf("tablet"), mirrorRepo.startedVirtualProfileIds)
            assertTrue(scrcpyRepo.launchedProfileIds.isEmpty())

            val fallbackMirrorRepo = FakeMirrorRepository(embeddedSupported = false)
            val fallbackVm =
                createViewModel(
                    initialProfiles = listOf(profile),
                    deviceRepo = deviceRepo,
                    scrcpyRepo = scrcpyRepo,
                    mirrorRepo = fallbackMirrorRepo,
                )
            fallbackVm.onSetup()
            awaitCondition { fallbackVm.state.value.selectedDevice == device && fallbackVm.state.value.selectedProfile != null }

            fallbackVm.onAction(ScrcpyNewDisplayAction.LaunchSelectedProfile)
            awaitCondition { fallbackVm.state.value.feedback == ScrcpyNewDisplayFeedback.Success }
            assertEquals(listOf("tablet"), scrcpyRepo.launchedProfileIds)
        }

    private fun createViewModel(
        initialProfiles: List<ScrcpyNewDisplayProfile> = emptyList(),
        profileRepo: FakeProfileRepository = FakeProfileRepository(initialProfiles.toMutableList()),
        deviceRepo: FakeDeviceRepository = FakeDeviceRepository(),
        scrcpyRepo: FakeScrcpyProcessRepository = FakeScrcpyProcessRepository(),
        mirrorRepo: FakeMirrorRepository = FakeMirrorRepository(embeddedSupported = true),
    ): ScrcpyNewDisplayViewModel =
        ScrcpyNewDisplayViewModel(
            deviceRepository = deviceRepo,
            profileRepository = profileRepo,
            scrcpyProcessRepository = scrcpyRepo,
            deviceMirrorRepository = mirrorRepo,
            appRefreshRepository = FakeAppRefreshRepository(),
        )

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

    private class FakeProfileRepository(
        val profiles: MutableList<ScrcpyNewDisplayProfile>,
    ) : ScrcpyNewDisplayProfileRepository {
        override suspend fun getUserProfiles(): Result<List<ScrcpyNewDisplayProfile>, AdbPadError> = Ok(profiles.toList())

        override suspend fun addUserProfile(profile: ScrcpyNewDisplayProfile): Result<Unit, AdbPadError> {
            profiles.removeAll { it.id == profile.id }
            profiles.add(profile)
            return Ok(Unit)
        }

        override suspend fun removeUserProfile(profileId: String): Result<Unit, AdbPadError> {
            profiles.removeAll { it.id == profileId }
            return Ok(Unit)
        }
    }

    private class FakeScrcpyProcessRepository : ScrcpyProcessRepository {
        val launchedProfileIds = mutableListOf<String>()

        override suspend fun launchScrcpy(device: Device): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun launchScrcpyNewDisplay(
            device: Device,
            profile: ScrcpyNewDisplayProfile,
        ): Result<Unit, AdbPadError> {
            launchedProfileIds.add(profile.id)
            return Ok(Unit)
        }

        override fun terminateAllProcesses() {}
    }

    private class FakeMirrorRepository(
        embeddedSupported: Boolean,
    ) : DeviceMirrorRepository {
        val startedVirtualProfileIds = mutableListOf<String>()
        override val isEmbeddedSupported: StateFlow<Boolean> = MutableStateFlow(embeddedSupported)
        override val streams: StateFlow<List<MirrorStream>> = MutableStateFlow(emptyList())
        override val activeStreamId: StateFlow<String?> = MutableStateFlow(null)
        override val latestFrames: StateFlow<Map<String, MirrorFrame>> = MutableStateFlow(emptyMap())
        override val openPaneRequests: Flow<Unit> = MutableSharedFlow(extraBufferCapacity = 4)
        override val sessionState: StateFlow<MirrorSessionState> = MutableStateFlow(MirrorSessionState.Idle)
        override val latestFrame: StateFlow<MirrorFrame?> = MutableStateFlow(null)

        override suspend fun start(
            device: Device,
            activate: Boolean,
        ): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun startVirtualDisplay(
            device: Device,
            profile: ScrcpyNewDisplayProfile,
        ): Result<Unit, AdbPadError> {
            startedVirtualProfileIds.add(profile.id)
            return Ok(Unit)
        }

        override fun selectStream(streamId: String) {}

        override suspend fun reconnectStream(streamId: String): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun closeStream(streamId: String) {}

        override suspend fun stop() {}

        override suspend fun sendTouch(
            streamId: String,
            action: MirrorTouchAction,
            x: Int,
            y: Int,
            screenWidth: Int,
            screenHeight: Int,
        ) {}

        override suspend fun sendScroll(
            streamId: String,
            x: Int,
            y: Int,
            screenWidth: Int,
            screenHeight: Int,
            horizontalScroll: Float,
            verticalScroll: Float,
        ) {}

        override suspend fun sendKeyCode(
            streamId: String,
            keyCode: Int,
            isDown: Boolean,
            metaState: Int,
        ) {}

        override suspend fun sendText(
            streamId: String,
            text: String,
        ) {}
    }

    private class FakeAppRefreshRepository : AppRefreshRepository {
        override val refreshEvents: Flow<Unit> = MutableSharedFlow(extraBufferCapacity = 1)

        override fun triggerRefresh() {}
    }
}
