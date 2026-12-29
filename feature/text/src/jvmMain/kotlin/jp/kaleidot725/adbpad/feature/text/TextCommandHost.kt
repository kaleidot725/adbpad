package jp.kaleidot725.adbpad.feature.text

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.feature.text.content.text.TextCommandContent
import jp.kaleidot725.adbpad.feature.text.content.text.TextCommandViewModel
import jp.kaleidot725.pulse.mvi.PulseHost
import jp.kaleidot725.pulse.navigation.rememberPulseContainer
import jp.kaleidot725.pulse.navigation.rememberPulseViewModel
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.SplitPaneState
import org.koin.core.context.GlobalContext
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun TextCommandHost(
    splitterState: SplitPaneState,
    rightSplitterState: SplitPaneState,
) {
    val koin = GlobalContext.get()
    val viewModel = rememberPulseViewModel { koin.get<TextCommandViewModel>() }
    val container = rememberPulseContainer { koin.get<TextCommandContainer> { parametersOf(listOf(viewModel)) } }

    PulseHost(container = container) { _, _ ->
        TextCommandContent(
            viewModel = viewModel,
            splitterState = splitterState,
            rightSplitterState = rightSplitterState,
        )
    }
}
