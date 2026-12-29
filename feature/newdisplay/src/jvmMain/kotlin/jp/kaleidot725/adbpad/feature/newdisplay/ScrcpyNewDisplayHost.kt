package jp.kaleidot725.adbpad.feature.newdisplay

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.ui.screen.newdisplay.ScrcpyNewDisplayScreen
import jp.kaleidot725.adbpad.ui.screen.newdisplay.ScrcpyNewDisplayStateHolder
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
fun ScrcpyNewDisplayHost(
    splitterState: SplitPaneState,
    rightSplitterState: SplitPaneState,
) {
    val koin = GlobalContext.get()
    val viewModel = rememberPulseViewModel { koin.get<ScrcpyNewDisplayStateHolder>() }
    val container = rememberPulseContainer { koin.get<ScrcpyNewDisplayContainer> { parametersOf(listOf(viewModel)) } }

    PulseHost(container = container) { _, _ ->
        PulseContent(viewModel = viewModel) { state, onAction ->
            ScrcpyNewDisplayScreen(
                state = state,
                onAction = onAction,
                splitterState = splitterState,
                rightSplitterState = rightSplitterState,
            )
        }
    }
}
