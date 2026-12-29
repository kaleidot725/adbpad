package jp.kaleidot725.adbpad.data.repository

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.data.local.NormalCommandFavoriteFileCreator
import jp.kaleidot725.adbpad.domain.model.command.NormalCommand
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.repository.NormalCommandFavoriteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DefaultNormalCommandFavoriteRepository : NormalCommandFavoriteRepository {
    override suspend fun save(command: NormalCommand): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            val current = NormalCommandFavoriteFileCreator.load().toMutableSet()
            current.add(command.favoriteKey)
            val saved = NormalCommandFavoriteFileCreator.save(current.toList())
            if (saved) Ok(Unit) else Err(AdbPadError.Io("Failed to save favorite command"))
        }

    override suspend fun delete(command: NormalCommand): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            val current = NormalCommandFavoriteFileCreator.load().toMutableSet()
            current.remove(command.favoriteKey)
            val saved = NormalCommandFavoriteFileCreator.save(current.toList())
            if (saved) Ok(Unit) else Err(AdbPadError.Io("Failed to remove favorite command"))
        }

    override suspend fun getAll(): Result<List<String>, AdbPadError> =
        withContext(Dispatchers.IO) {
            Ok(NormalCommandFavoriteFileCreator.load())
        }
}
