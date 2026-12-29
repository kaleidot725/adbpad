package jp.kaleidot725.adbpad.data.repository

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.getOr
import jp.kaleidot725.adbpad.data.local.AdbClient
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.setting.SdkPath
import jp.kaleidot725.adbpad.domain.repository.AdbServerRepository
import jp.kaleidot725.adbpad.domain.repository.SettingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DefaultAdbServerRepository(
    private val adbClient: AdbClient,
    private val settingRepository: SettingRepository,
) : AdbServerRepository {
    override suspend fun startServer(): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            try {
                val sdkPath = settingRepository.getSdkPath().getOr(SdkPath())
                val started = adbClient.startServer(sdkPath.adbDirectory, sdkPath.adbServerPort)
                if (started) Ok(Unit) else Err(AdbPadError.Adb("Failed to start ADB server"))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Err(AdbPadError.Adb(e.message ?: "Failed to start ADB server"))
            }
        }

    override suspend fun restartServer(
        oldServerPort: Int,
        oldAdbDirectory: String,
    ): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            try {
                adbClient.stopServer(oldAdbDirectory, oldServerPort)
                val sdkPath = settingRepository.getSdkPath().getOr(SdkPath())
                val started = adbClient.startServer(sdkPath.adbDirectory, sdkPath.adbServerPort)
                if (started) Ok(Unit) else Err(AdbPadError.Adb("Failed to restart ADB server"))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Err(AdbPadError.Adb(e.message ?: "Failed to restart ADB server"))
            }
        }
}
