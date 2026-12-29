package jp.kaleidot725.adbpad.feature.command.content.command.section

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.domain.model.command.NormalCommand
import jp.kaleidot725.adbpad.domain.model.command.NormalCommandCategory
import jp.kaleidot725.adbpad.domain.model.command.NormalCommandGroup
import jp.kaleidot725.adbpad.feature.command.content.command.CommandAction
import jp.kaleidot725.adbpad.feature.command.content.command.CommandLayoutMode
import jp.kaleidot725.adbpad.feature.command.content.command.CommandState
import jp.kaleidot725.adbpad.feature.command.content.command.component.CommandLayoutToggle
import jp.kaleidot725.adbpad.feature.command.content.command.component.CommandList
import jp.kaleidot725.adbpad.feature.command.content.command.component.CommandOutput
import jp.kaleidot725.adbpad.feature.command.content.command.component.CommandTab
import jp.kaleidot725.adbpad.ui.layout.VerticalPaneLayout
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.SplitPaneState
import org.jetbrains.compose.splitpane.rememberSplitPaneState

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun CommandSection(
    state: CommandState,
    onAction: (CommandAction) -> Unit,
    splitterState: SplitPaneState,
) {
    VerticalPaneLayout(
        splitterState = splitterState,
        top = {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier =
                        Modifier
                            .wrapContentHeight()
                            .padding(horizontal = 8.dp)
                            .padding(vertical = 4.dp),
                ) {
                    CommandTab(
                        filtered = state.filtered,
                        onClick = { onAction(CommandAction.ClickCategoryTab(it)) },
                        modifier = Modifier.weight(1f),
                    )

                    CommandLayoutToggle(
                        layoutMode = state.layoutMode,
                        onToggle = { onAction(CommandAction.ToggleLayoutMode) },
                    )
                }

                HorizontalDivider(color = UserColor.getSplitterColor())

                CommandList(
                    commands =
                        when (state.filtered) {
                            NormalCommandCategory.COM -> state.commands.communication
                            NormalCommandCategory.NAVIGATION -> state.commands.navigation
                            NormalCommandCategory.THEME -> state.commands.theme
                            NormalCommandCategory.DISPLAY -> state.commands.display
                            NormalCommandCategory.DEVICE -> state.commands.device
                            NormalCommandCategory.TIME -> state.commands.time
                            NormalCommandCategory.FAVORITE -> state.commands.favorite
                            NormalCommandCategory.ALL -> state.commands.all
                        },
                    canExecute = state.canExecuteCommand,
                    onExecute = { command -> onAction(CommandAction.ExecuteCommand(command)) },
                    onToggleFavorite = { command -> onAction(CommandAction.ToggleFavorite(command)) },
                    layoutMode = state.layoutMode,
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                )
            }
        },
        bottom = {
            CommandOutput(
                executionHistory = state.executionHistory,
                modifier = Modifier.fillMaxSize(),
            )
        },
    )
}

@OptIn(ExperimentalSplitPaneApi::class)
@Preview
@Composable
private fun CommandSection_Preview() {
    AdbPadTheme {
        CommandSection(
            state =
                CommandState(
                    commands =
                        NormalCommandGroup(
                            all = listOf(NormalCommand.DarkThemeOn(), NormalCommand.DarkThemeOff(), NormalCommand.WifiOn()),
                            communication = listOf(NormalCommand.WifiOn()),
                            navigation = emptyList(),
                            theme = listOf(NormalCommand.DarkThemeOn(), NormalCommand.DarkThemeOff()),
                            display = emptyList(),
                            device = emptyList(),
                            time = emptyList(),
                            favorite = emptyList(),
                        ),
                    layoutMode = CommandLayoutMode.CARD,
                ),
            onAction = {},
            splitterState = rememberSplitPaneState(initialPositionPercentage = 0.7f),
        )
    }
}
