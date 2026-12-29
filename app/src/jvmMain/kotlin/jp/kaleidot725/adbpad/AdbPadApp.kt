package jp.kaleidot725.adbpad

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.adbpad.domain.model.setting.WindowSize
import jp.kaleidot725.adbpad.feature.appmanager.AppManagerHost
import jp.kaleidot725.adbpad.feature.command.CommandHost
import jp.kaleidot725.adbpad.feature.main.MainHost
import jp.kaleidot725.adbpad.feature.main.content.top.TopAction
import jp.kaleidot725.adbpad.feature.main.content.top.TopState
import jp.kaleidot725.adbpad.feature.mirror.MirrorHost
import jp.kaleidot725.adbpad.feature.newdisplay.ScrcpyNewDisplayHost
import jp.kaleidot725.adbpad.feature.screenshot.ScreenshotHost
import jp.kaleidot725.adbpad.feature.text.TextCommandHost
import jp.kaleidot725.pulse.navigation.rememberPulseNavEntryDecorators
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi

private data object MainRoute : NavKey

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun AdbPadApp(
    onExitApplication: () -> Unit,
    onLanguageChanged: (LanguageType) -> Unit = {},
    onThemeChanged: (Boolean) -> Unit = {},
    onAppearanceChanged: (Appearance, AccentColor) -> Unit = { _, _ -> },
    onFontScaleChanged: (FontScale) -> Unit = {},
    onWindowSizeChanged: (WindowSize) -> Unit = {},
    onOpenSettingsWindow: () -> Unit = {},
    onOpenDeviceSettingsWindow: (Device) -> Unit = {},
    isNavigationRailCollapsed: Boolean? = null,
    railExpandedWidth: Dp = 208.dp,
    railDragWidth: Dp? = null,
    onRailDragStart: () -> Unit = {},
    onRailDragDelta: (Dp) -> Unit = {},
    onRailDragEnd: () -> Unit = {},
    onTopStateSync: ((TopState, (TopAction) -> Unit) -> Unit)? = null,
    isMirrorPaneVisible: Boolean = false,
    mirrorPaneWidth: Dp = 380.dp,
    onMirrorPaneResizeDelta: (Dp) -> Unit = {},
    onCloseMirrorPane: () -> Unit = {},
) {
    val backStack = remember { mutableStateListOf<NavKey>(MainRoute) }

    NavDisplay(
        backStack = backStack,
        onBack = {},
        entryDecorators = rememberPulseNavEntryDecorators(),
        entryProvider =
            entryProvider {
                entry<MainRoute> {
                    MainHost(
                        onExitApplication = onExitApplication,
                        onLanguageChanged = onLanguageChanged,
                        onThemeChanged = onThemeChanged,
                        onAppearanceChanged = onAppearanceChanged,
                        onFontScaleChanged = onFontScaleChanged,
                        onWindowSizeChanged = onWindowSizeChanged,
                        onOpenSettingsWindow = onOpenSettingsWindow,
                        onOpenDeviceSettingsWindow = onOpenDeviceSettingsWindow,
                        isNavigationRailCollapsed = isNavigationRailCollapsed,
                        railExpandedWidth = railExpandedWidth,
                        railDragWidth = railDragWidth,
                        onRailDragStart = onRailDragStart,
                        onRailDragDelta = onRailDragDelta,
                        onRailDragEnd = onRailDragEnd,
                        onTopStateSync = onTopStateSync,
                        commandContent = { splitterState ->
                            CommandHost(splitterState = splitterState)
                        },
                        textCommandContent = { splitterState, rightSplitterState ->
                            TextCommandHost(
                                splitterState = splitterState,
                                rightSplitterState = rightSplitterState,
                            )
                        },
                        screenshotContent = { splitterState, rightSplitterState ->
                            ScreenshotHost(
                                splitterState = splitterState,
                                rightSplitterState = rightSplitterState,
                            )
                        },
                        scrcpyNewDisplayContent = { splitterState, rightSplitterState ->
                            ScrcpyNewDisplayHost(
                                splitterState = splitterState,
                                rightSplitterState = rightSplitterState,
                            )
                        },
                        appContent = { splitterState, rightSplitterState ->
                            AppManagerHost(
                                splitterState = splitterState,
                                rightSplitterState = rightSplitterState,
                            )
                        },
                        rightContent =
                            if (isMirrorPaneVisible) {
                                {
                                    MirrorHost(
                                        onClose = onCloseMirrorPane,
                                        paneWidth = mirrorPaneWidth,
                                        onResizeDelta = onMirrorPaneResizeDelta,
                                    )
                                }
                            } else {
                                null
                            },
                    )
                }
            },
    )
}
