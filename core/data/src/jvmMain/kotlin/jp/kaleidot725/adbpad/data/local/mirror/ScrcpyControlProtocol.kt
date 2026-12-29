package jp.kaleidot725.adbpad.data.local.mirror

import jp.kaleidot725.adbpad.domain.model.mirror.MirrorTouchAction
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.StandardCharsets

object ScrcpyControlProtocol {
    private const val TYPE_INJECT_KEYCODE: Byte = 0
    private const val TYPE_INJECT_TEXT: Byte = 1
    private const val TYPE_INJECT_TOUCH_EVENT: Byte = 2
    private const val TYPE_INJECT_SCROLL_EVENT: Byte = 3

    private const val POINTER_ID_GENERIC_FINGER: Long = -2L
    private const val AMOTION_EVENT_BUTTON_PRIMARY = 1

    fun encodeTouchEvent(
        action: MirrorTouchAction,
        x: Int,
        y: Int,
        screenWidth: Int,
        screenHeight: Int,
    ): ByteArray {
        val pressure: Short = if (action == MirrorTouchAction.UP) 0 else 0xFFFF.toShort()
        val actionButton = if (action == MirrorTouchAction.MOVE) 0 else AMOTION_EVENT_BUTTON_PRIMARY
        val buttons = if (action == MirrorTouchAction.UP) 0 else AMOTION_EVENT_BUTTON_PRIMARY

        return ByteBuffer
            .allocate(32)
            .order(ByteOrder.BIG_ENDIAN)
            .put(TYPE_INJECT_TOUCH_EVENT)
            .put(action.androidAction)
            .putLong(POINTER_ID_GENERIC_FINGER)
            .putInt(x.coerceIn(0, screenWidth))
            .putInt(y.coerceIn(0, screenHeight))
            .putShort(screenWidth.toShort())
            .putShort(screenHeight.toShort())
            .putShort(pressure)
            .putInt(actionButton)
            .putInt(buttons)
            .array()
    }

    fun encodeScrollEvent(
        x: Int,
        y: Int,
        screenWidth: Int,
        screenHeight: Int,
        horizontalScroll: Float,
        verticalScroll: Float,
    ): ByteArray {
        val hFixed = floatToSigned16FixedPoint(horizontalScroll.coerceIn(-1f, 1f))
        val vFixed = floatToSigned16FixedPoint(verticalScroll.coerceIn(-1f, 1f))

        return ByteBuffer
            .allocate(21)
            .order(ByteOrder.BIG_ENDIAN)
            .put(TYPE_INJECT_SCROLL_EVENT)
            .putInt(x.coerceIn(0, screenWidth))
            .putInt(y.coerceIn(0, screenHeight))
            .putShort(screenWidth.toShort())
            .putShort(screenHeight.toShort())
            .putShort(hFixed)
            .putShort(vFixed)
            .putInt(0)
            .array()
    }

    fun encodeKeyCode(
        keyCode: Int,
        isDown: Boolean,
        repeat: Int = 0,
        metaState: Int = 0,
    ): ByteArray =
        ByteBuffer
            .allocate(14)
            .order(ByteOrder.BIG_ENDIAN)
            .put(TYPE_INJECT_KEYCODE)
            .put(if (isDown) 0.toByte() else 1.toByte())
            .putInt(keyCode)
            .putInt(repeat)
            .putInt(metaState)
            .array()

    fun encodeText(text: String): ByteArray {
        val utf8 = text.toByteArray(StandardCharsets.UTF_8)
        return ByteBuffer
            .allocate(5 + utf8.size)
            .order(ByteOrder.BIG_ENDIAN)
            .put(TYPE_INJECT_TEXT)
            .putInt(utf8.size)
            .put(utf8)
            .array()
    }

    private fun floatToSigned16FixedPoint(value: Float): Short {
        val scaled = (value * 32768f).toInt().coerceIn(-32768, 32767)
        return scaled.toShort()
    }
}
