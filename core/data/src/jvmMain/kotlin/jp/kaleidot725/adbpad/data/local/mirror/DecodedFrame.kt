package jp.kaleidot725.adbpad.data.local.mirror

data class DecodedFrame(
    val width: Int,
    val height: Int,
    val bgraBytes: ByteArray,
)
