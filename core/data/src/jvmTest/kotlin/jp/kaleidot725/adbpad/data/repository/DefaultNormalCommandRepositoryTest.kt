package jp.kaleidot725.adbpad.data.repository

import jp.kaleidot725.adbpad.data.local.AdbClient
import jp.kaleidot725.adbpad.data.model.ShellOutput
import jp.kaleidot725.adbpad.domain.model.command.NormalCommand
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DefaultNormalCommandRepositoryTest {
    private val device = Device("emulator-5554", "Pixel", DeviceState.DEVICE)

    @Test
    fun `sendCommand reports running state during execution and completes with output`() =
        runBlocking {
            val executed = mutableListOf<String>()
            val fakeAdb =
                object : AdbClient() {
                    override fun shell(
                        serial: String,
                        command: String,
                    ): ShellOutput {
                        executed.add(command)
                        return ShellOutput(ByteArray(0), "ok", "", 0)
                    }
                }
            val repository = DefaultNormalCommandRepository(fakeAdb)
            var wasRunningOnStart = false
            var completedOutput: String? = null

            repository.sendCommand(
                device = device,
                command = NormalCommand.WifiAndDataOn(),
                onStart = {
                    val commands = repository.getCommands().value
                    wasRunningOnStart = commands.filterIsInstance<NormalCommand.WifiAndDataOn>().first().isRunning
                },
                onComplete = { _, output -> completedOutput = output },
                onFailed = { _, _ -> error("Should not fail") },
            )

            assertTrue(wasRunningOnStart)
            assertEquals(listOf("svc wifi enable", "svc data enable"), executed)
            assertEquals("ok\nok", completedOutput)
            assertFalse(
                repository
                    .getCommands()
                    .value
                    .filterIsInstance<NormalCommand.WifiAndDataOn>()
                    .first()
                    .isRunning,
            )
        }

    @Test
    fun `sendCommand stops on non-zero exit code and calls onFailed`() =
        runBlocking {
            val executed = mutableListOf<String>()
            val fakeAdb =
                object : AdbClient() {
                    override fun shell(
                        serial: String,
                        command: String,
                    ): ShellOutput {
                        executed.add(command)
                        return ShellOutput(ByteArray(0), "", "permission denied", 1)
                    }
                }
            val repository = DefaultNormalCommandRepository(fakeAdb)
            var failedOutput: String? = null

            repository.sendCommand(
                device = device,
                command = NormalCommand.WifiAndDataOn(),
                onStart = {},
                onComplete = { _, _ -> error("Should not complete") },
                onFailed = { _, output -> failedOutput = output },
            )

            assertEquals(listOf("svc wifi enable"), executed)
            assertEquals("permission denied", failedOutput)
            assertFalse(
                repository
                    .getCommands()
                    .value
                    .filterIsInstance<NormalCommand.WifiAndDataOn>()
                    .first()
                    .isRunning,
            )
        }
}
