package jp.kaleidot725.adbpad.domain.repository

import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import kotlinx.coroutines.flow.Flow

interface DeviceRepository {
    val selectedDevice: Flow<Device?>

    suspend fun selectDevice(device: Device?): Result<Unit, AdbPadError>

    suspend fun updateDevices(): Result<List<Device>, AdbPadError>
}
