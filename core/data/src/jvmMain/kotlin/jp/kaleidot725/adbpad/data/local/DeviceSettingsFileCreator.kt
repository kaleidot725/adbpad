package jp.kaleidot725.adbpad.data.local

import jp.kaleidot725.adbpad.domain.model.device.DeviceSettings
import kotlinx.serialization.json.Json
import java.io.IOException

object DeviceSettingsFileCreator {
    private val json = Json { ignoreUnknownKeys = true }

    fun save(settings: DeviceSettings): Boolean =
        try {
            FilePathUtil.createDir()
            val deviceFile = FilePathUtil.getFilePath("device_${settings.deviceId}.json")
            val jsonContent = json.encodeToString(DeviceSettings.serializer(), settings)
            deviceFile.writeText(jsonContent)
            true
        } catch (_: IOException) {
            false
        }

    fun load(deviceId: String): DeviceSettings =
        try {
            val deviceFile = FilePathUtil.getFilePath("device_$deviceId.json")
            if (!deviceFile.exists()) {
                DeviceSettings(deviceId = deviceId)
            } else {
                val content = deviceFile.readText()
                json.decodeFromString(DeviceSettings.serializer(), content)
            }
        } catch (_: Exception) {
            DeviceSettings(deviceId = deviceId)
        }

    fun delete(deviceId: String): Boolean =
        try {
            val deviceFile = FilePathUtil.getFilePath("device_$deviceId.json")
            if (deviceFile.exists()) {
                deviceFile.delete()
            }
            true
        } catch (_: IOException) {
            false
        }
}
