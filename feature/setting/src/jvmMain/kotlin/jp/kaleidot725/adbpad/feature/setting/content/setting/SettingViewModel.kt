package jp.kaleidot725.adbpad.feature.setting.content.setting

import com.github.michaelbull.result.getOr
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.adbpad.domain.model.setting.ScrcpySettings
import jp.kaleidot725.adbpad.domain.model.setting.SdkPath
import jp.kaleidot725.adbpad.domain.repository.AdbServerRepository
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.SettingRepository
import jp.kaleidot725.adbpad.feature.setting.SettingBroadcast
import jp.kaleidot725.adbpad.feature.setting.SettingUnicast
import jp.kaleidot725.pulse.mvi.PulseViewModel
import kotlinx.coroutines.launch

class SettingViewModel(
    private val settingRepository: SettingRepository,
    private val adbServerRepository: AdbServerRepository,
    private val appRefreshRepository: AppRefreshRepository,
) : PulseViewModel<SettingState, SettingAction, SettingEvent, SettingBroadcast, SettingUnicast>(
        initialUiState = SettingState(),
    ) {
    override fun onSetup() {
        coroutineScope.launch {
            val language = settingRepository.getLanguage().getOr(LanguageType.ENGLISH)
            val appearance = settingRepository.getAppearance().getOr(Appearance.SYSTEM)
            val accentColor = settingRepository.getAccentColor().getOr(AccentColor.GREEN)
            val fontScale = settingRepository.getFontScale().getOr(FontScale.SCALE_100)
            val sdkPath = settingRepository.getSdkPath().getOr(SdkPath())
            val scrcpySettings = settingRepository.getScrcpySettings().getOr(ScrcpySettings())

            update {
                copy(
                    selectedLanguage = language,
                    appearance = appearance,
                    accentColor = accentColor,
                    fontScale = fontScale,
                    adbDirectoryPath = sdkPath.adbDirectory,
                    adbPortNumber = sdkPath.adbServerPort.toString(),
                    oldAdbDirectoryPath = sdkPath.adbDirectory,
                    oldAdbPortNumber = sdkPath.adbServerPort,
                    scrcpyBinaryPath = scrcpySettings.binaryPath,
                    initialized = true,
                )
            }
        }
    }

    override fun onAction(uiAction: SettingAction) {
        coroutineScope.launch {
            when (uiAction) {
                SettingAction.Save -> save()
                SettingAction.Cancel -> dismiss()
                is SettingAction.SelectCategory -> update { copy(selectedCategory = uiAction.category) }
                is SettingAction.UpdateAdbDirectoryPath -> update { copy(adbDirectoryPath = uiAction.value) }
                is SettingAction.UpdateAdbPortNumberPath -> update { copy(adbPortNumber = uiAction.value) }
                is SettingAction.UpdateScrcpyBinaryPath -> update { copy(scrcpyBinaryPath = uiAction.value) }
                is SettingAction.UpdateAppearance -> {
                    update { copy(appearance = uiAction.value) }
                    settingRepository.updateAppearance(uiAction.value)
                    appRefreshRepository.triggerRefresh()
                }
                is SettingAction.UpdateLanguage -> {
                    update { copy(selectedLanguage = uiAction.value) }
                    settingRepository.updateLanguage(uiAction.value)
                    appRefreshRepository.triggerRefresh()
                }
                is SettingAction.UpdateAccentColor -> {
                    update { copy(accentColor = uiAction.value) }
                    settingRepository.updateAccentColor(uiAction.value)
                    appRefreshRepository.triggerRefresh()
                }
                is SettingAction.UpdateFontScale -> {
                    update { copy(fontScale = uiAction.value) }
                    settingRepository.updateFontScale(uiAction.value)
                    appRefreshRepository.triggerRefresh()
                }
            }
        }
    }

    private suspend fun save() {
        update { copy(isSaving = true) }
        settingRepository.updateLanguage(currentState.selectedLanguage)
        settingRepository.updateAppearance(currentState.appearance)
        settingRepository.updateAccentColor(currentState.accentColor)
        settingRepository.updateFontScale(currentState.fontScale)
        val port = currentState.adbPortNumber.toIntOrNull() ?: SdkPath().adbServerPort
        val adbChanged = port != currentState.oldAdbPortNumber || currentState.adbDirectoryPath != currentState.oldAdbDirectoryPath
        settingRepository.updateSdkPath(SdkPath(adbDirectory = currentState.adbDirectoryPath, adbServerPort = port))
        settingRepository.updateScrcpySettings(ScrcpySettings(binaryPath = currentState.scrcpyBinaryPath))
        if (adbChanged) {
            adbServerRepository.restartServer(
                oldServerPort = currentState.oldAdbPortNumber,
                oldAdbDirectory = currentState.oldAdbDirectoryPath,
            )
        }
        appRefreshRepository.triggerRefresh()
        update { copy(isSaving = false) }
        event(SettingEvent)
    }

    private fun dismiss() {
        appRefreshRepository.triggerRefresh()
        event(SettingEvent)
    }
}
