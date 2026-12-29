package jp.kaleidot725.adbpad.domain.repository

import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.command.NormalCommand
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError

interface NormalCommandRepository {
    fun getCommands(): Result<List<NormalCommand>, AdbPadError>

    suspend fun sendCommand(
        device: Device,
        command: NormalCommand,
        onStart: suspend () -> Unit,
        onComplete: suspend (command: String, output: String) -> Unit,
        onFailed: suspend (command: String, output: String) -> Unit,
    )

    fun clear()
}
