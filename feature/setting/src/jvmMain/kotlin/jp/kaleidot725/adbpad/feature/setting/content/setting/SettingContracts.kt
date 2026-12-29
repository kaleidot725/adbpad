package jp.kaleidot725.adbpad.feature.setting.content.setting

import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.pulse.mvi.PulseAction
import jp.kaleidot725.pulse.mvi.PulseEvent
import jp.kaleidot725.pulse.mvi.PulseState

enum class SettingCategory {
    APPEARANCE,
    SDK,
}

data class SettingState(
    val initialized: Boolean = false,
    val selectedCategory: SettingCategory = SettingCategory.APPEARANCE,
    val languages: List<LanguageType> = LanguageType.entries,
    val selectedLanguage: LanguageType = LanguageType.ENGLISH,
    val appearance: Appearance = Appearance.SYSTEM,
    val accentColor: AccentColor = AccentColor.GREEN,
    val fontScale: FontScale = FontScale.SCALE_100,
    val adbDirectoryPath: String = "",
    val adbPortNumber: String = "5037",
    val oldAdbPortNumber: Int = 5037,
    val oldAdbDirectoryPath: String = "",
    val scrcpyBinaryPath: String = "",
    val isSaving: Boolean = false,
) : PulseState {
    val isValidAdbDirectoryPath: Boolean = true
    val isValidAdbPortNumber: Boolean =
        adbPortNumber.isBlank() || adbPortNumber.toIntOrNull()?.let { it in 1..65535 } == true
    val isValidScrcpyBinaryPath: Boolean = true

    val canSave: Boolean
        get() = isValidAdbDirectoryPath && isValidAdbPortNumber && isValidScrcpyBinaryPath && !isSaving

    val canCancel: Boolean
        get() = !isSaving
}

sealed class SettingAction : PulseAction {
    data object Save : SettingAction()

    data object Cancel : SettingAction()

    data class SelectCategory(
        val category: SettingCategory,
    ) : SettingAction()

    data class UpdateLanguage(
        val value: LanguageType,
    ) : SettingAction()

    data class UpdateAppearance(
        val value: Appearance,
    ) : SettingAction()

    data class UpdateAdbDirectoryPath(
        val value: String,
    ) : SettingAction()

    data class UpdateAdbPortNumberPath(
        val value: String,
    ) : SettingAction()

    data class UpdateScrcpyBinaryPath(
        val value: String,
    ) : SettingAction()

    data class UpdateAccentColor(
        val value: AccentColor,
    ) : SettingAction()

    data class UpdateFontScale(
        val value: FontScale,
    ) : SettingAction()
}

data object SettingEvent : PulseEvent
