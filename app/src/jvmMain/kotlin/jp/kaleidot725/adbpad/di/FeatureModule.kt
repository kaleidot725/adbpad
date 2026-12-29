package jp.kaleidot725.adbpad.di

import jp.kaleidot725.adbpad.feature.appmanager.AppManagerBroadcast
import jp.kaleidot725.adbpad.feature.appmanager.AppManagerContainer
import jp.kaleidot725.adbpad.feature.appmanager.AppManagerUnicast
import jp.kaleidot725.adbpad.feature.appmanager.content.app.AppManagerViewModel
import jp.kaleidot725.adbpad.feature.command.CommandBroadcast
import jp.kaleidot725.adbpad.feature.command.CommandContainer
import jp.kaleidot725.adbpad.feature.command.CommandUnicast
import jp.kaleidot725.adbpad.feature.command.content.command.CommandViewModel
import jp.kaleidot725.adbpad.feature.devicesetting.DeviceSettingsBroadcast
import jp.kaleidot725.adbpad.feature.devicesetting.DeviceSettingsContainer
import jp.kaleidot725.adbpad.feature.devicesetting.DeviceSettingsUnicast
import jp.kaleidot725.adbpad.feature.devicesetting.content.devicesetting.DeviceSettingsViewModel
import jp.kaleidot725.adbpad.feature.main.MainBroadcast
import jp.kaleidot725.adbpad.feature.main.MainContainer
import jp.kaleidot725.adbpad.feature.main.MainUnicast
import jp.kaleidot725.adbpad.feature.main.content.main.MainViewModel
import jp.kaleidot725.adbpad.feature.main.content.top.TopViewModel
import jp.kaleidot725.adbpad.feature.mirror.MirrorBroadcast
import jp.kaleidot725.adbpad.feature.mirror.MirrorContainer
import jp.kaleidot725.adbpad.feature.mirror.MirrorUnicast
import jp.kaleidot725.adbpad.feature.mirror.content.mirror.MirrorViewModel
import jp.kaleidot725.adbpad.feature.newdisplay.ScrcpyNewDisplayBroadcast
import jp.kaleidot725.adbpad.feature.newdisplay.ScrcpyNewDisplayContainer
import jp.kaleidot725.adbpad.feature.newdisplay.ScrcpyNewDisplayUnicast
import jp.kaleidot725.adbpad.feature.newdisplay.content.newdisplay.ScrcpyNewDisplayViewModel
import jp.kaleidot725.adbpad.feature.screenshot.ScreenshotBroadcast
import jp.kaleidot725.adbpad.feature.screenshot.ScreenshotContainer
import jp.kaleidot725.adbpad.feature.screenshot.ScreenshotUnicast
import jp.kaleidot725.adbpad.feature.screenshot.content.screenshot.ScreenshotViewModel
import jp.kaleidot725.adbpad.feature.setting.SettingBroadcast
import jp.kaleidot725.adbpad.feature.setting.SettingContainer
import jp.kaleidot725.adbpad.feature.setting.SettingUnicast
import jp.kaleidot725.adbpad.feature.setting.content.setting.SettingViewModel
import jp.kaleidot725.adbpad.feature.text.TextCommandBroadcast
import jp.kaleidot725.adbpad.feature.text.TextCommandContainer
import jp.kaleidot725.adbpad.feature.text.TextCommandUnicast
import jp.kaleidot725.adbpad.feature.text.content.text.TextCommandViewModel
import jp.kaleidot725.pulse.mvi.PulseViewModel
import org.koin.dsl.module

val featureModule =
    module {
        factory { MainViewModel(get(), get(), get(), get(), get(), get()) }
        factory { TopViewModel(get(), get(), get(), get()) }
        factory { (viewModels: List<PulseViewModel<*, *, *, MainBroadcast, MainUnicast>>) ->
            MainContainer(viewModels = viewModels)
        }

        factory { CommandViewModel(get(), get(), get(), get(), get(), get()) }
        factory { (viewModels: List<PulseViewModel<*, *, *, CommandBroadcast, CommandUnicast>>) ->
            CommandContainer(viewModels = viewModels)
        }

        factory { TextCommandViewModel(get(), get(), get()) }
        factory { (viewModels: List<PulseViewModel<*, *, *, TextCommandBroadcast, TextCommandUnicast>>) ->
            TextCommandContainer(viewModels = viewModels)
        }

        factory { ScreenshotViewModel(get(), get(), get()) }
        factory { (viewModels: List<PulseViewModel<*, *, *, ScreenshotBroadcast, ScreenshotUnicast>>) ->
            ScreenshotContainer(viewModels = viewModels)
        }

        factory { ScrcpyNewDisplayViewModel(get(), get(), get(), get(), get()) }
        factory { (viewModels: List<PulseViewModel<*, *, *, ScrcpyNewDisplayBroadcast, ScrcpyNewDisplayUnicast>>) ->
            ScrcpyNewDisplayContainer(viewModels = viewModels)
        }

        factory { AppManagerViewModel(get(), get(), get(), get()) }
        factory { (viewModels: List<PulseViewModel<*, *, *, AppManagerBroadcast, AppManagerUnicast>>) ->
            AppManagerContainer(viewModels = viewModels)
        }

        factory { SettingViewModel(get(), get(), get()) }
        factory { (viewModels: List<PulseViewModel<*, *, *, SettingBroadcast, SettingUnicast>>) ->
            SettingContainer(viewModels = viewModels)
        }

        factory { DeviceSettingsViewModel(get(), get(), get()) }
        factory { (viewModels: List<PulseViewModel<*, *, *, DeviceSettingsBroadcast, DeviceSettingsUnicast>>) ->
            DeviceSettingsContainer(viewModels = viewModels)
        }

        factory { MirrorViewModel(get(), get()) }
        factory { (viewModels: List<PulseViewModel<*, *, *, MirrorBroadcast, MirrorUnicast>>) ->
            MirrorContainer(viewModels = viewModels)
        }
    }
