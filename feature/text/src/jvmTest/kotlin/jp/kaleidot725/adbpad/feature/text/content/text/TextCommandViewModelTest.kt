package jp.kaleidot725.adbpad.feature.text.content.text

import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.command.TextCommand
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.domain.repository.TextCommandRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TextCommandViewModelTest {
    @Test
    fun `validates ASCII input, navigates commands, deletes cleanly, and sends on selected device`() =
        runBlocking {
            val cmd1 = TextCommand(id = "1", title = "Alpha", text = "hello")
            val cmd2 = TextCommand(id = "2", title = "Beta", text = "world")
            val textRepo = FakeTextCommandRepository(mutableListOf(cmd1, cmd2))
            val deviceRepo = FakeDeviceRepository()
            val viewModel = TextCommandViewModel(textRepo, deviceRepo, FakeRefreshRepository())
            viewModel.onSetup()

            val device = Device("emulator-5554", "Pixel", DeviceState.DEVICE)
            deviceRepo.selectDevice(device)
            awaitCondition { viewModel.state.value.commands.size == 2 && viewModel.state.value.selectedDevice == device }
            assertEquals("1", viewModel.state.value.selectedCommandId)

            // Reject non-ASCII value
            viewModel.onAction(TextCommandAction.UpdateCommandText("1", "日本語"))
            delay(50)
            assertEquals(
                "hello",
                viewModel.state.value.selectedCommand
                    ?.text,
            )

            // Accept ASCII value
            viewModel.onAction(TextCommandAction.UpdateCommandText("1", "updated"))
            awaitCondition {
                viewModel.state.value.selectedCommand
                    ?.text == "updated"
            }

            // Navigate next & send
            viewModel.onAction(TextCommandAction.NextCommand)
            awaitCondition { viewModel.state.value.selectedCommandId == "2" }

            viewModel.onAction(TextCommandAction.SendTextCommand)
            awaitCondition { textRepo.sentCommandIds == listOf("2") }

            // Delete selected command falls back to remaining command
            viewModel.onAction(TextCommandAction.DeleteSelectedCommandText)
            awaitCondition { viewModel.state.value.commands.size == 1 }
            assertEquals("1", viewModel.state.value.selectedCommandId)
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

    private class FakeTextCommandRepository(
        val commands: MutableList<TextCommand>,
    ) : TextCommandRepository {
        val sentCommandIds = mutableListOf<String>()

        override suspend fun getAllTextCommand(): Result<List<TextCommand>, AdbPadError> = Ok(commands.toList())

        override suspend fun addTextCommand(command: TextCommand): Result<Unit, AdbPadError> {
            commands.add(command)
            return Ok(Unit)
        }

        override suspend fun removeTextCommand(command: TextCommand): Result<Unit, AdbPadError> {
            commands.removeAll { it.id == command.id }
            return Ok(Unit)
        }

        override suspend fun updateTextCommandTitle(
            id: String,
            title: String,
        ): Result<Unit, AdbPadError> {
            val idx = commands.indexOfFirst { it.id == id }
            if (idx >= 0) commands[idx] = commands[idx].copy(title = title)
            return Ok(Unit)
        }

        override suspend fun updateTextCommandValue(
            id: String,
            value: String,
        ): Result<Unit, AdbPadError> {
            val idx = commands.indexOfFirst { it.id == id }
            if (idx >= 0) commands[idx] = commands[idx].copy(text = value)
            return Ok(Unit)
        }

        override suspend fun updateTextCommandOption(
            id: String,
            option: TextCommand.Option,
        ): Result<Unit, AdbPadError> {
            val idx = commands.indexOfFirst { it.id == id }
            if (idx >= 0) commands[idx] = commands[idx].copy(option = option)
            return Ok(Unit)
        }

        override suspend fun sendCommand(
            device: Device,
            command: TextCommand,
            onStart: suspend () -> Unit,
            onComplete: suspend () -> Unit,
            onFailed: suspend () -> Unit,
        ) {
            onStart()
            sentCommandIds.add(command.id)
            onComplete()
        }

        override fun clear() {}
    }

    private class FakeRefreshRepository : AppRefreshRepository {
        override val refreshEvents: Flow<Unit> = MutableSharedFlow(extraBufferCapacity = 1)

        override fun triggerRefresh() {}
    }
}
