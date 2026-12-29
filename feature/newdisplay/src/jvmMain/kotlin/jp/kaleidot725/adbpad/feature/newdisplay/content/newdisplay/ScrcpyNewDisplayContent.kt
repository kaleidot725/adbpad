package jp.kaleidot725.adbpad.feature.newdisplay.content.newdisplay

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.feature.newdisplay.content.newdisplay.section.ScrcpyNewDisplaySection
import jp.kaleidot725.pulse.mvi.PulseContent
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.SplitPaneState

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun ScrcpyNewDisplayContent(
    viewModel: ScrcpyNewDisplayViewModel,
    splitterState: SplitPaneState,
    rightSplitterState: SplitPaneState,
) {
    PulseContent(viewModel = viewModel) { state, onAction ->
        ScrcpyNewDisplaySection(
            state = state,
            onAction = onAction,
            splitterState = splitterState,
            rightSplitterState = rightSplitterState,
        )
    }
}
