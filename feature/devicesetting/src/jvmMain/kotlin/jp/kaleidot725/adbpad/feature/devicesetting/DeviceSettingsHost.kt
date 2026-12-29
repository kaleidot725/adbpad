package jp.kaleidot725.adbpad.feature.devicesetting

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.feature.devicesetting.content.devicesetting.DeviceSettingsContent
import jp.kaleidot725.adbpad.feature.devicesetting.content.devicesetting.DeviceSettingsViewModel
import jp.kaleidot725.pulse.mvi.PulseHost
import jp.kaleidot725.pulse.navigation.rememberPulseContainer
import jp.kaleidot725.pulse.navigation.rememberPulseViewModel
import org.koin.core.context.GlobalContext
import org.koin.core.parameter.parametersOf

@Composable
fun DeviceSettingsHost(onDismiss: () -> Unit = {}) {
    val koin = GlobalContext.get()
    val viewModel = rememberPulseViewModel { koin.get<DeviceSettingsViewModel>() }
    val container = rememberPulseContainer { koin.get<DeviceSettingsContainer> { parametersOf(listOf(viewModel)) } }

    PulseHost(container = container) { _, _ ->
        DeviceSettingsContent(
            viewModel = viewModel,
            onDismiss = onDismiss,
        )
    }
}
