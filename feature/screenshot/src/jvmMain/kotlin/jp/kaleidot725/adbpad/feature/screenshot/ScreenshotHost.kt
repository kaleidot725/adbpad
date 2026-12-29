package jp.kaleidot725.adbpad.feature.screenshot

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.feature.screenshot.content.screenshot.ScreenshotContent
import jp.kaleidot725.adbpad.feature.screenshot.content.screenshot.ScreenshotViewModel
import jp.kaleidot725.pulse.mvi.PulseHost
import jp.kaleidot725.pulse.navigation.rememberPulseContainer
import jp.kaleidot725.pulse.navigation.rememberPulseViewModel
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.SplitPaneState
import org.koin.core.context.GlobalContext
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun ScreenshotHost(
    splitterState: SplitPaneState,
    rightSplitterState: SplitPaneState,
) {
    val koin = GlobalContext.get()
    val viewModel = rememberPulseViewModel { koin.get<ScreenshotViewModel>() }
    val container = rememberPulseContainer { koin.get<ScreenshotContainer> { parametersOf(listOf(viewModel)) } }

    PulseHost(container = container) { _, _ ->
        ScreenshotContent(
            viewModel = viewModel,
            splitterState = splitterState,
            rightSplitterState = rightSplitterState,
        )
    }
}
