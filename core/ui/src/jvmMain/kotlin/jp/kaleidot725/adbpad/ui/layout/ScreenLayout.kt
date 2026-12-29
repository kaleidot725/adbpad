package jp.kaleidot725.adbpad.ui.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor

@Composable
fun ScreenLayout(
    top: (@Composable () -> Unit)? = null,
    navigationRail: @Composable () -> Unit,
    navigationRailResizeHandle: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
    right: (@Composable () -> Unit)? = null,
    dialog: @Composable () -> Unit,
    bottom: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(UserColor.getCanvasBrush()),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (top != null) {
                top()
            }
            val topPadding = if (top == null) 10.dp else 4.dp
            Row(modifier = Modifier.weight(1f)) {
                Box(modifier = Modifier.padding(top = if (top == null) 6.dp else 0.dp)) { navigationRail() }
                if (navigationRailResizeHandle != null) {
                    Box(modifier = Modifier.fillMaxHeight().padding(top = topPadding, bottom = 10.dp)) {
                        navigationRailResizeHandle()
                    }
                }
                Box(
                    Modifier
                        .weight(1f)
                        .padding(
                            start = if (navigationRailResizeHandle != null) 0.dp else 4.dp,
                            end = if (right != null) 0.dp else 10.dp,
                            top = topPadding,
                            bottom = 10.dp,
                        ),
                ) {
                    content()
                }
                if (right != null) {
                    Box { right() }
                }
            }
            if (bottom != null) {
                bottom()
            }
        }
        dialog()
    }
}

@Preview
@Composable
private fun ScreenLayout_Preview() {
    AdbPadTheme {
        ScreenLayout(
            navigationRail = {
                Box(Modifier.width(50.dp).fillMaxHeight().background(Color.Yellow))
            },
            content = {
                Box(Modifier.fillMaxSize().background(Color.Blue))
            },
            right = {
                Box(Modifier.width(60.dp).fillMaxHeight().background(Color.Green))
            },
            dialog = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}
