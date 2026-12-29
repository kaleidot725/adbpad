package jp.kaleidot725.adbpad.feature.main.content.main

import com.github.michaelbull.result.getOr
import jp.kaleidot725.adbpad.domain.model.MainCategory
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.adbpad.domain.model.setting.WindowSize
import jp.kaleidot725.adbpad.domain.repository.AdbServerRepository
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.AppThemeRepository
import jp.kaleidot725.adbpad.domain.repository.SettingRepository
import jp.kaleidot725.adbpad.domain.usecase.RefreshAppUseCase
import jp.kaleidot725.adbpad.domain.usecase.ShutdownAppUseCase
import jp.kaleidot725.adbpad.feature.main.MainBroadcast
import jp.kaleidot725.adbpad.feature.main.MainUnicast
import jp.kaleidot725.pulse.mvi.PulseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicReference

class MainViewModel(
    private val settingRepository: SettingRepository,
    private val adbServerRepository: AdbServerRepository,
    private val appThemeRepository: AppThemeRepository,
    private val appRefreshRepository: AppRefreshRepository,
    private val refreshAppUseCase: RefreshAppUseCase,
    private val shutdownAppUseCase: ShutdownAppUseCase,
) : PulseViewModel<MainState, MainAction, MainEvent, MainBroadcast, MainUnicast>(
        initialUiState = MainState(),
    ) {
    private val themeFlowJob = AtomicReference<Job?>(null)

    override fun onSetup() {
        restoreWindowSize()
        startSyncDarkMode()
        checkAdbServer()
        syncLanguage()
        syncAppearance()
        syncAccentColor()
        syncFontScale()
        coroutineScope.launch {
            appRefreshRepository.refreshEvents.collect {
                restoreWindowSize()
                startSyncDarkMode()
                checkAdbServer()
                syncLanguage()
                syncAppearance()
                syncAccentColor()
                syncFontScale()
            }
        }
    }

    override fun onAction(uiAction: MainAction) {
        when (uiAction) {
            MainAction.OpenSetting -> update { copy(dialog = MainDialog.Setting) }
            is MainAction.OpenDeviceSettings -> openDeviceSettings(uiAction.device)
            MainAction.CloseDialog -> update { copy(dialog = MainDialog.Empty) }
            is MainAction.SaveSetting -> saveWindowSize(uiAction.windowSize)
            is MainAction.ClickCategory -> clickCategory(uiAction.category)
            MainAction.ToggleAlwaysOnTop -> update { copy(isAlwaysOnTop = !isAlwaysOnTop) }
            MainAction.ToggleNavigationRail -> update { copy(isNavigationRailCollapsed = !isNavigationRailCollapsed) }
            MainAction.Shutdown -> shutdown()
        }
    }

    override fun onReceive(broadcast: MainBroadcast) {
        when (broadcast) {
            MainBroadcast.Refresh -> refreshAppUseCase()
        }
    }

    private fun openDeviceSettings(device: Device) {
        update { copy(dialog = MainDialog.DeviceSettings(device)) }
    }

    private fun clickCategory(category: MainCategory) {
        if (currentState.category == category) return
        update { copy(category = category) }
    }

    private fun shutdown() {
        shutdownAppUseCase()
        themeFlowJob.getAndSet(null)?.cancel()
    }

    private fun startSyncDarkMode() {
        val job =
            coroutineScope.launch {
                appThemeRepository.observeDarkMode().collectLatest { isDark ->
                    update { copy(isDark = isDark) }
                }
            }
        themeFlowJob.getAndSet(job)?.cancel()
    }

    private fun saveWindowSize(windowSize: WindowSize) {
        coroutineScope.launch {
            settingRepository.updateWindowSize(windowSize)
        }
    }

    private fun restoreWindowSize() {
        coroutineScope.launch {
            val size = settingRepository.getWindowSize().getOr(WindowSize.DEFAULT).normalized()
            update { copy(size = size) }
        }
    }

    private fun checkAdbServer() {
        coroutineScope.launch {
            val started = adbServerRepository.startServer().isOk
            update {
                val nextDialog =
                    if (started) {
                        if (dialog == MainDialog.AdbError) MainDialog.Empty else dialog
                    } else {
                        MainDialog.AdbError
                    }
                copy(dialog = nextDialog)
            }
        }
    }

    private fun syncLanguage() {
        coroutineScope.launch {
            val type = settingRepository.getLanguage().getOr(LanguageType.ENGLISH)
            update { copy(language = type) }
        }
    }

    private fun syncAppearance() {
        coroutineScope.launch {
            val appearance = settingRepository.getAppearance().getOr(Appearance.SYSTEM)
            update { copy(appearance = appearance) }
        }
    }

    private fun syncAccentColor() {
        coroutineScope.launch {
            val accentColor = settingRepository.getAccentColor().getOr(AccentColor.GREEN)
            update { copy(accentColor = accentColor) }
        }
    }

    private fun syncFontScale() {
        coroutineScope.launch {
            val fontScale = settingRepository.getFontScale().getOr(FontScale.SCALE_100)
            update { copy(fontScale = fontScale) }
        }
    }
}
