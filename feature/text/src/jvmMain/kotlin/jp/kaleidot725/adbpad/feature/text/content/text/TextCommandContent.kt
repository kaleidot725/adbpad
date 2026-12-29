package jp.kaleidot725.adbpad.feature.text.content.text

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.feature.text.content.text.section.TextCommandSection
import jp.kaleidot725.pulse.mvi.PulseContent
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.SplitPaneState

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun TextCommandContent(
    viewModel: TextCommandViewModel,
    splitterState: SplitPaneState,
    rightSplitterState: SplitPaneState,
) {
    PulseContent(viewModel = viewModel) { state, onAction ->
        TextCommandSection(
            state = state,
            onAction = onAction,
            splitterState = splitterState,
            rightSplitterState = rightSplitterState,
        )
    }
}
