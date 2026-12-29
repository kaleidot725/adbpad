package jp.kaleidot725.adbpad.feature.devicesetting

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.ui.screen.device.DeviceSettingsScreen
import jp.kaleidot725.adbpad.ui.screen.device.DeviceSettingsStateHolder
import jp.kaleidot725.adbpad.ui.screen.device.state.DeviceSettingsAction
import jp.kaleidot725.pulse.mvi.PulseContent
import jp.kaleidot725.pulse.mvi.PulseHost
import jp.kaleidot725.pulse.navigation.rememberPulseContainer
import jp.kaleidot725.pulse.navigation.rememberPulseViewModel
import org.koin.core.context.GlobalContext
import org.koin.core.parameter.parametersOf

@Composable
fun DeviceSettingsHost() {
    val koin = GlobalContext.get()
    val viewModel = rememberPulseViewModel { koin.get<DeviceSettingsStateHolder>() }
    val container = rememberPulseContainer { koin.get<DeviceSettingsContainer> { parametersOf(listOf(viewModel)) } }

    PulseHost(container = container) { _, _ ->
        PulseContent(viewModel = viewModel) { deviceSettingsState, onDeviceSettingsAction ->
            deviceSettingsState.ifReady { device, deviceSettings ->
                DeviceSettingsScreen(
                    device = device,
                    deviceSettings = deviceSettings,
                    selectedCategory = deviceSettingsState.selectedCategory,
                    onCategorySelected = { category ->
                        onDeviceSettingsAction(DeviceSettingsAction.SelectCategory(category))
                    },
                    onUpdateDeviceSettings = { settings ->
                        onDeviceSettingsAction(DeviceSettingsAction.UpdateSettings(settings))
                    },
                    onSave = { onDeviceSettingsAction(DeviceSettingsAction.Save) },
                    onCancel = { onDeviceSettingsAction(DeviceSettingsAction.Cancel) },
                    isSaving = deviceSettingsState.isSaving,
                )
            }
        }
    }
}
