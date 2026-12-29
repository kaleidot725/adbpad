package jp.kaleidot725.adbpad.data.local.mirror

import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.ptr.IntByReference
import java.io.File
import java.io.IOException

@Suppress("ktlint:standard:function-naming", "FunctionName")
private interface VtDecoderNative : Library {
    fun vt_decoder_create(): Pointer?

    fun vt_decoder_destroy(handle: Pointer?)

    fun vt_decoder_decode_annexb(
        handle: Pointer?,
        data: ByteArray,
        len: Int,
        outBgra: ByteArray,
        outCap: Int,
        outW: IntByReference,
        outH: IntByReference,
    ): Int
}

class VideoToolboxH264Decoder : H264FrameDecoder {
    private val native: VtDecoderNative = loadNative()
    private val handle: Pointer =
        native.vt_decoder_create() ?: throw IOException("Failed to create VideoToolbox H.264 decoder")
    private var scratchBuffer = ByteArray(1080 * 2400 * 4)
    private var closed = false

    override fun decodeAnnexB(data: ByteArray): DecodedFrame? {
        if (closed || data.isEmpty()) return null
        val outW = IntByReference(0)
        val outH = IntByReference(0)

        var result =
            native.vt_decoder_decode_annexb(
                handle = handle,
                data = data,
                len = data.size,
                outBgra = scratchBuffer,
                outCap = scratchBuffer.size,
                outW = outW,
                outH = outH,
            )

        if (result == -2) {
            val required = outW.value * outH.value * 4
            if (required > 0) {
                scratchBuffer = ByteArray(required)
                result =
                    native.vt_decoder_decode_annexb(
                        handle = handle,
                        data = data,
                        len = data.size,
                        outBgra = scratchBuffer,
                        outCap = scratchBuffer.size,
                        outW = outW,
                        outH = outH,
                    )
            }
        }

        if (result != 1) return null
        val w = outW.value
        val h = outH.value
        val byteCount = w * h * 4
        if (w <= 0 || h <= 0 || byteCount > scratchBuffer.size) return null
        return DecodedFrame(
            width = w,
            height = h,
            bgraBytes = scratchBuffer.copyOf(byteCount),
        )
    }

    override fun close() {
        if (closed) return
        closed = true
        native.vt_decoder_destroy(handle)
    }

    companion object {
        private const val RESOURCE_PATH = "native/macos/libvt_h264_decoder.dylib"

        @Volatile
        private var cachedLib: VtDecoderNative? = null

        fun isSupported(): Boolean = System.getProperty("os.name").orEmpty().contains("Mac", ignoreCase = true)

        private fun loadNative(): VtDecoderNative {
            cachedLib?.let { return it }
            synchronized(this) {
                cachedLib?.let { return it }
                val stream =
                    Thread
                        .currentThread()
                        .contextClassLoader
                        .getResourceAsStream(RESOURCE_PATH)
                        ?: throw IOException("Native VideoToolbox decoder resource not found: $RESOURCE_PATH")
                val tempFile = File.createTempFile("adbpad-vt-h264-", ".dylib")
                tempFile.deleteOnExit()
                stream.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                val loaded = Native.load(tempFile.absolutePath, VtDecoderNative::class.java)
                cachedLib = loaded
                return loaded
            }
        }
    }
}
