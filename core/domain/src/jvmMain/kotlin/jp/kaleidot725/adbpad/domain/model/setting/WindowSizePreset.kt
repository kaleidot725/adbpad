package jp.kaleidot725.adbpad.domain.model.setting

import kotlin.math.abs

enum class WindowSizePreset(
    val size: WindowSize,
) {
    COMPACT(WindowSize.COMPACT),
    STANDARD(WindowSize.DEFAULT),
    LARGE(WindowSize.LARGE),
    WIDE(WindowSize.WIDE),
    ;

    companion object {
        fun fromSize(size: WindowSize): WindowSizePreset =
            entries.minByOrNull { preset ->
                abs(preset.size.width - size.width) + abs(preset.size.height - size.height)
            } ?: STANDARD
    }
}
