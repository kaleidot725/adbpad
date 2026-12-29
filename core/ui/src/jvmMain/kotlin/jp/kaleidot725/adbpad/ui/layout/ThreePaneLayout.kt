package jp.kaleidot725.adbpad.ui.layout

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.HorizontalSplitPane
import org.jetbrains.compose.splitpane.SplitPaneState
import org.jetbrains.compose.splitpane.rememberSplitPaneState

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun ThreePaneLayout(
    splitterState: SplitPaneState,
    rightSplitterState: SplitPaneState,
    left: @Composable () -> Unit,
    center: (@Composable () -> Unit)? = null,
    right: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    leftMinSize: Dp = 200.dp,
    rightMinSize: Dp = 200.dp,
) {
    val leftInteractionSource = remember { MutableInteractionSource() }
    val leftIsHovered by leftInteractionSource.collectIsHoveredAsState()
    val rightInteractionSource = remember { MutableInteractionSource() }
    val rightIsHovered by rightInteractionSource.collectIsHoveredAsState()

    val leftHandleColor by animateColorAsState(
        if (leftIsHovered) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else Color.Transparent,
    )
    val rightHandleColor by animateColorAsState(
        if (rightIsHovered) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else Color.Transparent,
    )

    val islandShape = RoundedCornerShape(14.dp)
    val islandColor = UserColor.getIslandColor()
    val islandBorder = BorderStroke(1.dp, UserColor.getIslandBorderBrush())

    HorizontalSplitPane(
        splitPaneState = splitterState,
        modifier = modifier.fillMaxSize(),
    ) {
        first(minSize = leftMinSize) {
            Box(modifier = Modifier.fillMaxSize().padding(end = 5.dp)) {
                Surface(
                    shape = islandShape,
                    color = islandColor,
                    border = islandBorder,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    left()
                }
            }
        }

        second {
            Box(modifier = Modifier.fillMaxSize().padding(start = 5.dp)) {
                when {
                    center != null && right != null -> {
                        HorizontalSplitPane(
                            splitPaneState = rightSplitterState,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            first {
                                Box(modifier = Modifier.fillMaxSize().padding(end = 5.dp)) {
                                    Surface(
                                        shape = islandShape,
                                        color = islandColor,
                                        border = islandBorder,
                                        modifier = Modifier.fillMaxSize(),
                                    ) {
                                        center()
                                    }
                                }
                            }
                            second(minSize = rightMinSize) {
                                Box(modifier = Modifier.fillMaxSize().padding(start = 5.dp)) {
                                    Surface(
                                        shape = islandShape,
                                        color = islandColor,
                                        border = islandBorder,
                                        modifier = Modifier.fillMaxSize(),
                                    ) {
                                        right()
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
                                                .cursorForHorizontalResize()
                                                .hoverable(rightInteractionSource)
                                                .width(10.dp)
                                                .fillMaxHeight(),
                                    ) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .width(3.dp)
                                                    .height(48.dp)
                                                    .background(rightHandleColor, RoundedCornerShape(999.dp)),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    center != null -> {
                        Surface(
                            shape = islandShape,
                            color = islandColor,
                            border = islandBorder,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            center()
                        }
                    }
                    right != null -> {
                        Surface(
                            shape = islandShape,
                            color = islandColor,
                            border = islandBorder,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            right()
                        }
                    }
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
                            .cursorForHorizontalResize()
                            .hoverable(leftInteractionSource)
                            .width(10.dp)
                            .fillMaxHeight(),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .width(3.dp)
                                .height(48.dp)
                                .background(leftHandleColor, RoundedCornerShape(999.dp)),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalSplitPaneApi::class)
@Preview
@Composable
private fun ThreePaneLayout_Preview() {
    AdbPadTheme {
        ThreePaneLayout(
            splitterState = rememberSplitPaneState(initialPositionPercentage = 0.25f),
            rightSplitterState = rememberSplitPaneState(initialPositionPercentage = 0.75f),
            left = { Text("Left") },
            center = { Text("Center") },
            right = { Text("Right") },
        )
    }
}
