package jp.kaleidot725.adbpad.di

import jp.kaleidot725.adbpad.feature.appmanager.AppManagerBroadcast
import jp.kaleidot725.adbpad.feature.appmanager.AppManagerContainer
import jp.kaleidot725.adbpad.feature.appmanager.AppManagerUnicast
import jp.kaleidot725.adbpad.feature.command.CommandBroadcast
import jp.kaleidot725.adbpad.feature.command.CommandContainer
import jp.kaleidot725.adbpad.feature.command.CommandUnicast
import jp.kaleidot725.adbpad.feature.devicesetting.DeviceSettingsBroadcast
import jp.kaleidot725.adbpad.feature.devicesetting.DeviceSettingsContainer
import jp.kaleidot725.adbpad.feature.devicesetting.DeviceSettingsUnicast
import jp.kaleidot725.adbpad.feature.main.MainBroadcast
import jp.kaleidot725.adbpad.feature.main.MainContainer
import jp.kaleidot725.adbpad.feature.main.MainUnicast
import jp.kaleidot725.adbpad.feature.newdisplay.ScrcpyNewDisplayBroadcast
import jp.kaleidot725.adbpad.feature.newdisplay.ScrcpyNewDisplayContainer
import jp.kaleidot725.adbpad.feature.newdisplay.ScrcpyNewDisplayUnicast
import jp.kaleidot725.adbpad.feature.screenshot.ScreenshotBroadcast
import jp.kaleidot725.adbpad.feature.screenshot.ScreenshotContainer
import jp.kaleidot725.adbpad.feature.screenshot.ScreenshotUnicast
import jp.kaleidot725.adbpad.feature.setting.SettingBroadcast
import jp.kaleidot725.adbpad.feature.setting.SettingContainer
import jp.kaleidot725.adbpad.feature.setting.SettingUnicast
import jp.kaleidot725.adbpad.feature.text.TextCommandBroadcast
import jp.kaleidot725.adbpad.feature.text.TextCommandContainer
import jp.kaleidot725.adbpad.feature.text.TextCommandUnicast
import jp.kaleidot725.adbpad.ui.screen.app.AppStateHolder
import jp.kaleidot725.adbpad.ui.screen.command.CommandStateHolder
import jp.kaleidot725.adbpad.ui.screen.device.DeviceSettingsStateHolder
import jp.kaleidot725.adbpad.ui.screen.main.MainStateHolder
import jp.kaleidot725.adbpad.ui.screen.newdisplay.ScrcpyNewDisplayStateHolder
import jp.kaleidot725.adbpad.ui.screen.screenshot.ScreenshotStateHolder
import jp.kaleidot725.adbpad.ui.screen.setting.SettingStateHolder
import jp.kaleidot725.adbpad.ui.screen.text.TextCommandStateHolder
import jp.kaleidot725.adbpad.ui.section.top.TopStateHolder
import jp.kaleidot725.pulse.mvi.PulseViewModel
import org.koin.dsl.module

val stateHolderModule =
    module {
        factory {
            CommandStateHolder(
                getNormalCommandGroup = get(),
                toggleNormalCommandFavorite = get(),
                executeCommandUseCase = get(),
                getSelectedDeviceFlowUseCase = get(),
                normalCommandOutputRepository = get(),
                appRefreshRepository = get(),
            )
        }
        factory { (viewModels: List<PulseViewModel<*, *, *, CommandBroadcast, CommandUnicast>>) ->
            CommandContainer(viewModels = viewModels)
        }

        factory {
            AppStateHolder(
                getSelectedDeviceFlowUseCase = get(),
                installedAppRepository = get(),
                appRefreshRepository = get(),
            )
        }
        factory { (viewModels: List<PulseViewModel<*, *, *, AppManagerBroadcast, AppManagerUnicast>>) ->
            AppManagerContainer(viewModels = viewModels)
        }

        factory {
            TextCommandStateHolder(
                textCommandRepository = get(),
                getTextCommandUseCase = get(),
                executeTextCommandUseCase = get(),
                getSelectedDeviceFlowUseCase = get(),
                appRefreshRepository = get(),
            )
        }
        factory { (viewModels: List<PulseViewModel<*, *, *, TextCommandBroadcast, TextCommandUnicast>>) ->
            TextCommandContainer(viewModels = viewModels)
        }

        factory {
            ScreenshotStateHolder(
                takeScreenshotUseCase = get(),
                getScreenshotCommandUseCase = get(),
                getSelectedDeviceFlowUseCase = get(),
                screenshotCommandRepository = get(),
                renameScreenshotUseCase = get(),
                appRefreshRepository = get(),
            )
        }
        factory { (viewModels: List<PulseViewModel<*, *, *, ScreenshotBroadcast, ScreenshotUnicast>>) ->
            ScreenshotContainer(viewModels = viewModels)
        }

        factory {
            ScrcpyNewDisplayStateHolder(
                getSelectedDeviceFlowUseCase = get(),
                getScrcpyNewDisplayProfilesUseCase = get(),
                launchScrcpyNewDisplayUseCase = get(),
                saveScrcpyNewDisplayProfileUseCase = get(),
                deleteScrcpyNewDisplayProfileUseCase = get(),
                appRefreshRepository = get(),
            )
        }
        factory { (viewModels: List<PulseViewModel<*, *, *, ScrcpyNewDisplayBroadcast, ScrcpyNewDisplayUnicast>>) ->
            ScrcpyNewDisplayContainer(viewModels = viewModels)
        }

        factory {
            SettingStateHolder(
                getSdkPathUseCase = get(),
                saveSdkPathUseCase = get(),
                getAppearanceUseCase = get(),
                saveAppearanceUseCase = get(),
                getLanguageUseCase = get(),
                saveLanguageUseCase = get(),
                getScrcpySettingsUseCase = get(),
                saveScrcpySettingsUseCase = get(),
                restartAdbUseCase = get(),
                getAccentColorUseCase = get(),
                saveAccentColorUseCase = get(),
                appRefreshRepository = get(),
            )
        }
        factory { (viewModels: List<PulseViewModel<*, *, *, SettingBroadcast, SettingUnicast>>) ->
            SettingContainer(viewModels = viewModels)
        }

        factory {
            TopStateHolder(
                updateDevicesUseCase = get(),
                getSelectedDeviceFlowUseCase = get(),
                selectDeviceUseCase = get(),
                executeDeviceControlCommandUseCase = get(),
                launchScrcpyUseCase = get(),
                appRefreshRepository = get(),
            )
        }

        factory {
            DeviceSettingsStateHolder(
                getSelectedDeviceFlowUseCase = get(),
                deviceSettingsRepository = get(),
                appRefreshRepository = get(),
            )
        }
        factory { (viewModels: List<PulseViewModel<*, *, *, DeviceSettingsBroadcast, DeviceSettingsUnicast>>) ->
            DeviceSettingsContainer(viewModels = viewModels)
        }

        factory {
            MainStateHolder(
                getWindowSizeUseCase = get(),
                saveWindowSizeUseCase = get(),
                startAdbUseCase = get(),
                getDarkModeFlowUseCase = get(),
                getLanguageUseCase = get(),
                getAccentColorUseCase = get(),
                refreshUseCase = get(),
                shutdownAppUseCase = get(),
                appRefreshRepository = get(),
            )
        }
        factory { (viewModels: List<PulseViewModel<*, *, *, MainBroadcast, MainUnicast>>) ->
            MainContainer(viewModels = viewModels)
        }
    }
