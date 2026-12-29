package jp.kaleidot725.adbpad.data.local

import jp.kaleidot725.adbpad.data.model.SettingData
import kotlinx.serialization.json.Json
import java.io.IOException

object SettingFileCreator {
    private const val FILE_NAME = "config.json"
    private val json = Json { ignoreUnknownKeys = true }

    fun save(setting: SettingData): Boolean =
        try {
            FilePathUtil.createDir()
            FilePathUtil.getFilePath(FILE_NAME).writeText(json.encodeToString(SettingData.serializer(), setting))
            true
        } catch (_: IOException) {
            false
        }

    fun load(): SettingData =
        try {
            val content = FilePathUtil.getFilePath(FILE_NAME).readText()
            json.decodeFromString(SettingData.serializer(), content)
        } catch (_: Exception) {
            SettingData()
        }
}
