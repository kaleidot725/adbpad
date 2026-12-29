package jp.kaleidot725.adbpad.domain.model.screenshot

data class Screenshot(
    val filePath: String?,
) {
    val fileName: String
        get() = filePath?.substringAfterLast('/')?.substringAfterLast('\\').orEmpty()

    companion object {
        val EMPTY = Screenshot(null)
    }
}
