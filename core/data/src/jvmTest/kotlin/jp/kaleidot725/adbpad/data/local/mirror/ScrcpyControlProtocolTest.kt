package jp.kaleidot725.adbpad.data.local.mirror

import jp.kaleidot725.adbpad.domain.model.mirror.MirrorTouchAction
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class ScrcpyControlProtocolTest {
    @Test
    fun `encodeTouchEvent clamps coordinates and encodes scrcpy header`() {
        val bytes =
            ScrcpyControlProtocol.encodeTouchEvent(
                action = MirrorTouchAction.DOWN,
                x = -50,
                y = 2500,
                screenWidth = 1080,
                screenHeight = 2400,
            )

        assertEquals(32, bytes.size)
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
        assertEquals(2.toByte(), buf.get())
        assertEquals(MirrorTouchAction.DOWN.androidAction, buf.get())
        assertEquals(-2L, buf.long)
        assertEquals(0, buf.int)
        assertEquals(2400, buf.int)
        assertEquals(1080.toShort(), buf.short)
        assertEquals(2400.toShort(), buf.short)
        assertEquals(0xFFFF.toShort(), buf.short)
        assertEquals(1, buf.int)
        assertEquals(1, buf.int)
    }

    @Test
    fun `encodeTouchEvent clears pressure and buttons on UP`() {
        val bytes =
            ScrcpyControlProtocol.encodeTouchEvent(
                action = MirrorTouchAction.UP,
                x = 100,
                y = 200,
                screenWidth = 1080,
                screenHeight = 2400,
            )

        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
        buf.position(22)
        assertEquals(0.toShort(), buf.short)
        assertEquals(1, buf.int)
        assertEquals(0, buf.int)
    }

    @Test
    fun `encodeScrollEvent clamps scroll deltas to signed 16-bit fixed point`() {
        val bytes =
            ScrcpyControlProtocol.encodeScrollEvent(
                x = 500,
                y = 600,
                screenWidth = 1080,
                screenHeight = 2400,
                horizontalScroll = -2.0f,
                verticalScroll = 2.0f,
            )

        assertEquals(21, bytes.size)
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
        assertEquals(3.toByte(), buf.get())
        assertEquals(500, buf.int)
        assertEquals(600, buf.int)
        assertEquals(1080.toShort(), buf.short)
        assertEquals(2400.toShort(), buf.short)
        assertEquals((-32768).toShort(), buf.short)
        assertEquals(32767.toShort(), buf.short)
        assertEquals(0, buf.int)
    }

    @Test
    fun `encodeKeyCode encodes key down and up correctly`() {
        val down = ScrcpyControlProtocol.encodeKeyCode(keyCode = 4, isDown = true, repeat = 1, metaState = 2)
        val up = ScrcpyControlProtocol.encodeKeyCode(keyCode = 4, isDown = false)

        assertEquals(14, down.size)
        val downBuf = ByteBuffer.wrap(down).order(ByteOrder.BIG_ENDIAN)
        assertEquals(0.toByte(), downBuf.get())
        assertEquals(0.toByte(), downBuf.get())
        assertEquals(4, downBuf.int)
        assertEquals(1, downBuf.int)
        assertEquals(2, downBuf.int)

        val upBuf = ByteBuffer.wrap(up).order(ByteOrder.BIG_ENDIAN)
        assertEquals(0.toByte(), upBuf.get())
        assertEquals(1.toByte(), upBuf.get())
        assertEquals(4, upBuf.int)
    }

    @Test
    fun `encodeText encodes UTF-8 length prefix and payload`() {
        val bytes = ScrcpyControlProtocol.encodeText("hello")

        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
        assertEquals(1.toByte(), buf.get())
        assertEquals(5, buf.int)
        val payload = ByteArray(5)
        buf.get(payload)
        assertArrayEquals("hello".toByteArray(Charsets.UTF_8), payload)
    }
}
