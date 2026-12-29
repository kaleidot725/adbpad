package jp.kaleidot725.adbpad.feature.setting

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.feature.setting.content.setting.SettingContent
import jp.kaleidot725.adbpad.feature.setting.content.setting.SettingViewModel
import jp.kaleidot725.pulse.mvi.PulseHost
import jp.kaleidot725.pulse.navigation.rememberPulseContainer
import jp.kaleidot725.pulse.navigation.rememberPulseViewModel
import org.koin.core.context.GlobalContext
import org.koin.core.parameter.parametersOf

@Composable
fun SettingHost(onDismiss: () -> Unit = {}) {
    val koin = GlobalContext.get()
    val viewModel = rememberPulseViewModel { koin.get<SettingViewModel>() }
    val container = rememberPulseContainer { koin.get<SettingContainer> { parametersOf(listOf(viewModel)) } }

    PulseHost(container = container) { _, _ ->
        SettingContent(
            viewModel = viewModel,
            onDismiss = onDismiss,
        )
    }
}
