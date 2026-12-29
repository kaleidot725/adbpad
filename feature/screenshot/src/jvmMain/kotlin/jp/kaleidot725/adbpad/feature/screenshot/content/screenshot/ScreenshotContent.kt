package jp.kaleidot725.adbpad.feature.screenshot.content.screenshot

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.feature.screenshot.content.screenshot.section.ScreenshotSection
import jp.kaleidot725.pulse.mvi.PulseContent
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.SplitPaneState

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun ScreenshotContent(
    viewModel: ScreenshotViewModel,
    splitterState: SplitPaneState,
    rightSplitterState: SplitPaneState,
) {
    PulseContent(viewModel = viewModel) { state, onAction ->
        ScreenshotSection(
            state = state,
            onAction = onAction,
            splitterState = splitterState,
            rightSplitterState = rightSplitterState,
        )
    }
}
