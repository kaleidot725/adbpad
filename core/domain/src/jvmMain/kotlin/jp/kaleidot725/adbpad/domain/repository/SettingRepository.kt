package jp.kaleidot725.adbpad.domain.repository

import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.adbpad.domain.model.setting.ScrcpySettings
import jp.kaleidot725.adbpad.domain.model.setting.SdkPath
import jp.kaleidot725.adbpad.domain.model.setting.WindowSize

interface SettingRepository {
    suspend fun updateAppearance(appearance: Appearance): Result<Unit, AdbPadError>

    suspend fun getAppearance(): Result<Appearance, AdbPadError>

    suspend fun updateWindowSize(size: WindowSize): Result<Unit, AdbPadError>

    suspend fun getWindowSize(): Result<WindowSize, AdbPadError>

    suspend fun updateSdkPath(sdkPath: SdkPath): Result<Unit, AdbPadError>

    suspend fun getSdkPath(): Result<SdkPath, AdbPadError>

    suspend fun updateLanguage(language: LanguageType): Result<Unit, AdbPadError>

    suspend fun getLanguage(): Result<LanguageType, AdbPadError>

    suspend fun updateScrcpySettings(scrcpySettings: ScrcpySettings): Result<Unit, AdbPadError>

    suspend fun getScrcpySettings(): Result<ScrcpySettings, AdbPadError>

    suspend fun updateAccentColor(accentColor: AccentColor): Result<Unit, AdbPadError>

    suspend fun getAccentColor(): Result<AccentColor, AdbPadError>

    suspend fun updateFontScale(fontScale: FontScale): Result<Unit, AdbPadError>

    suspend fun getFontScale(): Result<FontScale, AdbPadError>
}
