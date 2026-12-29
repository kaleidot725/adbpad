package jp.kaleidot725.adbpad.feature.text.content.text

import com.github.michaelbull.result.getOr
import jp.kaleidot725.adbpad.domain.model.command.TextCommand
import jp.kaleidot725.adbpad.domain.model.sort.SortType
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.domain.repository.TextCommandRepository
import jp.kaleidot725.adbpad.feature.text.TextCommandBroadcast
import jp.kaleidot725.adbpad.feature.text.TextCommandUnicast
import jp.kaleidot725.pulse.mvi.PulseViewModel
import kotlinx.coroutines.launch

class TextCommandViewModel(
    private val textCommandRepository: TextCommandRepository,
    private val deviceRepository: DeviceRepository,
    private val appRefreshRepository: AppRefreshRepository,
) : PulseViewModel<TextCommandState, TextCommandAction, TextCommandEvent, TextCommandBroadcast, TextCommandUnicast>(
        initialUiState = TextCommandState(),
    ) {
    private val ascii = (0..255).map { it.toChar() }

    override fun onSetup() {
        coroutineScope.launch {
            deviceRepository.selectedDevice.collect { device ->
                update { copy(selectedDevice = device) }
            }
        }
        coroutineScope.launch {
            refreshCommands(preserveSelection = true)
        }
        coroutineScope.launch {
            appRefreshRepository.refreshEvents.collect {
                refreshCommands(preserveSelection = true)
            }
        }
    }

    override fun onAction(uiAction: TextCommandAction) {
        coroutineScope.launch {
            when (uiAction) {
                TextCommandAction.DeleteSelectedCommandText -> deleteInputText()
                is TextCommandAction.DeleteCommandText -> deleteCommandText(uiAction.command)
                TextCommandAction.SendTextCommand -> sendTextCommand()
                TextCommandAction.NextCommand -> nextCommand()
                TextCommandAction.PreviousCommand -> previousCommand()
                is TextCommandAction.SelectCommand -> selectCommand(uiAction.command)
                TextCommandAction.AddNewText -> addNewTextCommand()
                is TextCommandAction.UpdateSearchText -> updateSearchText(uiAction.text)
                is TextCommandAction.UpdateCommandText -> updateTextCommandValue(uiAction.id, uiAction.value)
                is TextCommandAction.UpdateCommandTitle -> updateTextCommandTitle(uiAction.id, uiAction.value)
                is TextCommandAction.UpdateTextCommandOption -> updateTextCommandOption(uiAction.value)
                is TextCommandAction.UpdateSortType -> updateSortType(uiAction.type)
            }
        }
    }

    override fun onReceive(broadcast: TextCommandBroadcast) {
        coroutineScope.launch {
            refreshCommands(preserveSelection = true)
        }
    }

    private suspend fun fetchFilteredCommands(
        searchText: String = currentState.searchText,
        sortType: SortType = currentState.sortType,
    ): List<TextCommand> {
        val all = textCommandRepository.getAllTextCommand().getOr(emptyList())
        val filtered =
            if (searchText.isBlank()) {
                all
            } else {
                all.filter { it.title.contains(searchText, ignoreCase = true) || it.text.contains(searchText, ignoreCase = true) }
            }
        return when (sortType) {
            SortType.SORT_BY_NAME_ASC -> filtered.sortedBy { it.title }
            SortType.SORT_BY_NAME_DESC -> filtered.sortedByDescending { it.title }
        }
    }

    private suspend fun refreshCommands(preserveSelection: Boolean = false) {
        val commands = fetchFilteredCommands()
        update {
            val nextSelectedId =
                if (preserveSelection) {
                    if (commands.any { it.id == selectedCommandId }) selectedCommandId else commands.firstOrNull()?.id
                } else {
                    selectedCommandId
                }
            copy(commands = commands, selectedCommandId = nextSelectedId)
        }
    }

    private suspend fun updateSearchText(searchText: String) {
        val commands = fetchFilteredCommands(searchText = searchText)
        update { copy(searchText = searchText, commands = commands) }
    }

    private suspend fun updateSortType(type: SortType) {
        val commands = fetchFilteredCommands(sortType = type)
        update { copy(sortType = type, commands = commands) }
    }

    private suspend fun updateTextCommandValue(
        id: String,
        value: String,
    ) {
        if (value.none { it !in ascii }) {
            textCommandRepository.updateTextCommandValue(id, value)
            refreshCommands()
        }
    }

    private suspend fun updateTextCommandTitle(
        id: String,
        value: String,
    ) {
        textCommandRepository.updateTextCommandTitle(id, value)
        refreshCommands()
    }

    private suspend fun sendTextCommand() {
        val selectedDevice = currentState.selectedDevice ?: return
        val selectedCommand = currentState.selectedCommand ?: return
        textCommandRepository.sendCommand(
            device = selectedDevice,
            command = selectedCommand,
            onStart = { refreshCommands() },
            onComplete = { refreshCommands() },
            onFailed = { refreshCommands() },
        )
    }

    private suspend fun addNewTextCommand() {
        val command = TextCommand(title = "", text = "")
        textCommandRepository.addTextCommand(command)
        val commands = fetchFilteredCommands()
        update { copy(commands = commands, selectedCommandId = command.id) }
    }

    private suspend fun deleteInputText() {
        val selectedCommand = currentState.selectedCommand ?: return
        deleteCommandText(selectedCommand)
    }

    private suspend fun deleteCommandText(command: TextCommand) {
        val commandIndex = currentState.commands.indexOf(command)
        textCommandRepository.removeTextCommand(command)
        val commands = fetchFilteredCommands()
        if (commands.isEmpty()) {
            update { copy(commands = commands, selectedCommandId = null) }
        } else if (command.id == currentState.selectedCommandId) {
            val newIndex = if (commands.getOrNull(commandIndex) == null) commands.lastIndex else commandIndex
            update { copy(commands = commands, selectedCommandId = commands[newIndex].id) }
        } else {
            update { copy(commands = commands) }
        }
    }

    private fun nextCommand() {
        val nextIndex = currentState.commands.indexOf(currentState.selectedCommand) + 1
        if (nextIndex in currentState.commands.indices) {
            update { copy(selectedCommandId = currentState.commands[nextIndex].id) }
        }
    }

    private fun previousCommand() {
        val previousIndex = currentState.commands.indexOf(currentState.selectedCommand) - 1
        if (previousIndex in currentState.commands.indices) {
            update { copy(selectedCommandId = currentState.commands[previousIndex].id) }
        }
    }

    private fun selectCommand(command: TextCommand) {
        update { copy(selectedCommandId = command.id) }
    }

    private suspend fun updateTextCommandOption(value: TextCommand.Option) {
        val selectedCommandId = currentState.selectedCommandId ?: return
        textCommandRepository.updateTextCommandOption(selectedCommandId, value)
        refreshCommands()
    }
}
