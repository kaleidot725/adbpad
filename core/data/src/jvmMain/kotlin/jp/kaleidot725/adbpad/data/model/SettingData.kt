package jp.kaleidot725.adbpad.data.model

import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.adbpad.domain.model.setting.ScrcpySettings
import jp.kaleidot725.adbpad.domain.model.setting.SdkPath
import jp.kaleidot725.adbpad.domain.model.setting.WindowSize
import kotlinx.serialization.Serializable

@Serializable
data class SettingData(
    val language: LanguageType = LanguageType.ENGLISH,
    val appearance: Appearance = Appearance.LIGHT,
    val sdkPath: SdkPath = SdkPath(),
    val windowSize: WindowSize = WindowSize.DEFAULT,
    val scrcpySettings: ScrcpySettings = ScrcpySettings(),
    val accentColor: AccentColor = AccentColor.GREEN,
    val fontScale: FontScale = FontScale.SCALE_100,
)
