package jp.kaleidot725.adbpad.data.repository

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.data.local.SettingFileCreator
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.adbpad.domain.model.setting.ScrcpySettings
import jp.kaleidot725.adbpad.domain.model.setting.SdkPath
import jp.kaleidot725.adbpad.domain.model.setting.WindowSize
import jp.kaleidot725.adbpad.domain.repository.SettingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DefaultSettingRepository : SettingRepository {
    override suspend fun updateAppearance(appearance: Appearance): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            val newSetting = SettingFileCreator.load().copy(appearance = appearance)
            if (SettingFileCreator.save(newSetting)) Ok(Unit) else Err(AdbPadError.Io("Failed to save appearance"))
        }

    override suspend fun getAppearance(): Result<Appearance, AdbPadError> =
        withContext(Dispatchers.IO) {
            Ok(SettingFileCreator.load().appearance)
        }

    override suspend fun updateWindowSize(size: WindowSize): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            val newSetting = SettingFileCreator.load().copy(windowSize = size)
            if (SettingFileCreator.save(newSetting)) Ok(Unit) else Err(AdbPadError.Io("Failed to save window size"))
        }

    override suspend fun getWindowSize(): Result<WindowSize, AdbPadError> =
        withContext(Dispatchers.IO) {
            Ok(SettingFileCreator.load().windowSize)
        }

    override suspend fun updateSdkPath(sdkPath: SdkPath): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            val newSetting = SettingFileCreator.load().copy(sdkPath = sdkPath)
            if (SettingFileCreator.save(newSetting)) Ok(Unit) else Err(AdbPadError.Io("Failed to save SDK path"))
        }

    override suspend fun getSdkPath(): Result<SdkPath, AdbPadError> =
        withContext(Dispatchers.IO) {
            Ok(SettingFileCreator.load().sdkPath)
        }

    override suspend fun updateLanguage(language: LanguageType): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            val newSetting = SettingFileCreator.load().copy(language = language)
            if (SettingFileCreator.save(newSetting)) Ok(Unit) else Err(AdbPadError.Io("Failed to save language"))
        }

    override suspend fun getLanguage(): Result<LanguageType, AdbPadError> =
        withContext(Dispatchers.IO) {
            Ok(SettingFileCreator.load().language)
        }

    override suspend fun updateScrcpySettings(scrcpySettings: ScrcpySettings): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            val newSetting = SettingFileCreator.load().copy(scrcpySettings = scrcpySettings)
            if (SettingFileCreator.save(newSetting)) Ok(Unit) else Err(AdbPadError.Io("Failed to save scrcpy settings"))
        }

    override suspend fun getScrcpySettings(): Result<ScrcpySettings, AdbPadError> =
        withContext(Dispatchers.IO) {
            Ok(SettingFileCreator.load().scrcpySettings)
        }

    override suspend fun updateAccentColor(accentColor: AccentColor): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            val newSetting = SettingFileCreator.load().copy(accentColor = accentColor)
            if (SettingFileCreator.save(newSetting)) Ok(Unit) else Err(AdbPadError.Io("Failed to save accent color"))
        }

    override suspend fun getAccentColor(): Result<AccentColor, AdbPadError> =
        withContext(Dispatchers.IO) {
            Ok(SettingFileCreator.load().accentColor)
        }

    override suspend fun updateFontScale(fontScale: FontScale): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            val newSetting = SettingFileCreator.load().copy(fontScale = fontScale)
            if (SettingFileCreator.save(newSetting)) Ok(Unit) else Err(AdbPadError.Io("Failed to save font scale"))
        }

    override suspend fun getFontScale(): Result<FontScale, AdbPadError> =
        withContext(Dispatchers.IO) {
            Ok(SettingFileCreator.load().fontScale)
        }
}
