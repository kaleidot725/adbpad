package jp.kaleidot725.adbpad.domain.model.setting

import kotlinx.serialization.Serializable

@Serializable
enum class FontScale(
    val percent: Int,
) {
    SCALE_80(80),
    SCALE_90(90),
    SCALE_100(100),
    SCALE_110(110),
    SCALE_120(120),
    SCALE_130(130),
    ;

    val scale: Float
        get() = percent / 100f
}
