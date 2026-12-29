package jp.kaleidot725.adbpad.data.local

import java.io.File

object FilePathUtil {
    fun createDir() {
        try {
            val file = File(getDirPath())
            if (!file.exists()) file.mkdirs()
        } catch (_: Exception) {
            return
        }
    }

    fun getFilePath(fileName: String): File = File(getDirPath() + fileName)

    private fun getDirPath(): String = OSContext.resolveOSContext().directory
}
