package jp.kaleidot725.adbpad.data.local

sealed class OSContext(
    val directory: String = "",
) {
    val screenshotDirectory: String
        get() = "${directory}screenshot/"

    data object Mac : OSContext(System.getProperty("user.home") + "/Library/Application Support/adbpad/")

    data object Windows : OSContext(System.getProperty("user.home") + "/adbpad/")

    companion object {
        fun resolveOSContext(): OSContext =
            when (System.getProperty("os.name")) {
                "Mac OS X" -> Mac
                else -> Windows
            }
    }
}
