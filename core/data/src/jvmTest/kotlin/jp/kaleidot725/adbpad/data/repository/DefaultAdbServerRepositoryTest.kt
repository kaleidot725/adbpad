package jp.kaleidot725.adbpad.data.repository

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.data.local.AdbClient
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.adbpad.domain.model.setting.ScrcpySettings
import jp.kaleidot725.adbpad.domain.model.setting.SdkPath
import jp.kaleidot725.adbpad.domain.model.setting.WindowSize
import jp.kaleidot725.adbpad.domain.repository.SettingRepository
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DefaultAdbServerRepositoryTest {
    @Test
    fun `startServer falls back to default SdkPath when settingRepository returns Err`() =
        runBlocking {
            val fakeAdb = FakeServerAdbClient(startResult = true)
            val repository = DefaultAdbServerRepository(fakeAdb, ErrorSettingRepository())

            val result = repository.startServer()

            assertTrue(result.isOk)
            assertEquals(listOf(SdkPath().adbDirectory to SdkPath().adbServerPort), fakeAdb.startedWith)
        }

    @Test
    fun `restartServer stops old server and starts with configured SdkPath`() =
        runBlocking {
            val fakeAdb = FakeServerAdbClient(startResult = true)
            val configured = SdkPath(adbDirectory = "/custom/adb", adbServerPort = 5038)
            val repository = DefaultAdbServerRepository(fakeAdb, StaticSettingRepository(configured))

            val result = repository.restartServer(oldServerPort = 5037, oldAdbDirectory = "/old/adb")

            assertTrue(result.isOk)
            assertEquals(listOf("/old/adb" to 5037), fakeAdb.stoppedWith)
            assertEquals(listOf("/custom/adb" to 5038), fakeAdb.startedWith)
        }

    @Test
    fun `startServer returns Err when adb start fails`() =
        runBlocking {
            val fakeAdb = FakeServerAdbClient(startResult = false)
            val repository = DefaultAdbServerRepository(fakeAdb, StaticSettingRepository(SdkPath()))

            val result = repository.startServer()

            assertTrue(result.isErr)
        }

    private class FakeServerAdbClient(
        private val startResult: Boolean,
    ) : AdbClient() {
        val startedWith = mutableListOf<Pair<String, Int>>()
        val stoppedWith = mutableListOf<Pair<String, Int>>()

        override fun startServer(
            adbBinaryPath: String,
            serverPort: Int,
        ): Boolean {
            startedWith.add(adbBinaryPath to serverPort)
            return startResult
        }

        override fun stopServer(
            adbBinaryPath: String,
            serverPort: Int,
        ): Boolean {
            stoppedWith.add(adbBinaryPath to serverPort)
            return true
        }
    }

    private open class StaticSettingRepository(
        private val sdkPath: SdkPath,
    ) : SettingRepository {
        override suspend fun updateAppearance(appearance: Appearance): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun getAppearance(): Result<Appearance, AdbPadError> = Ok(Appearance.SYSTEM)

        override suspend fun updateWindowSize(size: WindowSize): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun getWindowSize(): Result<WindowSize, AdbPadError> = Ok(WindowSize.DEFAULT)

        override suspend fun updateSdkPath(sdkPath: SdkPath): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun getSdkPath(): Result<SdkPath, AdbPadError> = Ok(sdkPath)

        override suspend fun updateLanguage(language: LanguageType): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun getLanguage(): Result<LanguageType, AdbPadError> = Ok(LanguageType.ENGLISH)

        override suspend fun updateScrcpySettings(scrcpySettings: ScrcpySettings): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun getScrcpySettings(): Result<ScrcpySettings, AdbPadError> = Ok(ScrcpySettings())

        override suspend fun updateAccentColor(accentColor: AccentColor): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun getAccentColor(): Result<AccentColor, AdbPadError> = Ok(AccentColor.GREEN)

        override suspend fun updateFontScale(fontScale: FontScale): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun getFontScale(): Result<FontScale, AdbPadError> = Ok(FontScale.SCALE_100)
    }

    private class ErrorSettingRepository : StaticSettingRepository(SdkPath()) {
        override suspend fun getSdkPath(): Result<SdkPath, AdbPadError> = Err(AdbPadError.Io("disk error"))
    }
}
