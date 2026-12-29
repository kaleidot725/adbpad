package jp.kaleidot725.adbpad.feature.command.content.command

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.feature.command.content.command.section.CommandSection
import jp.kaleidot725.pulse.mvi.PulseContent
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.SplitPaneState

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun CommandContent(
    viewModel: CommandViewModel,
    splitterState: SplitPaneState,
) {
    PulseContent(viewModel = viewModel) { state, onAction ->
        CommandSection(
            state = state,
            onAction = onAction,
            splitterState = splitterState,
        )
    }
}
