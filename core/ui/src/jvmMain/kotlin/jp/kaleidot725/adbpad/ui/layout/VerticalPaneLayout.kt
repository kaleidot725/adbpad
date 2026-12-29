package jp.kaleidot725.adbpad.ui.layout

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.SplitPaneState
import org.jetbrains.compose.splitpane.VerticalSplitPane
import org.jetbrains.compose.splitpane.rememberSplitPaneState
import java.awt.Cursor

fun Modifier.cursorForVerticalResize(): Modifier = pointerHoverIcon(PointerIcon(Cursor(Cursor.N_RESIZE_CURSOR)))

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun VerticalPaneLayout(
    splitterState: SplitPaneState,
    top: @Composable () -> Unit,
    bottom: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    topMinSize: Dp = 100.dp,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val handleColor by animateColorAsState(
        if (isHovered) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        } else {
            Color.Transparent
        },
    )
    val islandShape = RoundedCornerShape(14.dp)
    val islandColor = UserColor.getIslandColor()
    val islandBorder = BorderStroke(1.dp, UserColor.getIslandBorderBrush())

    VerticalSplitPane(
        splitPaneState = splitterState,
        modifier = modifier.fillMaxSize(),
    ) {
        first(minSize = topMinSize) {
            Box(modifier = Modifier.fillMaxSize().padding(bottom = 5.dp)) {
                Surface(
                    shape = islandShape,
                    color = islandColor,
                    border = islandBorder,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    top()
                }
            }
        }

        second {
            Box(modifier = Modifier.fillMaxSize().padding(top = 5.dp)) {
                Surface(
                    shape = islandShape,
                    color = islandColor,
                    border = islandBorder,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    bottom()
                }
            }
        }

        splitter {
            visiblePart { }
            handle {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier =
                        Modifier
                            .markAsHandle()
                            .cursorForVerticalResize()
                            .hoverable(interactionSource)
                            .fillMaxWidth()
                            .height(10.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .width(48.dp)
                                .height(3.dp)
                                .background(handleColor, RoundedCornerShape(999.dp)),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalSplitPaneApi::class)
@Preview
@Composable
private fun VerticalPaneLayout_Preview() {
    AdbPadTheme {
        VerticalPaneLayout(
            splitterState = rememberSplitPaneState(initialPositionPercentage = 0.7f),
            top = { Text("Top") },
            bottom = { Text("Bottom") },
        )
    }
}
