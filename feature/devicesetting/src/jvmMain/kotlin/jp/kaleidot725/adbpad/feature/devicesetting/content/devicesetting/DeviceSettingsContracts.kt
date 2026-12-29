package jp.kaleidot725.adbpad.feature.devicesetting.content.devicesetting

import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceSettings
import jp.kaleidot725.pulse.mvi.PulseAction
import jp.kaleidot725.pulse.mvi.PulseEvent
import jp.kaleidot725.pulse.mvi.PulseState

enum class DeviceSettingCategory {
    DEVICE,
    SCRCPY,
}

data class DeviceSettingsState(
    val device: Device? = null,
    val deviceSettings: DeviceSettings? = null,
    val selectedCategory: DeviceSettingCategory = DeviceSettingCategory.DEVICE,
    val isLoaded: Boolean = false,
    val isSaving: Boolean = false,
) : PulseState

sealed class DeviceSettingsAction : PulseAction {
    data class SelectCategory(
        val category: DeviceSettingCategory,
    ) : DeviceSettingsAction()

    data class UpdateSettings(
        val settings: DeviceSettings,
    ) : DeviceSettingsAction()

    data object Save : DeviceSettingsAction()

    data object Cancel : DeviceSettingsAction()
}

data object DeviceSettingsEvent : PulseEvent
