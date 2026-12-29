package jp.kaleidot725.adbpad.feature.main.content.main

import jp.kaleidot725.adbpad.domain.model.MainCategory
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.adbpad.domain.model.setting.WindowSize
import jp.kaleidot725.pulse.mvi.PulseAction
import jp.kaleidot725.pulse.mvi.PulseEvent
import jp.kaleidot725.pulse.mvi.PulseState

sealed class MainDialog {
    data object Setting : MainDialog()

    data class DeviceSettings(
        val device: Device,
    ) : MainDialog()

    data object AdbError : MainDialog()

    data object Empty : MainDialog()
}

data class MainState(
    val language: LanguageType = LanguageType.ENGLISH,
    val isDark: Boolean? = null,
    val appearance: Appearance = Appearance.SYSTEM,
    val size: WindowSize = WindowSize.UNKNOWN,
    val dialog: MainDialog = MainDialog.Empty,
    val category: MainCategory = MainCategory.Command,
    val selectedDevice: Device? = null,
    val isAlwaysOnTop: Boolean = false,
    val isNavigationRailCollapsed: Boolean = true,
    val accentColor: AccentColor = AccentColor.GREEN,
    val fontScale: FontScale = FontScale.SCALE_100,
) : PulseState

sealed class MainAction : PulseAction {
    data class SaveSetting(
        val windowSize: WindowSize,
    ) : MainAction()

    data class ClickCategory(
        val category: MainCategory,
    ) : MainAction()

    data object OpenSetting : MainAction()

    data class OpenDeviceSettings(
        val device: Device,
    ) : MainAction()

    data object CloseDialog : MainAction()

    data object ToggleAlwaysOnTop : MainAction()

    data object ToggleNavigationRail : MainAction()

    data object Shutdown : MainAction()
}

data object MainEvent : PulseEvent
