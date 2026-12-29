package jp.kaleidot725.adbpad.feature.main.content.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.adbpad.domain.model.setting.WindowSize
import jp.kaleidot725.adbpad.feature.main.content.main.section.MainSection
import jp.kaleidot725.pulse.mvi.PulseContent
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.SplitPaneState

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun MainContent(
    viewModel: MainViewModel,
    onExitApplication: () -> Unit,
    onLanguageChanged: (LanguageType) -> Unit = {},
    onThemeChanged: (Boolean) -> Unit = {},
    onAppearanceChanged: (Appearance, AccentColor) -> Unit = { _, _ -> },
    onFontScaleChanged: (FontScale) -> Unit = {},
    onWindowSizeChanged: (WindowSize) -> Unit = {},
    onOpenSettingsWindow: () -> Unit = {},
    onOpenDeviceSettingsWindow: (Device) -> Unit = {},
    isNavigationRailCollapsed: Boolean? = null,
    embedTopBarInTitleBar: Boolean = false,
    railExpandedWidth: Dp = 208.dp,
    railDragWidth: Dp? = null,
    onRailDragStart: () -> Unit = {},
    onRailDragDelta: (Dp) -> Unit = {},
    onRailDragEnd: () -> Unit = {},
    topContent: @Composable (onMainAction: (MainAction) -> Unit) -> Unit,
    commandContent: @Composable (SplitPaneState) -> Unit,
    textCommandContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    screenshotContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    scrcpyNewDisplayContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    appContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    rightContent: (@Composable () -> Unit)? = null,
) {
    PulseContent(viewModel = viewModel) { state, onAction ->
        LaunchedEffect(state.language) {
            onLanguageChanged(state.language)
        }
        LaunchedEffect(state.isDark) {
            state.isDark?.let(onThemeChanged)
        }
        LaunchedEffect(state.appearance, state.accentColor) {
            onAppearanceChanged(state.appearance, state.accentColor)
        }
        LaunchedEffect(state.fontScale) {
            onFontScaleChanged(state.fontScale)
        }
        LaunchedEffect(state.size) {
            if (state.size != WindowSize.UNKNOWN) {
                onWindowSizeChanged(state.size)
            }
        }
        if (state.size == WindowSize.UNKNOWN) return@PulseContent
        if (state.isDark == null) return@PulseContent
        MainSection(
            state =
                if (isNavigationRailCollapsed != null) {
                    state.copy(isNavigationRailCollapsed = isNavigationRailCollapsed)
                } else {
                    state
                },
            onAction = { action ->
                when (action) {
                    MainAction.OpenSetting -> onOpenSettingsWindow()
                    is MainAction.OpenDeviceSettings -> onOpenDeviceSettingsWindow(action.device)
                    else -> onAction(action)
                }
            },
            topContent = { topContent(onAction) },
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
