package jp.kaleidot725.adbpad.domain.repository

import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceSettings
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError

interface DeviceSettingsRepository {
    suspend fun getDeviceSettings(device: Device): Result<DeviceSettings, AdbPadError>

    suspend fun saveDeviceSettings(
        device: Device,
        settings: DeviceSettings,
    ): Result<Unit, AdbPadError>

    suspend fun deleteDeviceSettings(device: Device): Result<Unit, AdbPadError>
}
