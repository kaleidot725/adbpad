package jp.kaleidot725.adbpad.di

import jp.kaleidot725.adbpad.data.local.AdbClient
import jp.kaleidot725.adbpad.data.local.ScrcpyNewDisplayProfileFileCreator
import jp.kaleidot725.adbpad.data.repository.DefaultAdbServerRepository
import jp.kaleidot725.adbpad.data.repository.DefaultAppRefreshRepository
import jp.kaleidot725.adbpad.data.repository.DefaultAppThemeRepository
import jp.kaleidot725.adbpad.data.repository.DefaultDeviceControlCommandRepository
import jp.kaleidot725.adbpad.data.repository.DefaultDeviceMirrorRepository
import jp.kaleidot725.adbpad.data.repository.DefaultDeviceRepository
import jp.kaleidot725.adbpad.data.repository.DefaultDeviceSettingsRepository
import jp.kaleidot725.adbpad.data.repository.DefaultInstalledAppRepository
import jp.kaleidot725.adbpad.data.repository.DefaultNormalCommandFavoriteRepository
import jp.kaleidot725.adbpad.data.repository.DefaultNormalCommandOutputRepository
import jp.kaleidot725.adbpad.data.repository.DefaultNormalCommandRepository
import jp.kaleidot725.adbpad.data.repository.DefaultScrcpyNewDisplayProfileRepository
import jp.kaleidot725.adbpad.data.repository.DefaultScrcpyProcessRepository
import jp.kaleidot725.adbpad.data.repository.DefaultScreenshotCommandRepository
import jp.kaleidot725.adbpad.data.repository.DefaultSettingRepository
import jp.kaleidot725.adbpad.data.repository.DefaultTextCommandRepository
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
import org.koin.dsl.module

val dataModule =
    module {
        single { AdbClient() }
        single { ScrcpyNewDisplayProfileFileCreator() }
        single<SettingRepository> { DefaultSettingRepository() }
        single<DeviceSettingsRepository> { DefaultDeviceSettingsRepository() }
        single<AdbServerRepository> { DefaultAdbServerRepository(get(), get()) }
        single<AppRefreshRepository> { DefaultAppRefreshRepository() }
        single<AppThemeRepository> { DefaultAppThemeRepository(get()) }
        single<DeviceRepository> { DefaultDeviceRepository(get(), get()) }
        single<DeviceControlCommandRepository> { DefaultDeviceControlCommandRepository(get()) }
        single<NormalCommandRepository> { DefaultNormalCommandRepository(get()) }
        single<NormalCommandFavoriteRepository> { DefaultNormalCommandFavoriteRepository() }
        single<NormalCommandOutputRepository> { DefaultNormalCommandOutputRepository() }
        single<ScreenshotCommandRepository> { DefaultScreenshotCommandRepository(get()) }
        single<TextCommandRepository> { DefaultTextCommandRepository(get()) }
        single<InstalledAppRepository> { DefaultInstalledAppRepository(get()) }
        single<ScrcpyProcessRepository> { DefaultScrcpyProcessRepository(get(), get()) }
        single<ScrcpyNewDisplayProfileRepository> { DefaultScrcpyNewDisplayProfileRepository(get()) }
        single<DeviceMirrorRepository> { DefaultDeviceMirrorRepository(get()) }
    }
