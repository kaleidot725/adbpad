package jp.kaleidot725.adbpad.feature.devicesetting.content.devicesetting

import com.github.michaelbull.result.getOr
import jp.kaleidot725.adbpad.domain.model.device.DeviceSettings
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceSettingsRepository
import jp.kaleidot725.adbpad.feature.devicesetting.DeviceSettingsBroadcast
import jp.kaleidot725.adbpad.feature.devicesetting.DeviceSettingsUnicast
import jp.kaleidot725.pulse.mvi.PulseViewModel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class DeviceSettingsViewModel(
    private val deviceRepository: DeviceRepository,
    private val deviceSettingsRepository: DeviceSettingsRepository,
    private val appRefreshRepository: AppRefreshRepository,
) : PulseViewModel<DeviceSettingsState, DeviceSettingsAction, DeviceSettingsEvent, DeviceSettingsBroadcast, DeviceSettingsUnicast>(
        initialUiState = DeviceSettingsState(),
    ) {
    override fun onSetup() {
        initialize()
    }

    override fun onAction(uiAction: DeviceSettingsAction) {
        when (uiAction) {
            is DeviceSettingsAction.SelectCategory -> update { copy(selectedCategory = uiAction.category) }
            is DeviceSettingsAction.UpdateSettings -> update { copy(deviceSettings = uiAction.settings) }
            DeviceSettingsAction.Save -> saveSettings()
            DeviceSettingsAction.Cancel -> dismiss()
        }
    }

    override fun onReceive(broadcast: DeviceSettingsBroadcast) {
        initialize()
    }

    private fun initialize() {
        coroutineScope.launch {
            val selected = deviceRepository.selectedDevice.firstOrNull() ?: return@launch
            val deviceSettings =
                deviceSettingsRepository
                    .getDeviceSettings(selected)
                    .getOr(DeviceSettings(deviceId = selected.serial))
            update {
                copy(
                    device = selected,
                    deviceSettings = deviceSettings,
                    isLoaded = true,
                )
            }
        }
    }

    private fun saveSettings() {
        val device = state.value.device ?: return
        val deviceSettings = state.value.deviceSettings ?: return

        coroutineScope.launch {
            update { copy(isSaving = true) }
            val result = deviceSettingsRepository.saveDeviceSettings(device, deviceSettings)
            if (result.isOk) {
                appRefreshRepository.triggerRefresh()
                event(DeviceSettingsEvent)
            }
            update { copy(isSaving = false) }
        }
    }

    private fun dismiss() {
        appRefreshRepository.triggerRefresh()
        event(DeviceSettingsEvent)
    }
}
