package jp.kaleidot725.adbpad.feature.setting.content.setting

import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.adbpad.domain.model.setting.ScrcpySettings
import jp.kaleidot725.adbpad.domain.model.setting.SdkPath
import jp.kaleidot725.adbpad.domain.model.setting.WindowSize
import jp.kaleidot725.adbpad.domain.repository.AdbServerRepository
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.SettingRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SettingViewModelTest {
    @Test
    fun `validates ADB port range and restarts ADB server only when ADB settings change`() =
        runBlocking {
            val settingRepo = FakeSettingRepository()
            val adbServerRepo = FakeAdbServerRepository()
            val refreshRepo = FakeRefreshRepository()
            val viewModel = SettingViewModel(settingRepo, adbServerRepo, refreshRepo)
            viewModel.onSetup()

            awaitCondition { viewModel.state.value.initialized }

            // Port validation
            viewModel.onAction(SettingAction.UpdateAdbPortNumberPath("0"))
            awaitCondition { viewModel.state.value.adbPortNumber == "0" }
            assertFalse(viewModel.state.value.isValidAdbPortNumber)
            assertFalse(viewModel.state.value.canSave)

            viewModel.onAction(SettingAction.UpdateAdbPortNumberPath("70000"))
            awaitCondition { viewModel.state.value.adbPortNumber == "70000" }
            assertFalse(viewModel.state.value.isValidAdbPortNumber)

            // Save without changing ADB path/port -> no restart
            viewModel.onAction(SettingAction.UpdateAdbPortNumberPath("5037"))
            awaitCondition { viewModel.state.value.isValidAdbPortNumber }
            viewModel.onAction(SettingAction.Save)
            awaitCondition { refreshRepo.refreshCount == 1 }
            assertEquals(0, adbServerRepo.restartCalls)

            // Change ADB port and save -> restarts server
            viewModel.onAction(SettingAction.UpdateAdbPortNumberPath("5038"))
            awaitCondition { viewModel.state.value.adbPortNumber == "5038" }
            viewModel.onAction(SettingAction.Save)
            awaitCondition { adbServerRepo.restartCalls == 1 }
            assertEquals(5038, settingRepo.sdkPath.adbServerPort)
        }

    private suspend fun awaitCondition(
        timeoutMs: Long = 2000L,
        predicate: () -> Boolean,
    ) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (!predicate() && System.currentTimeMillis() < deadline) {
            delay(10)
        }
        assertTrue(predicate(), "Timed out waiting for expected state")
    }

    private class FakeSettingRepository : SettingRepository {
        var sdkPath = SdkPath(adbDirectory = "/usr/bin/adb", adbServerPort = 5037)
        var appearance = Appearance.SYSTEM
        var language = LanguageType.ENGLISH
        var accentColor = AccentColor.GREEN
        var fontScale = FontScale.SCALE_100
        var scrcpySettings = ScrcpySettings()

        override suspend fun updateAppearance(appearance: Appearance): Result<Unit, AdbPadError> {
            this.appearance = appearance
            return Ok(Unit)
        }

        override suspend fun getAppearance(): Result<Appearance, AdbPadError> = Ok(appearance)

        override suspend fun updateWindowSize(size: WindowSize): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun getWindowSize(): Result<WindowSize, AdbPadError> = Ok(WindowSize.DEFAULT)

        override suspend fun updateSdkPath(sdkPath: SdkPath): Result<Unit, AdbPadError> {
            this.sdkPath = sdkPath
            return Ok(Unit)
        }

        override suspend fun getSdkPath(): Result<SdkPath, AdbPadError> = Ok(sdkPath)

        override suspend fun updateLanguage(language: LanguageType): Result<Unit, AdbPadError> {
            this.language = language
            return Ok(Unit)
        }

        override suspend fun getLanguage(): Result<LanguageType, AdbPadError> = Ok(language)

        override suspend fun updateScrcpySettings(scrcpySettings: ScrcpySettings): Result<Unit, AdbPadError> {
            this.scrcpySettings = scrcpySettings
            return Ok(Unit)
        }

        override suspend fun getScrcpySettings(): Result<ScrcpySettings, AdbPadError> = Ok(scrcpySettings)

        override suspend fun updateAccentColor(accentColor: AccentColor): Result<Unit, AdbPadError> {
            this.accentColor = accentColor
            return Ok(Unit)
        }

        override suspend fun getAccentColor(): Result<AccentColor, AdbPadError> = Ok(accentColor)

        override suspend fun updateFontScale(fontScale: FontScale): Result<Unit, AdbPadError> {
            this.fontScale = fontScale
            return Ok(Unit)
        }

        override suspend fun getFontScale(): Result<FontScale, AdbPadError> = Ok(fontScale)
    }

    private class FakeAdbServerRepository : AdbServerRepository {
        var restartCalls = 0

        override suspend fun startServer(): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun restartServer(
            oldServerPort: Int,
            oldAdbDirectory: String,
        ): Result<Unit, AdbPadError> {
            restartCalls++
            return Ok(Unit)
        }
    }

    private class FakeRefreshRepository : AppRefreshRepository {
        var refreshCount = 0
        override val refreshEvents: Flow<Unit> = MutableSharedFlow(extraBufferCapacity = 1)

        override fun triggerRefresh() {
            refreshCount++
        }
    }
}
