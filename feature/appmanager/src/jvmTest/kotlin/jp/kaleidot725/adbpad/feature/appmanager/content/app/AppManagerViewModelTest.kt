package jp.kaleidot725.adbpad.feature.appmanager.content.app

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.app.AppDataDirectory
import jp.kaleidot725.adbpad.domain.model.app.AppFileEntry
import jp.kaleidot725.adbpad.domain.model.app.AppFilePreview
import jp.kaleidot725.adbpad.domain.model.app.InstalledApp
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.adbpad.domain.model.setting.ScrcpySettings
import jp.kaleidot725.adbpad.domain.model.setting.SdkPath
import jp.kaleidot725.adbpad.domain.model.setting.WindowSize
import jp.kaleidot725.adbpad.domain.model.sort.SortType
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.domain.repository.InstalledAppRepository
import jp.kaleidot725.adbpad.domain.repository.SettingRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AppManagerViewModelTest {
    @Test
    fun `reloads installed apps when device transitions from OFFLINE to DEVICE and resets on disconnect`() =
        runBlocking {
            val deviceRepo = FakeDeviceRepository()
            val appRepo = FakeInstalledAppRepository()
            val viewModel =
                AppManagerViewModel(
                    deviceRepository = deviceRepo,
                    installedAppRepository = appRepo,
                    settingRepository = FakeSettingRepository(),
                    appRefreshRepository = FakeRefreshRepository(),
                )
            viewModel.onSetup()

            val offline = Device("emulator-5554", "", DeviceState.OFFLINE)
            val online = Device("emulator-5554", "", DeviceState.DEVICE)

            // Offline fails to list apps
            deviceRepo.selectDevice(offline)
            awaitCondition { viewModel.state.value.selectedDevice == offline && viewModel.state.value.processState == AppProcessState.Idle }
            assertTrue(
                viewModel.state.value.apps
                    .isEmpty(),
            )

            // Transitioning to DEVICE reloads apps and selects the first app
            deviceRepo.selectDevice(online)
            awaitCondition { viewModel.state.value.apps.size == 2 }
            assertEquals(
                "com.example.alpha",
                viewModel.state.value.selectedApp
                    ?.packageName,
            )

            // Search, sort, and navigation
            viewModel.onAction(AppAction.SelectNextApp)
            awaitCondition {
                viewModel.state.value.selectedApp
                    ?.packageName == "com.example.beta"
            }

            viewModel.onAction(AppAction.UpdateSortType(SortType.SORT_BY_NAME_DESC))
            awaitCondition {
                viewModel.state.value.filteredApps
                    .first()
                    .packageName == "com.example.beta"
            }

            // Disconnect clears state
            deviceRepo.selectDevice(null)
            awaitCondition { viewModel.state.value.selectedDevice == null }
            assertTrue(
                viewModel.state.value.apps
                    .isEmpty(),
            )
            assertNull(viewModel.state.value.selectedApp)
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

    private class FakeDeviceRepository : DeviceRepository {
        private val flow = MutableSharedFlow<Device?>(replay = 1)
        override val selectedDevice: Flow<Device?> = flow

        override suspend fun selectDevice(device: Device?): Result<Unit, AdbPadError> {
            flow.emit(device)
            return Ok(Unit)
        }

        override suspend fun updateDevices(): Result<List<Device>, AdbPadError> = Ok(emptyList())
    }

    private class FakeInstalledAppRepository : InstalledAppRepository {
        override suspend fun getInstalledApps(device: Device): Result<List<InstalledApp>, AdbPadError> =
            if (device.state == DeviceState.DEVICE) {
                Ok(listOf(InstalledApp("com.example.alpha"), InstalledApp("com.example.beta")))
            } else {
                Err(AdbPadError.Adb("device offline"))
            }

        override suspend fun installPackage(
            device: Device,
            packageFilePath: String,
        ): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun uninstallInstalledApp(
            device: Device,
            app: InstalledApp,
        ): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun getAppFiles(
            device: Device,
            app: InstalledApp,
            directory: AppDataDirectory,
        ): Result<List<AppFileEntry>, AdbPadError> = Ok(emptyList())

        override suspend fun getAppFileChildren(
            device: Device,
            directory: AppFileEntry.Directory,
        ): Result<List<AppFileEntry>, AdbPadError> = Ok(emptyList())

        override suspend fun getAppFilePreview(
            device: Device,
            entry: AppFileEntry,
        ): Result<AppFilePreview, AdbPadError> = Ok(AppFilePreview.Unsupported(entry))

        override suspend fun saveAppFile(
            device: Device,
            entry: AppFileEntry.File,
            destinationPath: String,
        ): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun overwriteAppFile(
            device: Device,
            sourcePath: String,
            destination: AppFileEntry.File,
        ): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun uploadAppFile(
            device: Device,
            sourcePath: String,
            destination: AppFileEntry,
        ): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun createAppDirectory(
            device: Device,
            parent: AppFileEntry.Directory,
            name: String,
        ): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun renameAppFile(
            device: Device,
            entry: AppFileEntry,
            name: String,
        ): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun deleteAppFile(
            device: Device,
            entry: AppFileEntry,
        ): Result<Unit, AdbPadError> = Ok(Unit)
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

    private class FakeRefreshRepository : AppRefreshRepository {
        override val refreshEvents: Flow<Unit> = MutableSharedFlow(extraBufferCapacity = 1)

        override fun triggerRefresh() {}
    }
}
