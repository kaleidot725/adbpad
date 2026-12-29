package jp.kaleidot725.adbpad.data.repository

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.data.local.ScrcpyNewDisplayProfileFileCreator
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.scrcpy.ScrcpyNewDisplayProfile
import jp.kaleidot725.adbpad.domain.repository.ScrcpyNewDisplayProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DefaultScrcpyNewDisplayProfileRepository(
    private val fileCreator: ScrcpyNewDisplayProfileFileCreator = ScrcpyNewDisplayProfileFileCreator(),
) : ScrcpyNewDisplayProfileRepository {
    override suspend fun getUserProfiles(): Result<List<ScrcpyNewDisplayProfile>, AdbPadError> =
        withContext(Dispatchers.IO) {
            Ok(fileCreator.load())
        }

    override suspend fun addUserProfile(profile: ScrcpyNewDisplayProfile): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            val updated = fileCreator.load().filterNot { it.id == profile.id } + profile.copy(lastModified = System.currentTimeMillis())
            if (fileCreator.save(updated)) Ok(Unit) else Err(AdbPadError.Io("Failed to save profile"))
        }

    override suspend fun removeUserProfile(profileId: String): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            val updated = fileCreator.load().filterNot { it.id == profileId }
            if (fileCreator.save(updated)) Ok(Unit) else Err(AdbPadError.Io("Failed to remove profile"))
        }
}
