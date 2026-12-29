package jp.kaleidot725.adbpad.feature.command.content.command

import jp.kaleidot725.adbpad.domain.model.command.CommandExecutionHistory
import jp.kaleidot725.adbpad.domain.model.command.NormalCommand
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.domain.repository.NormalCommandOutputRepository
import jp.kaleidot725.adbpad.domain.repository.NormalCommandRepository
import jp.kaleidot725.adbpad.domain.usecase.GetNormalCommandGroupUseCase
import jp.kaleidot725.adbpad.domain.usecase.ToggleNormalCommandFavoriteUseCase
import jp.kaleidot725.adbpad.feature.command.CommandBroadcast
import jp.kaleidot725.adbpad.feature.command.CommandUnicast
import jp.kaleidot725.pulse.mvi.PulseViewModel
import kotlinx.coroutines.launch

class CommandViewModel(
    private val getNormalCommandGroupUseCase: GetNormalCommandGroupUseCase,
    private val toggleNormalCommandFavoriteUseCase: ToggleNormalCommandFavoriteUseCase,
    private val normalCommandRepository: NormalCommandRepository,
    private val deviceRepository: DeviceRepository,
    private val normalCommandOutputRepository: NormalCommandOutputRepository,
    private val appRefreshRepository: AppRefreshRepository,
) : PulseViewModel<CommandState, CommandAction, CommandEvent, CommandBroadcast, CommandUnicast>(
        initialUiState = CommandState(),
    ) {
    override fun onSetup() {
        coroutineScope.launch {
            deviceRepository.selectedDevice.collect { device ->
                update { copy(selectedDevice = device) }
            }
        }
        coroutineScope.launch {
            refreshCommands()
        }
        coroutineScope.launch {
            normalCommandOutputRepository.executionHistory.collect { history ->
                update { copy(executionHistory = history) }
            }
        }
        coroutineScope.launch {
            appRefreshRepository.refreshEvents.collect {
                refreshCommands()
            }
        }
    }

    override fun onAction(uiAction: CommandAction) {
        coroutineScope.launch {
            when (uiAction) {
                is CommandAction.ClickCategoryTab -> update { copy(filtered = uiAction.category) }
                is CommandAction.ExecuteCommand -> executeCommand(uiAction.command)
                is CommandAction.ToggleFavorite -> toggleFavorite(uiAction.command)
                CommandAction.ToggleLayoutMode -> toggleLayoutMode()
            }
        }
    }

    override fun onReceive(broadcast: CommandBroadcast) {
        coroutineScope.launch {
            refreshCommands()
        }
    }

    private suspend fun refreshCommands() {
        val commands = getNormalCommandGroupUseCase()
        update { copy(commands = commands) }
    }

    private suspend fun toggleFavorite(command: NormalCommand) {
        toggleNormalCommandFavoriteUseCase(command)
        refreshCommands()
    }

    private suspend fun executeCommand(command: NormalCommand) {
        val selectedDevice = state.value.selectedDevice ?: return
        normalCommandRepository.sendCommand(
            device = selectedDevice,
            command = command,
            onStart = { refreshCommands() },
            onComplete = { formattedCommand, output ->
                normalCommandOutputRepository.setExecutionHistory(CommandExecutionHistory(formattedCommand, output))
                refreshCommands()
            },
            onFailed = { formattedCommand, output ->
                normalCommandOutputRepository.setExecutionHistory(CommandExecutionHistory(formattedCommand, output))
                refreshCommands()
            },
        )
    }

    private fun toggleLayoutMode() {
        update {
            val newMode =
                when (layoutMode) {
                    CommandLayoutMode.CARD -> CommandLayoutMode.LIST
                    CommandLayoutMode.LIST -> CommandLayoutMode.CARD
                }
            copy(layoutMode = newMode)
        }
    }
}
