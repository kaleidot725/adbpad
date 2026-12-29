package jp.kaleidot725.adbpad.domain.repository

import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.command.TextCommand
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError

interface TextCommandRepository {
    suspend fun getAllTextCommand(): Result<List<TextCommand>, AdbPadError>

    suspend fun addTextCommand(command: TextCommand): Result<Unit, AdbPadError>

    suspend fun updateTextCommandTitle(
        id: String,
        title: String,
    ): Result<Unit, AdbPadError>

    suspend fun updateTextCommandValue(
        id: String,
        value: String,
    ): Result<Unit, AdbPadError>

    suspend fun updateTextCommandOption(
        id: String,
        option: TextCommand.Option,
    ): Result<Unit, AdbPadError>

    suspend fun removeTextCommand(command: TextCommand): Result<Unit, AdbPadError>

    suspend fun sendCommand(
        device: Device,
        command: TextCommand,
        onStart: suspend () -> Unit,
        onComplete: suspend () -> Unit,
        onFailed: suspend () -> Unit,
    )

    fun clear()
}
