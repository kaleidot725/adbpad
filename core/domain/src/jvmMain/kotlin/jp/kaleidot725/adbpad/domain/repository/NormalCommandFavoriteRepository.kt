package jp.kaleidot725.adbpad.domain.repository

import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.command.NormalCommand
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError

interface NormalCommandFavoriteRepository {
    suspend fun save(command: NormalCommand): Result<Unit, AdbPadError>

    suspend fun delete(command: NormalCommand): Result<Unit, AdbPadError>

    suspend fun getAll(): Result<List<String>, AdbPadError>
}
