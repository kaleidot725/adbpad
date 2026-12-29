package jp.kaleidot725.adbpad.data.local.mirror

interface H264FrameDecoder : AutoCloseable {
    fun decodeAnnexB(data: ByteArray): DecodedFrame?
}
