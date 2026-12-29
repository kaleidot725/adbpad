package jp.kaleidot725.adbpad.feature.newdisplay

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.feature.newdisplay.content.newdisplay.ScrcpyNewDisplayContent
import jp.kaleidot725.adbpad.feature.newdisplay.content.newdisplay.ScrcpyNewDisplayViewModel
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
    val viewModel = rememberPulseViewModel { koin.get<ScrcpyNewDisplayViewModel>() }
    val container = rememberPulseContainer { koin.get<ScrcpyNewDisplayContainer> { parametersOf(listOf(viewModel)) } }

    PulseHost(container = container) { _, _ ->
        ScrcpyNewDisplayContent(
            viewModel = viewModel,
            splitterState = splitterState,
            rightSplitterState = rightSplitterState,
        )
    }
}
