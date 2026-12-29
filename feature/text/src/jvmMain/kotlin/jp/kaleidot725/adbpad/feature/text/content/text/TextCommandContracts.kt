package jp.kaleidot725.adbpad.feature.text.content.text

import jp.kaleidot725.adbpad.domain.model.command.TextCommand
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.sort.SortType
import jp.kaleidot725.pulse.mvi.PulseAction
import jp.kaleidot725.pulse.mvi.PulseEvent
import jp.kaleidot725.pulse.mvi.PulseState

data class TextCommandState(
    val selectedCommandId: String? = null,
    val commands: List<TextCommand> = emptyList(),
    val userInputText: String = "",
    val isSendingUserInputText: Boolean = false,
    val selectedDevice: Device? = null,
    val isSendingTab: Boolean = false,
    val searchText: String = "",
    val sortType: SortType = SortType.SORT_BY_NAME_ASC,
) : PulseState {
    val selectedCommand: TextCommand? = commands.firstOrNull { it.id == selectedCommandId }
    val canSend: Boolean = selectedDevice != null
    val selectedTextCommandOption: TextCommand.Option
        get() = selectedCommand?.option ?: TextCommand.Option.SendWithTab
}

sealed class TextCommandAction : PulseAction {
    data class UpdateSearchText(
        val text: String,
    ) : TextCommandAction()

    data object AddNewText : TextCommandAction()

    data class UpdateSortType(
        val type: SortType,
    ) : TextCommandAction()

    data class UpdateCommandTitle(
        val id: String,
        val value: String,
    ) : TextCommandAction()

    data class UpdateCommandText(
        val id: String,
        val value: String,
    ) : TextCommandAction()

    data object SendTextCommand : TextCommandAction()

    data object DeleteSelectedCommandText : TextCommandAction()

    data class DeleteCommandText(
        val command: TextCommand,
    ) : TextCommandAction()

    data object NextCommand : TextCommandAction()

    data class SelectCommand(
        val command: TextCommand,
    ) : TextCommandAction()

    data object PreviousCommand : TextCommandAction()

    data class UpdateTextCommandOption(
        val value: TextCommand.Option,
    ) : TextCommandAction()
}

data object TextCommandEvent : PulseEvent
