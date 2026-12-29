package jp.kaleidot725.adbpad.feature.main.content.main

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.command.CommandExecutionHistory
import jp.kaleidot725.adbpad.domain.model.command.NormalCommand
import jp.kaleidot725.adbpad.domain.model.command.TextCommand
import jp.kaleidot725.adbpad.domain.model.device.Device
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
import jp.kaleidot725.adbpad.domain.repository.AppThemeRepository
import jp.kaleidot725.adbpad.domain.repository.NormalCommandOutputRepository
import jp.kaleidot725.adbpad.domain.repository.NormalCommandRepository
import jp.kaleidot725.adbpad.domain.repository.ScrcpyProcessRepository
import jp.kaleidot725.adbpad.domain.repository.SettingRepository
import jp.kaleidot725.adbpad.domain.repository.TextCommandRepository
import jp.kaleidot725.adbpad.domain.usecase.RefreshAppUseCase
import jp.kaleidot725.adbpad.domain.usecase.ShutdownAppUseCase
import jp.kaleidot725.adbpad.feature.main.MainBroadcast
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MainViewModelTest {
    @Test
    fun `MainBroadcast Refresh triggers startServer once via refresh event without duplicate execution`() =
        runBlocking {
            val adbServerRepo = CountingAdbServerRepository()
            val refreshRepo = FakeAppRefreshRepository()
            val viewModel = createViewModel(adbServerRepo = adbServerRepo, refreshRepo = refreshRepo)
            viewModel.onSetup()

            awaitCondition { adbServerRepo.startServerCalls == 1 }

            viewModel.onReceive(MainBroadcast.Refresh)
            awaitCondition { adbServerRepo.startServerCalls == 2 }
            delay(50)

            assertEquals(2, adbServerRepo.startServerCalls)
        }

    @Test
    fun `checkAdbServer shows AdbError on failure and clears it on recovery without dismissing Setting dialog`() =
        runBlocking {
            val adbServerRepo = CountingAdbServerRepository().apply { shouldSucceed = false }
            val refreshRepo = FakeAppRefreshRepository()
            val viewModel = createViewModel(adbServerRepo = adbServerRepo, refreshRepo = refreshRepo)
            viewModel.onSetup()

            awaitCondition { viewModel.state.value.dialog == MainDialog.AdbError }

            adbServerRepo.shouldSucceed = true
            refreshRepo.triggerRefresh()
            awaitCondition { viewModel.state.value.dialog == MainDialog.Empty }

            viewModel.onAction(MainAction.OpenSetting)
            assertEquals(MainDialog.Setting, viewModel.state.value.dialog)

            refreshRepo.triggerRefresh()
            awaitCondition { adbServerRepo.startServerCalls == 3 }
            assertEquals(MainDialog.Setting, viewModel.state.value.dialog)
        }

    private fun createViewModel(
        adbServerRepo: CountingAdbServerRepository,
        refreshRepo: FakeAppRefreshRepository,
    ): MainViewModel {
        val normalRepo = FakeNormalCommandRepository()
        val textRepo = FakeTextCommandRepository()
        val outputRepo = FakeOutputRepository()
        val scrcpyRepo = FakeScrcpyRepository()
        return MainViewModel(
            settingRepository = FakeSettingRepository(),
            adbServerRepository = adbServerRepo,
            appThemeRepository = FakeThemeRepository(),
            appRefreshRepository = refreshRepo,
            refreshAppUseCase = RefreshAppUseCase(normalRepo, textRepo, outputRepo, refreshRepo),
            shutdownAppUseCase = ShutdownAppUseCase(scrcpyRepo, normalRepo, textRepo, outputRepo),
        )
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

    private class CountingAdbServerRepository : AdbServerRepository {
        var shouldSucceed = true
        var startServerCalls = 0

        override suspend fun startServer(): Result<Unit, AdbPadError> {
            startServerCalls++
            return if (shouldSucceed) Ok(Unit) else Err(AdbPadError.Adb("failed"))
        }

        override suspend fun restartServer(
            oldServerPort: Int,
            oldAdbDirectory: String,
        ): Result<Unit, AdbPadError> = Ok(Unit)
    }

    private class FakeAppRefreshRepository : AppRefreshRepository {
        private val events = MutableSharedFlow<Unit>(extraBufferCapacity = 16)
        override val refreshEvents: Flow<Unit> = events

        override fun triggerRefresh() {
            events.tryEmit(Unit)
        }
    }

    private class FakeThemeRepository : AppThemeRepository {
        override fun observeDarkMode(): Flow<Boolean> = flowOf(false)
    }

    private class FakeSettingRepository : SettingRepository {
        override suspend fun updateAppearance(appearance: Appearance): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun getAppearance(): Result<Appearance, AdbPadError> = Ok(Appearance.SYSTEM)

        override suspend fun updateWindowSize(size: WindowSize): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun getWindowSize(): Result<WindowSize, AdbPadError> = Ok(WindowSize.DEFAULT)

        override suspend fun updateSdkPath(sdkPath: SdkPath): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun getSdkPath(): Result<SdkPath, AdbPadError> = Ok(SdkPath())

        override suspend fun updateLanguage(language: LanguageType): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun getLanguage(): Result<LanguageType, AdbPadError> = Ok(LanguageType.ENGLISH)

        override suspend fun updateScrcpySettings(scrcpySettings: ScrcpySettings): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun getScrcpySettings(): Result<ScrcpySettings, AdbPadError> = Ok(ScrcpySettings())

        override suspend fun updateAccentColor(accentColor: AccentColor): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun getAccentColor(): Result<AccentColor, AdbPadError> = Ok(AccentColor.GREEN)

        override suspend fun updateFontScale(fontScale: FontScale): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun getFontScale(): Result<FontScale, AdbPadError> = Ok(FontScale.SCALE_100)
    }

    private class FakeNormalCommandRepository : NormalCommandRepository {
        override fun getCommands(): Result<List<NormalCommand>, AdbPadError> = Ok(emptyList())

        override suspend fun sendCommand(
            device: Device,
            command: NormalCommand,
            onStart: suspend () -> Unit,
            onComplete: suspend (command: String, output: String) -> Unit,
            onFailed: suspend (command: String, output: String) -> Unit,
        ) {}

        override fun clear() {}
    }

    private class FakeTextCommandRepository : TextCommandRepository {
        override suspend fun getAllTextCommand(): Result<List<TextCommand>, AdbPadError> = Ok(emptyList())

        override suspend fun addTextCommand(command: TextCommand): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun removeTextCommand(command: TextCommand): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun updateTextCommandTitle(
            id: String,
            title: String,
        ): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun updateTextCommandValue(
            id: String,
            value: String,
        ): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun updateTextCommandOption(
            id: String,
            option: TextCommand.Option,
        ): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun sendCommand(
            device: Device,
            command: TextCommand,
            onStart: suspend () -> Unit,
            onComplete: suspend () -> Unit,
            onFailed: suspend () -> Unit,
        ) {}

        override fun clear() {}
    }

    private class FakeOutputRepository : NormalCommandOutputRepository {
        override val executionHistory: StateFlow<CommandExecutionHistory?> = MutableStateFlow(null)

        override suspend fun setExecutionHistory(history: CommandExecutionHistory) {}

        override fun clear() {}
    }

    private class FakeScrcpyRepository : ScrcpyProcessRepository {
        override suspend fun launchScrcpy(device: Device): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun launchScrcpyNewDisplay(
            device: Device,
            profile: jp.kaleidot725.adbpad.domain.model.scrcpy.ScrcpyNewDisplayProfile,
        ): Result<Unit, AdbPadError> = Ok(Unit)

        override fun terminateAllProcesses() {}
    }
}
