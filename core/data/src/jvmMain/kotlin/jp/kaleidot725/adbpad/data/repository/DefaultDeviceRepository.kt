package jp.kaleidot725.adbpad.data.repository

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.getOr
import jp.kaleidot725.adbpad.data.local.AdbClient
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceSettings
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceSettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class DefaultDeviceRepository(
    private val adbClient: AdbClient,
    private val deviceSettingsRepository: DeviceSettingsRepository,
) : DeviceRepository {
    private val selectionMutex = Mutex()
    private var lastSelectedDevice: Device? = null
    private val _selectedDevice: MutableSharedFlow<Device?> = MutableSharedFlow(replay = 1)
    override val selectedDevice: Flow<Device?> = _selectedDevice.asSharedFlow()

    override suspend fun selectDevice(device: Device?): Result<Unit, AdbPadError> {
        selectionMutex.withLock {
            lastSelectedDevice = device
            _selectedDevice.emit(device)
        }
        return Ok(Unit)
    }

    override suspend fun updateDevices(): Result<List<Device>, AdbPadError> =
        withContext(Dispatchers.IO) {
            try {
                val rawDevices = adbClient.listDevices()
                val devices =
                    rawDevices.map { (serial, state) ->
                        val tempDevice = Device(serial, "", state)
                        val deviceSettings =
                            deviceSettingsRepository
                                .getDeviceSettings(tempDevice)
                                .getOr(DeviceSettings(deviceId = serial))
                        Device(
                            serial = serial,
                            name = deviceSettings.customName.orEmpty(),
                            state = state,
                        )
                    }
                selectionMutex.withLock {
                    val current = lastSelectedDevice
                    val matched = current?.let { selected -> devices.firstOrNull { it.serial == selected.serial } }
                    val nextSelected = matched ?: devices.firstOrNull()
                    if (nextSelected != current) {
                        lastSelectedDevice = nextSelected
                        _selectedDevice.emit(nextSelected)
                    }
                }
                Ok(devices)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Err(AdbPadError.Adb(e.message ?: "Failed to list devices"))
            }
        }
}
