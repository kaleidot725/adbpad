package jp.kaleidot725.adbpad.feature.appmanager

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.ui.screen.app.AppScreen
import jp.kaleidot725.adbpad.ui.screen.app.AppStateHolder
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
fun AppManagerHost(
    splitterState: SplitPaneState,
    rightSplitterState: SplitPaneState,
) {
    val koin = GlobalContext.get()
    val viewModel = rememberPulseViewModel { koin.get<AppStateHolder>() }
    val container = rememberPulseContainer { koin.get<AppManagerContainer> { parametersOf(listOf(viewModel)) } }

    PulseHost(container = container) { _, _ ->
        PulseContent(viewModel = viewModel) { state, onAction ->
            AppScreen(
                state = state,
                onAction = onAction,
                splitterState = splitterState,
                rightSplitterState = rightSplitterState,
            )
        }
    }
}
