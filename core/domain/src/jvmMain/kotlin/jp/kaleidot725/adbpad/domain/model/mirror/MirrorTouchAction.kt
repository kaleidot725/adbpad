package jp.kaleidot725.adbpad.domain.model.mirror

enum class MirrorTouchAction(
    val androidAction: Byte,
) {
    DOWN(0),
    UP(1),
    MOVE(2),
}
