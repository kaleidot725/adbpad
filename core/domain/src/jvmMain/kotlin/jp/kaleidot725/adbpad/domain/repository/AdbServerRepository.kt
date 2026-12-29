package jp.kaleidot725.adbpad.domain.repository

import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError

interface AdbServerRepository {
    suspend fun startServer(): Result<Unit, AdbPadError>

    suspend fun restartServer(
        oldServerPort: Int,
        oldAdbDirectory: String,
    ): Result<Unit, AdbPadError>
}
