package jp.kaleidot725.adbpad.data.local

import jp.kaleidot725.adbpad.data.model.TextCommandSettingData
import kotlinx.serialization.json.Json
import java.io.IOException

object TextCommandFileCreator {
    private const val FILE_NAME = "text_command.json"
    private val json = Json { ignoreUnknownKeys = true }

    fun save(setting: TextCommandSettingData): Boolean =
        try {
            FilePathUtil.createDir()
            FilePathUtil.getFilePath(FILE_NAME).writeText(json.encodeToString(TextCommandSettingData.serializer(), setting))
            true
        } catch (_: IOException) {
            false
        }

    fun load(): TextCommandSettingData =
        try {
            val content = FilePathUtil.getFilePath(FILE_NAME).readText()
            json.decodeFromString(TextCommandSettingData.serializer(), content)
        } catch (_: Exception) {
            TextCommandSettingData()
        }
}
