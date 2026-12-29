package jp.kaleidot725.adbpad.data.repository

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.data.local.AdbClient
import jp.kaleidot725.adbpad.data.local.NormalCommandShellMapper
import jp.kaleidot725.adbpad.data.local.TextCommandFileCreator
import jp.kaleidot725.adbpad.domain.model.command.KeyCommand
import jp.kaleidot725.adbpad.domain.model.command.TextCommand
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.repository.TextCommandRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class DefaultTextCommandRepository(
    private val adbClient: AdbClient,
) : TextCommandRepository {
    private val runningCommands: MutableSet<TextCommand> = mutableSetOf()
    private val lock: Any = Any()

    override suspend fun getAllTextCommand(): Result<List<TextCommand>, AdbPadError> =
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                val setting = TextCommandFileCreator.load()
                val commands =
                    setting.values.map { text ->
                        text.copy(isRunning = runningCommands.any { it.id == text.id })
                    }
                Ok(commands)
            }
        }

    override suspend fun addTextCommand(command: TextCommand): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                val oldSetting = TextCommandFileCreator.load()
                val newCommand = command.copy(lastModified = System.currentTimeMillis())
                val newInputTexts = oldSetting.values.toMutableList().apply { add(newCommand) }
                val newSetting = oldSetting.copy(values = newInputTexts)
                if (TextCommandFileCreator.save(newSetting)) {
                    Ok(Unit)
                } else {
                    Err(AdbPadError.Io("Failed to add text command"))
                }
            }
        }

    override suspend fun removeTextCommand(command: TextCommand): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                val oldSetting = TextCommandFileCreator.load()
                val newInputTexts = oldSetting.values.filterNot { it.id == command.id }
                val newSetting = oldSetting.copy(values = newInputTexts)
                if (TextCommandFileCreator.save(newSetting)) {
                    Ok(Unit)
                } else {
                    Err(AdbPadError.Io("Failed to remove text command"))
                }
            }
        }

    override suspend fun updateTextCommandTitle(
        id: String,
        title: String,
    ): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                val oldSetting = TextCommandFileCreator.load()
                val targetIndex = oldSetting.values.indexOfFirst { it.id == id }
                val target =
                    oldSetting.values.getOrNull(targetIndex)
                        ?: return@withContext Err(AdbPadError.NotFound("TextCommand not found"))
                val newTarget = target.copy(title = title, lastModified = System.currentTimeMillis())
                val newCommands = oldSetting.values.toMutableList()
                newCommands[targetIndex] = newTarget
                if (TextCommandFileCreator.save(oldSetting.copy(values = newCommands))) {
                    Ok(Unit)
                } else {
                    Err(AdbPadError.Io("Failed to update text command title"))
                }
            }
        }

    override suspend fun updateTextCommandValue(
        id: String,
        value: String,
    ): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                val oldSetting = TextCommandFileCreator.load()
                val targetIndex = oldSetting.values.indexOfFirst { it.id == id }
                val target =
                    oldSetting.values.getOrNull(targetIndex)
                        ?: return@withContext Err(AdbPadError.NotFound("TextCommand not found"))
                val newTarget = target.copy(text = value, lastModified = System.currentTimeMillis())
                val newCommands = oldSetting.values.toMutableList()
                newCommands[targetIndex] = newTarget
                if (TextCommandFileCreator.save(oldSetting.copy(values = newCommands))) {
                    Ok(Unit)
                } else {
                    Err(AdbPadError.Io("Failed to update text command value"))
                }
            }
        }

    override suspend fun updateTextCommandOption(
        id: String,
        option: TextCommand.Option,
    ): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                val oldSetting = TextCommandFileCreator.load()
                val targetIndex = oldSetting.values.indexOfFirst { it.id == id }
                val target =
                    oldSetting.values.getOrNull(targetIndex)
                        ?: return@withContext Err(AdbPadError.NotFound("TextCommand not found"))
                val newTarget = target.copy(option = option, lastModified = System.currentTimeMillis())
                val newCommands = oldSetting.values.toMutableList()
                newCommands[targetIndex] = newTarget
                if (TextCommandFileCreator.save(oldSetting.copy(values = newCommands))) {
                    Ok(Unit)
                } else {
                    Err(AdbPadError.Io("Failed to update text command option"))
                }
            }
        }

    override suspend fun sendCommand(
        device: Device,
        command: TextCommand,
        onStart: suspend () -> Unit,
        onComplete: suspend () -> Unit,
        onFailed: suspend () -> Unit,
    ) {
        withContext(Dispatchers.IO) {
            try {
                synchronized(lock) {
                    runningCommands.add(command)
                }
                onStart()
                delay(300)

                val shellCommands = NormalCommandShellMapper.toShellCommands(command)
                shellCommands.forEachIndexed { index, shellCommand ->
                    if (shellCommand.isNotEmpty()) {
                        val result = adbClient.shell(device.serial, shellCommand)
                        if (result.exitCode != 0) {
                            synchronized(lock) {
                                runningCommands.remove(command)
                            }
                            onFailed()
                            return@withContext
                        }
                    }

                    if (shellCommands.lastIndex != index) {
                        val keyCode =
                            when (command.option) {
                                TextCommand.Option.SendWithTab -> 61
                                TextCommand.Option.SendWithNewLine -> 66
                            }
                        val keyShellCommand = NormalCommandShellMapper.toShellCommand(KeyCommand(keyCode))
                        val keyResult = adbClient.shell(device.serial, keyShellCommand)
                        if (keyResult.exitCode != 0) {
                            synchronized(lock) {
                                runningCommands.remove(command)
                            }
                            onFailed()
                            return@withContext
                        }
                    }
                }

                synchronized(lock) {
                    runningCommands.remove(command)
                }
                onComplete()
            } catch (e: CancellationException) {
                synchronized(lock) {
                    runningCommands.remove(command)
                }
                throw e
            } catch (_: Exception) {
                synchronized(lock) {
                    runningCommands.remove(command)
                }
                onFailed()
            }
        }
    }

    override fun clear() {
        synchronized(lock) {
            runningCommands.clear()
        }
    }
}
