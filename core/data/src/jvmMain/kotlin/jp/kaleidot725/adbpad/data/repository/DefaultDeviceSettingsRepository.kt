package jp.kaleidot725.adbpad.data.repository

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.data.local.DeviceSettingsFileCreator
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceSettings
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.repository.DeviceSettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DefaultDeviceSettingsRepository : DeviceSettingsRepository {
    override suspend fun getDeviceSettings(device: Device): Result<DeviceSettings, AdbPadError> =
        withContext(Dispatchers.IO) {
            Ok(DeviceSettingsFileCreator.load(device.serial))
        }

    override suspend fun saveDeviceSettings(
        device: Device,
        settings: DeviceSettings,
    ): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            val saved = DeviceSettingsFileCreator.save(settings.copy(deviceId = device.serial))
            if (saved) Ok(Unit) else Err(AdbPadError.Io("Failed to save device settings"))
        }

    override suspend fun deleteDeviceSettings(device: Device): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            val deleted = DeviceSettingsFileCreator.delete(device.serial)
            if (deleted) Ok(Unit) else Err(AdbPadError.Io("Failed to delete device settings"))
        }
}
