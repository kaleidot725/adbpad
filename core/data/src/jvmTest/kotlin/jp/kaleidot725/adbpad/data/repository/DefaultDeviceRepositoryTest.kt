package jp.kaleidot725.adbpad.data.repository

import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.data.local.AdbClient
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceSettings
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.repository.DeviceSettingsRepository
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DefaultDeviceRepositoryTest {
    @Test
    fun `updateDevices re-emits selectedDevice when state transitions from OFFLINE to DEVICE`() =
        runBlocking {
            val fakeAdb = FakeListAdbClient()
            val fakeSettings = FakeDeviceSettingsRepository()
            val repository = DefaultDeviceRepository(fakeAdb, fakeSettings)

            val emissions = mutableListOf<Device?>()
            val collector =
                launch(start = CoroutineStart.UNDISPATCHED) {
                    repository.selectedDevice.collect { emissions.add(it) }
                }

            fakeAdb.devices = listOf("emulator-5554" to DeviceState.OFFLINE)
            assertTrue(repository.updateDevices().isOk)
            yield()

            fakeAdb.devices = listOf("emulator-5554" to DeviceState.DEVICE)
            assertTrue(repository.updateDevices().isOk)
            yield()

            // Polling again with identical state should not re-emit
            assertTrue(repository.updateDevices().isOk)
            yield()

            collector.cancel()

            assertEquals(
                listOf(
                    Device(serial = "emulator-5554", name = "", state = DeviceState.OFFLINE),
                    Device(serial = "emulator-5554", name = "", state = DeviceState.DEVICE),
                ),
                emissions,
            )
        }

    @Test
    fun `updateDevices re-emits selectedDevice when custom name changes`() =
        runBlocking {
            val fakeAdb = FakeListAdbClient()
            val fakeSettings = FakeDeviceSettingsRepository()
            val repository = DefaultDeviceRepository(fakeAdb, fakeSettings)

            val emissions = mutableListOf<Device?>()
            val collector =
                launch(start = CoroutineStart.UNDISPATCHED) {
                    repository.selectedDevice.collect { emissions.add(it) }
                }

            fakeAdb.devices = listOf("emulator-5554" to DeviceState.DEVICE)
            repository.updateDevices()
            yield()

            fakeSettings.customNames["emulator-5554"] = "Pixel 9a"
            repository.updateDevices()
            yield()

            collector.cancel()

            assertEquals(
                listOf(
                    Device(serial = "emulator-5554", name = "", state = DeviceState.DEVICE),
                    Device(serial = "emulator-5554", name = "Pixel 9a", state = DeviceState.DEVICE),
                ),
                emissions,
            )
        }

    @Test
    fun `updateDevices does not spam null emissions when no device is connected`() =
        runBlocking {
            val fakeAdb = FakeListAdbClient()
            val fakeSettings = FakeDeviceSettingsRepository()
            val repository = DefaultDeviceRepository(fakeAdb, fakeSettings)

            val emissions = mutableListOf<Device?>()
            val collector =
                launch(start = CoroutineStart.UNDISPATCHED) {
                    repository.selectedDevice.collect { emissions.add(it) }
                }

            fakeAdb.devices = emptyList()
            repository.updateDevices()
            repository.updateDevices()
            yield()

            fakeAdb.devices = listOf("emulator-5554" to DeviceState.DEVICE)
            repository.updateDevices()
            yield()

            fakeAdb.devices = emptyList()
            repository.updateDevices()
            repository.updateDevices()
            yield()

            collector.cancel()

            assertEquals(
                listOf(
                    Device(serial = "emulator-5554", name = "", state = DeviceState.DEVICE),
                    null,
                ),
                emissions,
            )
        }

    private class FakeListAdbClient : AdbClient() {
        var devices: List<Pair<String, DeviceState>> = emptyList()

        override fun listDevices(): List<Pair<String, DeviceState>> = devices
    }

    private class FakeDeviceSettingsRepository : DeviceSettingsRepository {
        val customNames = mutableMapOf<String, String?>()

        override suspend fun getDeviceSettings(device: Device): Result<DeviceSettings, AdbPadError> =
            Ok(DeviceSettings(deviceId = device.serial, customName = customNames[device.serial]))

        override suspend fun saveDeviceSettings(
            device: Device,
            settings: DeviceSettings,
        ): Result<Unit, AdbPadError> {
            customNames[device.serial] = settings.customName
            return Ok(Unit)
        }

        override suspend fun deleteDeviceSettings(device: Device): Result<Unit, AdbPadError> {
            customNames.remove(device.serial)
            return Ok(Unit)
        }
    }
}
