package jp.kaleidot725.adbpad.feature.command.content.command

import jp.kaleidot725.adbpad.domain.model.command.CommandExecutionHistory
import jp.kaleidot725.adbpad.domain.model.command.NormalCommand
import jp.kaleidot725.adbpad.domain.model.command.NormalCommandCategory
import jp.kaleidot725.adbpad.domain.model.command.NormalCommandGroup
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.pulse.mvi.PulseAction
import jp.kaleidot725.pulse.mvi.PulseEvent
import jp.kaleidot725.pulse.mvi.PulseState

enum class CommandLayoutMode {
    CARD,
    LIST,
}

data class CommandState(
    val commands: NormalCommandGroup = NormalCommandGroup.Empty,
    val filtered: NormalCommandCategory = NormalCommandCategory.ALL,
    val selectedDevice: Device? = null,
    val layoutMode: CommandLayoutMode = CommandLayoutMode.CARD,
    val executionHistory: CommandExecutionHistory? = null,
) : PulseState {
    val canExecuteCommand: Boolean get() = selectedDevice != null
}

sealed class CommandAction : PulseAction {
    data class ExecuteCommand(
        val command: NormalCommand,
    ) : CommandAction()

    data class ToggleFavorite(
        val command: NormalCommand,
    ) : CommandAction()

    data class ClickCategoryTab(
        val category: NormalCommandCategory,
    ) : CommandAction()

    data object ToggleLayoutMode : CommandAction()
}

data object CommandEvent : PulseEvent
