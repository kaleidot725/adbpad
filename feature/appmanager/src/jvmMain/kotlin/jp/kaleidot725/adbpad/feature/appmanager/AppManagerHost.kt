package jp.kaleidot725.adbpad.feature.appmanager

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.feature.appmanager.content.app.AppManagerContent
import jp.kaleidot725.adbpad.feature.appmanager.content.app.AppManagerViewModel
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
    val viewModel = rememberPulseViewModel { koin.get<AppManagerViewModel>() }
    val container = rememberPulseContainer { koin.get<AppManagerContainer> { parametersOf(listOf(viewModel)) } }

    PulseHost(container = container) { _, _ ->
        AppManagerContent(
            viewModel = viewModel,
            splitterState = splitterState,
            rightSplitterState = rightSplitterState,
        )
    }
}
