package jp.kaleidot725.adbpad

import jp.kaleidot725.adbpad.di.dataModule
import jp.kaleidot725.adbpad.di.domainModule
import jp.kaleidot725.adbpad.di.featureModule
import jp.kaleidot725.adbpad.domain.repository.AdbServerRepository
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.AppThemeRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceControlCommandRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceMirrorRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceSettingsRepository
import jp.kaleidot725.adbpad.domain.repository.InstalledAppRepository
import jp.kaleidot725.adbpad.domain.repository.NormalCommandFavoriteRepository
import jp.kaleidot725.adbpad.domain.repository.NormalCommandOutputRepository
import jp.kaleidot725.adbpad.domain.repository.NormalCommandRepository
import jp.kaleidot725.adbpad.domain.repository.ScrcpyNewDisplayProfileRepository
import jp.kaleidot725.adbpad.domain.repository.ScrcpyProcessRepository
import jp.kaleidot725.adbpad.domain.repository.ScreenshotCommandRepository
import jp.kaleidot725.adbpad.domain.repository.SettingRepository
import jp.kaleidot725.adbpad.domain.repository.TextCommandRepository
import jp.kaleidot725.adbpad.domain.usecase.GetNormalCommandGroupUseCase
import jp.kaleidot725.adbpad.domain.usecase.RefreshAppUseCase
import jp.kaleidot725.adbpad.domain.usecase.ShutdownAppUseCase
import jp.kaleidot725.adbpad.domain.usecase.ToggleNormalCommandFavoriteUseCase
import jp.kaleidot725.adbpad.feature.appmanager.AppManagerContainer
import jp.kaleidot725.adbpad.feature.appmanager.content.app.AppManagerViewModel
import jp.kaleidot725.adbpad.feature.command.CommandContainer
import jp.kaleidot725.adbpad.feature.command.content.command.CommandViewModel
import jp.kaleidot725.adbpad.feature.devicesetting.DeviceSettingsContainer
import jp.kaleidot725.adbpad.feature.devicesetting.content.devicesetting.DeviceSettingsViewModel
import jp.kaleidot725.adbpad.feature.main.MainContainer
import jp.kaleidot725.adbpad.feature.main.content.main.MainViewModel
import jp.kaleidot725.adbpad.feature.main.content.top.TopViewModel
import jp.kaleidot725.adbpad.feature.mirror.MirrorContainer
import jp.kaleidot725.adbpad.feature.mirror.content.mirror.MirrorViewModel
import jp.kaleidot725.adbpad.feature.newdisplay.ScrcpyNewDisplayContainer
import jp.kaleidot725.adbpad.feature.newdisplay.content.newdisplay.ScrcpyNewDisplayViewModel
import jp.kaleidot725.adbpad.feature.screenshot.ScreenshotContainer
import jp.kaleidot725.adbpad.feature.screenshot.content.screenshot.ScreenshotViewModel
import jp.kaleidot725.adbpad.feature.setting.SettingContainer
import jp.kaleidot725.adbpad.feature.setting.content.setting.SettingViewModel
import jp.kaleidot725.adbpad.feature.text.TextCommandContainer
import jp.kaleidot725.adbpad.feature.text.content.text.TextCommandViewModel
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication

class KoinModuleVerificationTest {
    @Test
    fun `all Koin repositories, use cases, ViewModels, and Containers resolve cleanly`() {
        val app =
            koinApplication {
                modules(dataModule, domainModule, featureModule)
            }
        try {
            val koin = app.koin

            // Repositories
            assertNotNull(koin.get<SettingRepository>())
            assertNotNull(koin.get<DeviceSettingsRepository>())
            assertNotNull(koin.get<AdbServerRepository>())
            assertNotNull(koin.get<AppRefreshRepository>())
            assertNotNull(koin.get<AppThemeRepository>())
            assertNotNull(koin.get<DeviceRepository>())
            assertNotNull(koin.get<DeviceControlCommandRepository>())
            assertNotNull(koin.get<NormalCommandRepository>())
            assertNotNull(koin.get<NormalCommandFavoriteRepository>())
            assertNotNull(koin.get<NormalCommandOutputRepository>())
            assertNotNull(koin.get<ScreenshotCommandRepository>())
            assertNotNull(koin.get<TextCommandRepository>())
            assertNotNull(koin.get<InstalledAppRepository>())
            assertNotNull(koin.get<ScrcpyProcessRepository>())
            assertNotNull(koin.get<ScrcpyNewDisplayProfileRepository>())
            assertNotNull(koin.get<DeviceMirrorRepository>())

            // Use cases
            assertNotNull(koin.get<GetNormalCommandGroupUseCase>())
            assertNotNull(koin.get<ToggleNormalCommandFavoriteUseCase>())
            assertNotNull(koin.get<RefreshAppUseCase>())
            assertNotNull(koin.get<ShutdownAppUseCase>())

            // Feature ViewModels & Containers
            val mainVm = koin.get<MainViewModel>()
            val topVm = koin.get<TopViewModel>()
            assertNotNull(koin.get<MainContainer> { parametersOf(listOf(mainVm, topVm)) })

            val commandVm = koin.get<CommandViewModel>()
            assertNotNull(koin.get<CommandContainer> { parametersOf(listOf(commandVm)) })

            val textVm = koin.get<TextCommandViewModel>()
            assertNotNull(koin.get<TextCommandContainer> { parametersOf(listOf(textVm)) })

            val screenshotVm = koin.get<ScreenshotViewModel>()
            assertNotNull(koin.get<ScreenshotContainer> { parametersOf(listOf(screenshotVm)) })

            val newDisplayVm = koin.get<ScrcpyNewDisplayViewModel>()
            assertNotNull(koin.get<ScrcpyNewDisplayContainer> { parametersOf(listOf(newDisplayVm)) })

            val appManagerVm = koin.get<AppManagerViewModel>()
            assertNotNull(koin.get<AppManagerContainer> { parametersOf(listOf(appManagerVm)) })

            val settingVm = koin.get<SettingViewModel>()
            assertNotNull(koin.get<SettingContainer> { parametersOf(listOf(settingVm)) })

            val deviceSettingsVm = koin.get<DeviceSettingsViewModel>()
            assertNotNull(koin.get<DeviceSettingsContainer> { parametersOf(listOf(deviceSettingsVm)) })

            val mirrorVm = koin.get<MirrorViewModel>()
            assertNotNull(koin.get<MirrorContainer> { parametersOf(listOf(mirrorVm)) })
        } finally {
            app.close()
        }
    }
}
