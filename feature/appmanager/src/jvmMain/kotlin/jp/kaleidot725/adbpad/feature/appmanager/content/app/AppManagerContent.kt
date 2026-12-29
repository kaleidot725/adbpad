package jp.kaleidot725.adbpad.feature.appmanager.content.app

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.feature.appmanager.content.app.section.AppManagerSection
import jp.kaleidot725.pulse.mvi.PulseContent
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.SplitPaneState

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun AppManagerContent(
    viewModel: AppManagerViewModel,
    splitterState: SplitPaneState,
    rightSplitterState: SplitPaneState,
) {
    PulseContent(viewModel = viewModel) { state, onAction ->
        AppManagerSection(
            state = state,
            onAction = onAction,
            splitterState = splitterState,
            rightSplitterState = rightSplitterState,
        )
    }
}
