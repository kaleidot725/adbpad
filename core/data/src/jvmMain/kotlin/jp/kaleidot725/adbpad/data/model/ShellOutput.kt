package jp.kaleidot725.adbpad.data.model

data class ShellOutput(
    val stdout: ByteArray,
    val output: String,
    val errorOutput: String,
    val exitCode: Int,
) {
    fun errorMessage(fallback: String): String =
        errorOutput
            .trim()
            .ifBlank { output.trim() }
            .ifBlank { fallback }
}
