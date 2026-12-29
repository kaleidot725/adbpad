package jp.kaleidot725.adbpad.data.local

import java.io.File

object BinaryPathResolver {
    fun resolveAdbPath(configuredPath: String): String {
        val trimmed = configuredPath.trim()
        if (trimmed.isNotEmpty()) {
            val file = File(trimmed)
            if (file.isDirectory) {
                val child = File(file, adbExecutableName())
                if (child.exists()) return child.absolutePath
            }
            return trimmed
        }
        return detectAdbPath() ?: "adb"
    }

    fun resolveScrcpyPath(configuredPath: String): String {
        val trimmed = configuredPath.trim()
        if (trimmed.isNotEmpty()) return trimmed
        return detectScrcpyPath() ?: "scrcpy"
    }

    private fun detectAdbPath(): String? {
        val exe = adbExecutableName()
        val home = System.getProperty("user.home").orEmpty()
        val candidates =
            buildList {
                System.getenv("ANDROID_HOME")?.takeIf { it.isNotBlank() }?.let {
                    add(File(it, "platform-tools/$exe"))
                }
                System.getenv("ANDROID_SDK_ROOT")?.takeIf { it.isNotBlank() }?.let {
                    add(File(it, "platform-tools/$exe"))
                }
                if (home.isNotBlank()) {
                    add(File(home, "Library/Android/sdk/platform-tools/$exe"))
                    add(File(home, "Android/Sdk/platform-tools/$exe"))
                }
                add(File("/opt/homebrew/bin/$exe"))
                add(File("/usr/local/bin/$exe"))
                add(File("/usr/bin/$exe"))
            }
        return candidates.firstOrNull { it.exists() && it.canExecute() }?.absolutePath
    }

    private fun detectScrcpyPath(): String? {
        val exe = if (isWindows()) "scrcpy.exe" else "scrcpy"
        val candidates =
            listOf(
                File("/opt/homebrew/bin/$exe"),
                File("/usr/local/bin/$exe"),
                File("/usr/bin/$exe"),
            )
        return candidates.firstOrNull { it.exists() && it.canExecute() }?.absolutePath
    }

    private fun adbExecutableName(): String = if (isWindows()) "adb.exe" else "adb"

    private fun isWindows(): Boolean = System.getProperty("os.name").orEmpty().contains("Windows", ignoreCase = true)
}
