package jp.kaleidot725.adbpad.ui.screen.device

import jp.kaleidot725.adbpad.domain.model.device.DeviceSettings
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceSettingsRepository
import jp.kaleidot725.adbpad.domain.usecase.device.GetSelectedDeviceFlowUseCase
import jp.kaleidot725.adbpad.feature.devicesetting.DeviceSettingsBroadcast
import jp.kaleidot725.adbpad.feature.devicesetting.DeviceSettingsEvent
import jp.kaleidot725.adbpad.feature.devicesetting.DeviceSettingsUnicast
import jp.kaleidot725.adbpad.ui.screen.device.model.DeviceSettingCategory
import jp.kaleidot725.adbpad.ui.screen.device.state.DeviceSettingsAction
import jp.kaleidot725.adbpad.ui.screen.device.state.DeviceSettingsState
import jp.kaleidot725.pulse.mvi.PulseViewModel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class DeviceSettingsStateHolder(
    private val getSelectedDeviceFlowUseCase: GetSelectedDeviceFlowUseCase,
    private val deviceSettingsRepository: DeviceSettingsRepository,
    private val appRefreshRepository: AppRefreshRepository,
) : PulseViewModel<
        DeviceSettingsState,
        DeviceSettingsAction,
        DeviceSettingsEvent,
        DeviceSettingsBroadcast,
        DeviceSettingsUnicast,
    >(
        initialUiState = DeviceSettingsState(),
    ) {
    override fun onSetup() {
        initialize()
        coroutineScope.launch {
            appRefreshRepository.refreshEvents.collect {
                initialize()
            }
        }
    }

    override fun onAction(uiAction: DeviceSettingsAction) {
        when (uiAction) {
            is DeviceSettingsAction.SelectCategory -> selectCategory(uiAction.category)
            is DeviceSettingsAction.UpdateSettings -> updateSettings(uiAction.settings)
            is DeviceSettingsAction.Save -> saveSettings()
            is DeviceSettingsAction.Cancel -> dismiss()
        }
    }

    override fun onReceive(broadcast: DeviceSettingsBroadcast) {
        initialize()
    }

    private fun initialize() {
        coroutineScope.launch {
            val selected = getSelectedDeviceFlowUseCase().firstOrNull() ?: return@launch
            val deviceSettings = deviceSettingsRepository.getDeviceSettings(selected)
            update {
                copy(
                    device = selected,
                    deviceSettings = deviceSettings,
                    isLoaded = true,
                )
            }
        }
    }

    private fun updateSettings(settings: DeviceSettings) {
        update { copy(deviceSettings = settings) }
    }

    private fun saveSettings() {
        val currentState = state.value
        if (currentState.device == null || currentState.deviceSettings == null) return

        coroutineScope.launch {
            update { copy(isSaving = true) }

            val success = deviceSettingsRepository.saveDeviceSettings(currentState.device, currentState.deviceSettings)
            if (success) {
                appRefreshRepository.triggerRefresh()
            }

            update { copy(isSaving = false) }
        }
    }

    private fun dismiss() {
        appRefreshRepository.triggerRefresh()
    }

    private fun selectCategory(category: DeviceSettingCategory) {
        update { this.copy(selectedCategory = category) }
    }
}
