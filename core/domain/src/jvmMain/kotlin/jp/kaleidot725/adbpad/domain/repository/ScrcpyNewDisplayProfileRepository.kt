package jp.kaleidot725.adbpad.domain.repository

import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.scrcpy.ScrcpyNewDisplayProfile

interface ScrcpyNewDisplayProfileRepository {
    suspend fun getUserProfiles(): Result<List<ScrcpyNewDisplayProfile>, AdbPadError>

    suspend fun addUserProfile(profile: ScrcpyNewDisplayProfile): Result<Unit, AdbPadError>

    suspend fun removeUserProfile(profileId: String): Result<Unit, AdbPadError>
}
