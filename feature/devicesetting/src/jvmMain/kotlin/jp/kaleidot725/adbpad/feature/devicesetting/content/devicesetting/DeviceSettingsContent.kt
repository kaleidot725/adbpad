package jp.kaleidot725.adbpad.feature.devicesetting.content.devicesetting

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.feature.devicesetting.content.devicesetting.section.DeviceSettingsSection
import jp.kaleidot725.pulse.mvi.PulseContent

@Composable
fun DeviceSettingsContent(
    viewModel: DeviceSettingsViewModel,
    onDismiss: () -> Unit,
) {
    PulseContent(
        viewModel = viewModel,
        onEvent = { onDismiss() },
    ) { state, onAction ->
        val device = state.device
        val deviceSettings = state.deviceSettings
        if (device != null && deviceSettings != null) {
            DeviceSettingsSection(
                device = device,
                deviceSettings = deviceSettings,
                selectedCategory = state.selectedCategory,
                isSaving = state.isSaving,
                onAction = onAction,
            )
        }
    }
}
