package jp.kaleidot725.adbpad.feature.screenshot

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.ui.screen.screenshot.ScreenshotScreen
import jp.kaleidot725.adbpad.ui.screen.screenshot.ScreenshotStateHolder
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
fun ScreenshotHost(
    splitterState: SplitPaneState,
    rightSplitterState: SplitPaneState,
) {
    val koin = GlobalContext.get()
    val viewModel = rememberPulseViewModel { koin.get<ScreenshotStateHolder>() }
    val container = rememberPulseContainer { koin.get<ScreenshotContainer> { parametersOf(listOf(viewModel)) } }

    PulseHost(container = container) { _, _ ->
        PulseContent(viewModel = viewModel) { state, onAction ->
            ScreenshotScreen(
                state = state,
                onAction = onAction,
                screenshotSplitPaneState = splitterState,
                rightSplitterState = rightSplitterState,
            )
        }
    }
}
