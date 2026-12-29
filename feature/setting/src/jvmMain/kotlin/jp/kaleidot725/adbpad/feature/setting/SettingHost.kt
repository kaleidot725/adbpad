package jp.kaleidot725.adbpad.feature.setting

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.ui.screen.setting.SettingScreen
import jp.kaleidot725.adbpad.ui.screen.setting.SettingStateHolder
import jp.kaleidot725.pulse.mvi.PulseContent
import jp.kaleidot725.pulse.mvi.PulseHost
import jp.kaleidot725.pulse.navigation.rememberPulseContainer
import jp.kaleidot725.pulse.navigation.rememberPulseViewModel
import org.koin.core.context.GlobalContext
import org.koin.core.parameter.parametersOf

@Composable
fun SettingHost() {
    val koin = GlobalContext.get()
    val viewModel = rememberPulseViewModel { koin.get<SettingStateHolder>() }
    val container = rememberPulseContainer { koin.get<SettingContainer> { parametersOf(listOf(viewModel)) } }

    PulseHost(container = container) { _, _ ->
        PulseContent(viewModel = viewModel) { state, onAction ->
            SettingScreen(
                state = state,
                onAction = onAction,
            )
        }
    }
}
