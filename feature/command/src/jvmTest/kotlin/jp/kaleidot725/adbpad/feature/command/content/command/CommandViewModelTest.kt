package jp.kaleidot725.adbpad.feature.command.content.command

import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.command.CommandExecutionHistory
import jp.kaleidot725.adbpad.domain.model.command.NormalCommand
import jp.kaleidot725.adbpad.domain.model.command.NormalCommandCategory
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.domain.repository.NormalCommandFavoriteRepository
import jp.kaleidot725.adbpad.domain.repository.NormalCommandOutputRepository
import jp.kaleidot725.adbpad.domain.repository.NormalCommandRepository
import jp.kaleidot725.adbpad.domain.usecase.GetNormalCommandGroupUseCase
import jp.kaleidot725.adbpad.domain.usecase.ToggleNormalCommandFavoriteUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CommandViewModelTest {
    @Test
    fun `executes command on selected device, toggles favorites, category, and layout mode`() =
        runBlocking {
            val deviceRepo = FakeDeviceRepository()
            val normalRepo = FakeNormalCommandRepository()
            val favoriteRepo = FakeFavoriteRepository()
            val outputRepo = FakeOutputRepository()
            val viewModel =
                CommandViewModel(
                    getNormalCommandGroupUseCase = GetNormalCommandGroupUseCase(normalRepo, favoriteRepo),
                    toggleNormalCommandFavoriteUseCase = ToggleNormalCommandFavoriteUseCase(favoriteRepo),
                    normalCommandRepository = normalRepo,
                    deviceRepository = deviceRepo,
                    normalCommandOutputRepository = outputRepo,
                    appRefreshRepository = FakeRefreshRepository(),
                )
            viewModel.onSetup()

            val device = Device("emulator-5554", "Pixel", DeviceState.DEVICE)
            deviceRepo.selectDevice(device)
            awaitCondition {
                viewModel.state.value.selectedDevice == device &&
                    viewModel.state.value.commands.all
                        .isNotEmpty()
            }

            val command = NormalCommand.WifiOn()
            viewModel.onAction(CommandAction.ToggleFavorite(command))
            awaitCondition {
                viewModel.state.value.commands.favorite
                    .any { it.favoriteKey == command.favoriteKey }
            }

            viewModel.onAction(CommandAction.ClickCategoryTab(NormalCommandCategory.FAVORITE))
            awaitCondition { viewModel.state.value.filtered == NormalCommandCategory.FAVORITE }

            viewModel.onAction(CommandAction.ToggleLayoutMode)
            awaitCondition { viewModel.state.value.layoutMode == CommandLayoutMode.LIST }

            viewModel.onAction(CommandAction.ExecuteCommand(command))
            awaitCondition {
                viewModel.state.value.executionHistory
                    ?.output == "Success"
            }
            assertEquals(
                "$ adb shell svc wifi enable",
                viewModel.state.value.executionHistory
                    ?.command,
            )
        }

    private suspend fun awaitCondition(
        timeoutMs: Long = 2000L,
        predicate: () -> Boolean,
    ) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (!predicate() && System.currentTimeMillis() < deadline) {
            delay(10)
        }
        assertTrue(predicate(), "Timed out waiting for expected state")
    }

    private class FakeDeviceRepository : DeviceRepository {
        private val flow = MutableSharedFlow<Device?>(replay = 1)
        override val selectedDevice: Flow<Device?> = flow

        override suspend fun selectDevice(device: Device?): Result<Unit, AdbPadError> {
            flow.emit(device)
            return Ok(Unit)
        }

        override suspend fun updateDevices(): Result<List<Device>, AdbPadError> = Ok(emptyList())
    }

    private class FakeNormalCommandRepository : NormalCommandRepository {
        override fun getCommands(): Result<List<NormalCommand>, AdbPadError> =
            Ok(listOf(NormalCommand.WifiOn(), NormalCommand.DarkThemeOn()))

        override suspend fun sendCommand(
            device: Device,
            command: NormalCommand,
            onStart: suspend () -> Unit,
            onComplete: suspend (command: String, output: String) -> Unit,
            onFailed: suspend (command: String, output: String) -> Unit,
        ) {
            onStart()
            onComplete("$ adb shell svc wifi enable", "Success")
        }

        override fun clear() {}
    }

    private class FakeFavoriteRepository : NormalCommandFavoriteRepository {
        private val keys = mutableSetOf<String>()

        override suspend fun getAll(): Result<List<String>, AdbPadError> = Ok(keys.toList())

        override suspend fun save(command: NormalCommand): Result<Unit, AdbPadError> {
            keys.add(command.favoriteKey)
            return Ok(Unit)
        }

        override suspend fun delete(command: NormalCommand): Result<Unit, AdbPadError> {
            keys.remove(command.favoriteKey)
            return Ok(Unit)
        }
    }

    private class FakeOutputRepository : NormalCommandOutputRepository {
        private val _executionHistory = MutableStateFlow<CommandExecutionHistory?>(null)
        override val executionHistory: StateFlow<CommandExecutionHistory?> = _executionHistory

        override suspend fun setExecutionHistory(history: CommandExecutionHistory) {
            _executionHistory.value = history
        }

        override fun clear() {
            _executionHistory.value = null
        }
    }

    private class FakeRefreshRepository : AppRefreshRepository {
        override val refreshEvents: Flow<Unit> = MutableSharedFlow(extraBufferCapacity = 1)

        override fun triggerRefresh() {}
    }
}
