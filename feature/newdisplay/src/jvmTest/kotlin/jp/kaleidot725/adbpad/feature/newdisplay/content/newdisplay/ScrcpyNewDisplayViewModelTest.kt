package jp.kaleidot725.adbpad.feature.newdisplay.content.newdisplay

import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.scrcpy.ScrcpyNewDisplayProfile
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.domain.repository.ScrcpyNewDisplayProfileRepository
import jp.kaleidot725.adbpad.domain.repository.ScrcpyProcessRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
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
    fun `launchSelectedProfile launches external scrcpy`() =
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

            val vm =
                createViewModel(
                    initialProfiles = listOf(profile),
                    deviceRepo = deviceRepo,
                    scrcpyRepo = scrcpyRepo,
                )
            vm.onSetup()
            awaitCondition { vm.state.value.selectedDevice == device && vm.state.value.selectedProfile != null }

            vm.onAction(ScrcpyNewDisplayAction.LaunchSelectedProfile)
            awaitCondition { vm.state.value.feedback == ScrcpyNewDisplayFeedback.Success }
            assertEquals(listOf("tablet"), scrcpyRepo.launchedProfileIds)
        }

    private fun createViewModel(
        initialProfiles: List<ScrcpyNewDisplayProfile> = emptyList(),
        profileRepo: FakeProfileRepository = FakeProfileRepository(initialProfiles.toMutableList()),
        deviceRepo: FakeDeviceRepository = FakeDeviceRepository(),
        scrcpyRepo: FakeScrcpyProcessRepository = FakeScrcpyProcessRepository(),
    ): ScrcpyNewDisplayViewModel =
        ScrcpyNewDisplayViewModel(
            deviceRepository = deviceRepo,
            profileRepository = profileRepo,
            scrcpyProcessRepository = scrcpyRepo,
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

    private class FakeAppRefreshRepository : AppRefreshRepository {
        override val refreshEvents: Flow<Unit> = MutableSharedFlow(extraBufferCapacity = 1)

        override fun triggerRefresh() {}
    }
}
