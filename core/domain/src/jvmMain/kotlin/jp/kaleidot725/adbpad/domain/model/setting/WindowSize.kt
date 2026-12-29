package jp.kaleidot725.adbpad.domain.model.setting

import kotlinx.serialization.Serializable

@Serializable
data class WindowSize(
    val width: Int,
    val height: Int,
) {
    fun normalized(): WindowSize =
        if (width < MIN.width || height < MIN.height) {
            DEFAULT
        } else {
            this
        }

    companion object {
        val UNKNOWN = WindowSize(-1, -1)
        val MIN = WindowSize(940, 560)
        val COMPACT = WindowSize(1080, 700)
        val DEFAULT = WindowSize(1380, 880)
        val LARGE = WindowSize(1520, 960)
        val WIDE = WindowSize(1680, 1020)
    }
}
