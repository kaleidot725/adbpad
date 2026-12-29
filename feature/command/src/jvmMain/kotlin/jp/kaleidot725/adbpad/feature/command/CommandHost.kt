package jp.kaleidot725.adbpad.feature.command

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.ui.screen.CommandScreen
import jp.kaleidot725.adbpad.ui.screen.command.CommandStateHolder
import jp.kaleidot725.pulse.mvi.PulseContent
import jp.kaleidot725.pulse.mvi.PulseHost
import jp.kaleidot725.pulse.navigation.rememberPulseContainer
import jp.kaleidot725.pulse.navigation.rememberPulseViewModel
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.SplitPaneState
import org.koin.core.context.GlobalContext
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun CommandHost(splitterState: SplitPaneState) {
    val koin = GlobalContext.get()
    val viewModel = rememberPulseViewModel { koin.get<CommandStateHolder>() }
    val container = rememberPulseContainer { koin.get<CommandContainer> { parametersOf(listOf(viewModel)) } }

    PulseHost(container = container) { _, _ ->
        PulseContent(viewModel = viewModel) { state, onAction ->
            CommandScreen(
                state = state,
                onAction = onAction,
                splitterState = splitterState,
            )
        }
    }
}
