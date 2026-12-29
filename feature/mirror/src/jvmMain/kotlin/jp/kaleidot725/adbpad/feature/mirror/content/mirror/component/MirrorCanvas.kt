package jp.kaleidot725.adbpad.feature.mirror.content.mirror.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorFrame
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorTouchAction
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import kotlin.math.roundToInt

private const val ANDROID_KEYCODE_BACK = 4
private const val ANDROID_KEYCODE_DPAD_UP = 19
private const val ANDROID_KEYCODE_DPAD_DOWN = 20
private const val ANDROID_KEYCODE_DPAD_LEFT = 21
private const val ANDROID_KEYCODE_DPAD_RIGHT = 22
private const val ANDROID_KEYCODE_TAB = 61
private const val ANDROID_KEYCODE_ENTER = 66
private const val ANDROID_KEYCODE_DEL = 67
private const val ANDROID_KEYCODE_FORWARD_DEL = 112

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MirrorCanvas(
    frame: MirrorFrame,
    onTouch: (action: MirrorTouchAction, x: Int, y: Int, screenW: Int, screenH: Int) -> Unit,
    onScroll: (x: Int, y: Int, screenW: Int, screenH: Int, hScroll: Float, vScroll: Float) -> Unit,
    onKeyPress: (keyCode: Int, isDown: Boolean) -> Unit,
    onInputText: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bitmap: ImageBitmap? =
        remember(frame) {
            runCatching {
                val info = ImageInfo.makeN32Premul(frame.width, frame.height)
                Image.makeRaster(info, frame.bgraBytes, frame.width * 4).toComposeImageBitmap()
            }.getOrNull()
        }
    val focusRequester = remember { FocusRequester() }
    val aspectRatio = (frame.width.toFloat() / frame.height.coerceAtLeast(1).toFloat()).coerceIn(0.25f, 4f)

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        val isPressedState = remember { booleanArrayOf(false) }

        Box(
            modifier =
                Modifier
                    .aspectRatio(aspectRatio, matchHeightConstraintsFirst = maxWidth > maxHeight)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black)
                    .focusRequester(focusRequester)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        val isDown = event.type == KeyEventType.KeyDown
                        val mappedKeyCode = mapKeyToAndroidKeyCode(event.key)
                        if (mappedKeyCode != null) {
                            onKeyPress(mappedKeyCode, isDown)
                            true
                        } else if (isDown && event.utf16CodePoint in 0x20..0x7E) {
                            onInputText(event.utf16CodePoint.toChar().toString())
                            true
                        } else {
                            false
                        }
                    }.onPointerEvent(PointerEventType.Press) { event ->
                        focusRequester.requestFocus()
                        val change = event.changes.firstOrNull() ?: return@onPointerEvent
                        val bounds = size
                        if (bounds.width <= 0 || bounds.height <= 0) return@onPointerEvent
                        isPressedState[0] = true
                        val devX = ((change.position.x / bounds.width) * frame.width).roundToInt()
                        val devY = ((change.position.y / bounds.height) * frame.height).roundToInt()
                        onTouch(MirrorTouchAction.DOWN, devX, devY, frame.width, frame.height)
                    }.onPointerEvent(PointerEventType.Move) { event ->
                        if (!isPressedState[0]) return@onPointerEvent
                        val change = event.changes.firstOrNull() ?: return@onPointerEvent
                        val bounds = size
                        if (bounds.width <= 0 || bounds.height <= 0) return@onPointerEvent
                        val devX = ((change.position.x / bounds.width) * frame.width).roundToInt()
                        val devY = ((change.position.y / bounds.height) * frame.height).roundToInt()
                        onTouch(MirrorTouchAction.MOVE, devX, devY, frame.width, frame.height)
                    }.onPointerEvent(PointerEventType.Release) { event ->
                        if (!isPressedState[0]) return@onPointerEvent
                        isPressedState[0] = false
                        val change = event.changes.firstOrNull() ?: return@onPointerEvent
                        val bounds = size
                        if (bounds.width <= 0 || bounds.height <= 0) return@onPointerEvent
                        val devX = ((change.position.x / bounds.width) * frame.width).roundToInt()
                        val devY = ((change.position.y / bounds.height) * frame.height).roundToInt()
                        onTouch(MirrorTouchAction.UP, devX, devY, frame.width, frame.height)
                    }.onPointerEvent(PointerEventType.Scroll) { event ->
                        val change = event.changes.firstOrNull() ?: return@onPointerEvent
                        val bounds = size
                        if (bounds.width <= 0 || bounds.height <= 0) return@onPointerEvent
                        val devX = ((change.position.x / bounds.width) * frame.width).roundToInt()
                        val devY = ((change.position.y / bounds.height) * frame.height).roundToInt()
                        val delta = change.scrollDelta
                        onScroll(
                            devX,
                            devY,
                            frame.width,
                            frame.height,
                            (-delta.x * 0.25f).coerceIn(-1f, 1f),
                            (-delta.y * 0.25f).coerceIn(-1f, 1f),
                        )
                    },
        ) {
            if (bitmap != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawImage(
                        image = bitmap,
                        dstOffset = IntOffset.Zero,
                        dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                        filterQuality = FilterQuality.Medium,
                    )
                }
            }
        }
    }
}

private fun mapKeyToAndroidKeyCode(key: Key): Int? =
    when (key) {
        Key.Enter, Key.NumPadEnter -> ANDROID_KEYCODE_ENTER
        Key.Backspace -> ANDROID_KEYCODE_DEL
        Key.Delete -> ANDROID_KEYCODE_FORWARD_DEL
        Key.Tab -> ANDROID_KEYCODE_TAB
        Key.Escape -> ANDROID_KEYCODE_BACK
        Key.DirectionUp -> ANDROID_KEYCODE_DPAD_UP
        Key.DirectionDown -> ANDROID_KEYCODE_DPAD_DOWN
        Key.DirectionLeft -> ANDROID_KEYCODE_DPAD_LEFT
        Key.DirectionRight -> ANDROID_KEYCODE_DPAD_RIGHT
        else -> null
    }

@Preview
@Composable
private fun MirrorCanvas_Preview() {
    AdbPadTheme {
        val sampleFrame =
            MirrorFrame(
                width = 4,
                height = 8,
                bgraBytes = ByteArray(4 * 8 * 4),
                frameNumber = 1L,
            )
        MirrorCanvas(
            frame = sampleFrame,
            onTouch = { _, _, _, _, _ -> },
            onScroll = { _, _, _, _, _, _ -> },
            onKeyPress = { _, _ -> },
            onInputText = {},
            modifier = Modifier.size(200.dp, 400.dp),
        )
    }
}
