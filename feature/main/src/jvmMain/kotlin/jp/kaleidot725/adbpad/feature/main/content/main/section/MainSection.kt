package jp.kaleidot725.adbpad.feature.main.content.main.section

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import jp.kaleidot725.adbpad.domain.model.MainCategory
import jp.kaleidot725.adbpad.domain.model.setting.WindowSize
import jp.kaleidot725.adbpad.feature.main.content.main.MainAction
import jp.kaleidot725.adbpad.feature.main.content.main.MainDialog
import jp.kaleidot725.adbpad.feature.main.content.main.MainState
import jp.kaleidot725.adbpad.feature.main.content.main.component.AdbErrorDialog
import jp.kaleidot725.adbpad.ui.layout.ScreenLayout
import jp.kaleidot725.adbpad.ui.layout.cursorForHorizontalResize
import jp.kaleidot725.adbpad.ui.rail.NavigationRail
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.SplitPaneState
import org.jetbrains.compose.splitpane.rememberSplitPaneState
import java.awt.MouseInfo

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun MainSection(
    state: MainState,
    onAction: (MainAction) -> Unit,
    topContent: @Composable () -> Unit,
    embedTopBarInTitleBar: Boolean = false,
    railExpandedWidth: Dp = 208.dp,
    railDragWidth: Dp? = null,
    onRailDragStart: () -> Unit = {},
    onRailDragDelta: (Dp) -> Unit = {},
    onRailDragEnd: () -> Unit = {},
    commandContent: @Composable (SplitPaneState) -> Unit,
    textCommandContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    screenshotContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    scrcpyNewDisplayContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    appContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    rightContent: (@Composable () -> Unit)? = null,
) {
    AdbPadTheme(
        isDark = state.isDark == true,
        appearance = state.appearance,
        accentColor = state.accentColor,
        fontScale = state.fontScale,
        language = state.language,
    ) {
        MainWorkspaceBody(
            state = state,
            onMainAction = onAction,
            topContent = topContent,
            embedTopBarInTitleBar = embedTopBarInTitleBar,
            railExpandedWidth = railExpandedWidth,
            railDragWidth = railDragWidth,
            onRailDragStart = onRailDragStart,
            onRailDragDelta = onRailDragDelta,
            onRailDragEnd = onRailDragEnd,
            commandContent = commandContent,
            textCommandContent = textCommandContent,
            screenshotContent = screenshotContent,
            scrcpyNewDisplayContent = scrcpyNewDisplayContent,
            appContent = appContent,
            rightContent = rightContent,
        )
    }
}

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
private fun MainWorkspaceBody(
    state: MainState,
    onMainAction: (MainAction) -> Unit,
    topContent: @Composable () -> Unit,
    embedTopBarInTitleBar: Boolean = false,
    railExpandedWidth: Dp = 208.dp,
    railDragWidth: Dp? = null,
    onRailDragStart: () -> Unit = {},
    onRailDragDelta: (Dp) -> Unit = {},
    onRailDragEnd: () -> Unit = {},
    commandContent: @Composable (SplitPaneState) -> Unit,
    textCommandContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    screenshotContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    scrcpyNewDisplayContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    appContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    rightContent: (@Composable () -> Unit)? = null,
) {
    val commandSplitPaneState = rememberSplitPaneState(initialPositionPercentage = 0.7f)
    val textSplitPaneState = rememberSplitPaneState(initialPositionPercentage = 0.1f)
    val textRightSplitPaneState = rememberSplitPaneState(initialPositionPercentage = 0.8f)
    val screenshotSplitPaneState = rememberSplitPaneState(initialPositionPercentage = 0.1f)
    val screenshotRightSplitPaneState = rememberSplitPaneState(initialPositionPercentage = 0.8f)
    val scrcpyNewDisplaySplitPaneState = rememberSplitPaneState(initialPositionPercentage = 0.1f)
    val scrcpyNewDisplayRightSplitPaneState = rememberSplitPaneState(initialPositionPercentage = 0.8f)
    val appSplitPaneState = rememberSplitPaneState(initialPositionPercentage = 0.1f)
    val appRightSplitPaneState = rememberSplitPaneState(initialPositionPercentage = 0.8f)

    Crossfade(state.language) {
        val commandCategoryContent = remember { movableContentOf { commandContent(commandSplitPaneState) } }
        val textCommandCategoryContent =
            remember { movableContentOf { textCommandContent(textSplitPaneState, textRightSplitPaneState) } }
        val screenshotCategoryContent =
            remember { movableContentOf { screenshotContent(screenshotSplitPaneState, screenshotRightSplitPaneState) } }
        val scrcpyNewDisplayCategoryContent =
            remember {
                movableContentOf { scrcpyNewDisplayContent(scrcpyNewDisplaySplitPaneState, scrcpyNewDisplayRightSplitPaneState) }
            }
        val appCategoryContent =
            remember { movableContentOf { appContent(appSplitPaneState, appRightSplitPaneState) } }

        Surface {
            if (embedTopBarInTitleBar) {
                topContent()
            }
            ScreenLayout(
                top = if (embedTopBarInTitleBar) null else topContent,
                navigationRail = {
                    NavigationRail(
                        category = state.category,
                        isCollapsed = state.isNavigationRailCollapsed,
                        expandedWidth = railExpandedWidth,
                        overrideWidth = railDragWidth,
                        onSelectCategory = { onMainAction(MainAction.ClickCategory(it)) },
                        onOpenSetting = { onMainAction(MainAction.OpenSetting) },
                    )
                },
                navigationRailResizeHandle = {
                    RailResizeHandle(
                        onDragStart = onRailDragStart,
                        onDragDelta = onRailDragDelta,
                        onDragEnd = onRailDragEnd,
                    )
                },
                content = {
                    Box(Modifier.fillMaxSize()) {
                        CategoryContentLayer(
                            isSelected = state.category == MainCategory.Command,
                            content = commandCategoryContent,
                        )
                        CategoryContentLayer(
                            isSelected = state.category == MainCategory.Text,
                            content = textCommandCategoryContent,
                        )
                        CategoryContentLayer(
                            isSelected = state.category == MainCategory.Screenshot,
                            content = screenshotCategoryContent,
                        )
                        CategoryContentLayer(
                            isSelected = state.category == MainCategory.ScrcpyNewDisplay,
                            content = scrcpyNewDisplayCategoryContent,
                        )
                        CategoryContentLayer(
                            isSelected = state.category == MainCategory.App,
                            content = appCategoryContent,
                        )
                        CategoryContentLayer(
                            isSelected = state.category == MainCategory.File,
                            content = { Box(Modifier.fillMaxSize()) },
                        )
                    }
                },
                right = rightContent,
                dialog = {
                    when (state.dialog) {
                        MainDialog.AdbError -> AdbErrorDialog(onOpenSetting = { onMainAction(MainAction.OpenSetting) })
                        else -> Unit
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun RailResizeHandle(
    onDragStart: () -> Unit,
    onDragDelta: (Dp) -> Unit,
    onDragEnd: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    var isDragging by remember { mutableStateOf(false) }
    val handleColor by animateColorAsState(
        if (isHovered || isDragging) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        } else {
            Color.Transparent
        },
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .fillMaxHeight()
                .width(10.dp)
                .cursorForHorizontalResize()
                .hoverable(interactionSource)
                .pointerInput(Unit) {
                    var lastScreenX = 0
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDragging = true
                            lastScreenX = MouseInfo.getPointerInfo()?.location?.x ?: 0
                            onDragStart()
                        },
                        onDragEnd = {
                            isDragging = false
                            onDragEnd()
                        },
                        onDragCancel = {
                            isDragging = false
                            onDragEnd()
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val currentScreenX = MouseInfo.getPointerInfo()?.location?.x ?: lastScreenX
                            val deltaPx = currentScreenX - lastScreenX
                            if (deltaPx != 0) {
                                lastScreenX = currentScreenX
                                onDragDelta(deltaPx.dp)
                            }
                        },
                    )
                },
    ) {
        Box(
            modifier =
                Modifier
                    .width(3.dp)
                    .height(48.dp)
                    .background(handleColor, RoundedCornerShape(999.dp)),
        )
    }
}

@Composable
private fun CategoryContentLayer(
    isSelected: Boolean,
    content: @Composable () -> Unit,
) {
    val inactiveModifier =
        if (isSelected) {
            Modifier
        } else {
            Modifier.pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        event.changes.forEach { it.consume() }
                    }
                }
            }
        }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .alpha(if (isSelected) 1f else 0f)
                .zIndex(if (isSelected) 1f else 0f)
                .focusProperties { canFocus = isSelected }
                .then(inactiveModifier),
    ) {
        content()
    }
}

@OptIn(ExperimentalSplitPaneApi::class)
@Preview
@Composable
private fun MainSection_Preview() {
    MainSection(
        state = MainState(isDark = false, size = WindowSize.DEFAULT),
        onAction = {},
        topContent = {},
        commandContent = {},
        textCommandContent = { _, _ -> },
        screenshotContent = { _, _ -> },
        scrcpyNewDisplayContent = { _, _ -> },
        appContent = { _, _ -> },
    )
}
