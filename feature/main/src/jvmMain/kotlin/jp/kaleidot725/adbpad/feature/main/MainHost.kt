package jp.kaleidot725.adbpad.feature.main

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.adbpad.domain.model.setting.WindowSize
import jp.kaleidot725.adbpad.feature.main.content.main.MainAction
import jp.kaleidot725.adbpad.feature.main.content.main.MainContent
import jp.kaleidot725.adbpad.feature.main.content.main.MainViewModel
import jp.kaleidot725.adbpad.feature.main.content.top.TopAction
import jp.kaleidot725.adbpad.feature.main.content.top.TopContent
import jp.kaleidot725.adbpad.feature.main.content.top.TopState
import jp.kaleidot725.adbpad.feature.main.content.top.TopViewModel
import jp.kaleidot725.pulse.mvi.PulseHost
import jp.kaleidot725.pulse.navigation.rememberPulseContainer
import jp.kaleidot725.pulse.navigation.rememberPulseViewModel
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.SplitPaneState
import org.koin.core.context.GlobalContext
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun MainHost(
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
    commandContent: @Composable (SplitPaneState) -> Unit,
    textCommandContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    screenshotContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    scrcpyNewDisplayContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    appContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    rightContent: (@Composable () -> Unit)? = null,
) {
    val koin = GlobalContext.get()
    val mainViewModel = rememberPulseViewModel { koin.get<MainViewModel>() }
    val topViewModel = rememberPulseViewModel { koin.get<TopViewModel>() }
    val container =
        rememberPulseContainer {
            koin.get<MainContainer> { parametersOf(listOf(mainViewModel, topViewModel)) }
        }

    PulseHost(container = container) { _, _ ->
        MainContent(
            viewModel = mainViewModel,
            onExitApplication = onExitApplication,
            onLanguageChanged = onLanguageChanged,
            onThemeChanged = onThemeChanged,
            onAppearanceChanged = onAppearanceChanged,
            onFontScaleChanged = onFontScaleChanged,
            onWindowSizeChanged = onWindowSizeChanged,
            onOpenSettingsWindow = onOpenSettingsWindow,
            onOpenDeviceSettingsWindow = onOpenDeviceSettingsWindow,
            isNavigationRailCollapsed = isNavigationRailCollapsed,
            embedTopBarInTitleBar = onTopStateSync != null,
            railExpandedWidth = railExpandedWidth,
            railDragWidth = railDragWidth,
            onRailDragStart = onRailDragStart,
            onRailDragDelta = onRailDragDelta,
            onRailDragEnd = onRailDragEnd,
            topContent = { onMainAction ->
                TopContent(
                    viewModel = topViewModel,
                    onOpenDeviceSettings = { device -> onOpenDeviceSettingsWindow(device) },
                    onToggleNavigationRail = { onMainAction(MainAction.ToggleNavigationRail) },
                    onTopStateSync = onTopStateSync,
                )
            },
            commandContent = commandContent,
            textCommandContent = textCommandContent,
            screenshotContent = screenshotContent,
            scrcpyNewDisplayContent = scrcpyNewDisplayContent,
            appContent = appContent,
            rightContent = rightContent,
        )
    }
}
