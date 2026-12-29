package jp.kaleidot725.adbpad.feature.devicesetting.content.devicesetting

import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceSettings
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceSettingsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DeviceSettingsViewModelTest {
    @Test
    fun `loads selected device settings and triggers refresh on save`() =
        runBlocking {
            val device = Device("emulator-5554", "", DeviceState.DEVICE)
            val deviceRepo = FakeDeviceRepository().apply { selectDevice(device) }
            val settingsRepo = FakeDeviceSettingsRepository()
            val refreshRepo = FakeRefreshRepository()
            val viewModel = DeviceSettingsViewModel(deviceRepo, settingsRepo, refreshRepo)
            viewModel.onSetup()

            awaitCondition { viewModel.state.value.isLoaded }
            assertEquals(device, viewModel.state.value.device)

            val updated = DeviceSettings(deviceId = device.serial, customName = "Pixel 9a")
            viewModel.onAction(DeviceSettingsAction.UpdateSettings(updated))
            viewModel.onAction(DeviceSettingsAction.Save)

            awaitCondition { refreshRepo.refreshCount == 1 }
            assertEquals("Pixel 9a", settingsRepo.saved?.customName)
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

    private class FakeDeviceSettingsRepository : DeviceSettingsRepository {
        var saved: DeviceSettings? = null

        override suspend fun getDeviceSettings(device: Device): Result<DeviceSettings, AdbPadError> =
            Ok(saved ?: DeviceSettings(deviceId = device.serial))

        override suspend fun saveDeviceSettings(
            device: Device,
            settings: DeviceSettings,
        ): Result<Unit, AdbPadError> {
            saved = settings
            return Ok(Unit)
        }

        override suspend fun deleteDeviceSettings(device: Device): Result<Unit, AdbPadError> = Ok(Unit)
    }

    private class FakeRefreshRepository : AppRefreshRepository {
        var refreshCount = 0
        override val refreshEvents: Flow<Unit> = MutableSharedFlow(extraBufferCapacity = 1)

        override fun triggerRefresh() {
            refreshCount++
        }
    }
}
