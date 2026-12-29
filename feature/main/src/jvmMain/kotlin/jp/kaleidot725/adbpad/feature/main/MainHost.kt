package jp.kaleidot725.adbpad.feature.main

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.domain.model.setting.WindowSize
import jp.kaleidot725.adbpad.ui.screen.main.MainScreen
import jp.kaleidot725.adbpad.ui.screen.main.MainStateHolder
import jp.kaleidot725.adbpad.ui.screen.main.state.MainAction
import jp.kaleidot725.adbpad.ui.section.top.TopSection
import jp.kaleidot725.adbpad.ui.section.top.TopStateHolder
import jp.kaleidot725.pulse.mvi.PulseContent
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
    commandContent: @Composable (SplitPaneState) -> Unit,
    textCommandContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    screenshotContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    scrcpyNewDisplayContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    appContent: @Composable (SplitPaneState, SplitPaneState) -> Unit,
    settingContent: @Composable () -> Unit,
    deviceSettingsContent: @Composable () -> Unit,
) {
    val koin = GlobalContext.get()
    val mainViewModel = rememberPulseViewModel { koin.get<MainStateHolder>() }
    val topViewModel = rememberPulseViewModel { koin.get<TopStateHolder>() }
    val container =
        rememberPulseContainer {
            koin.get<MainContainer> { parametersOf(listOf(mainViewModel, topViewModel)) }
        }

    PulseHost(container = container) { _, _ ->
        PulseContent(viewModel = mainViewModel) { state, onAction ->
            if (state.size == WindowSize.UNKNOWN) return@PulseContent
            if (state.isDark == null) return@PulseContent
            MainScreen(
                state = state,
                onAction = onAction,
                onExitApplication = onExitApplication,
                topContent = {
                    PulseContent(viewModel = topViewModel) { topState, onTopAction ->
                        TopSection(
                            topState = topState,
                            onTopAction = onTopAction,
                            onOpenDeviceSettings = { device -> onAction(MainAction.OpenDeviceSettings(device)) },
                            onToggleNavigationRail = { onAction(MainAction.ToggleNavigationRail) },
                        )
                    }
                },
                commandContent = commandContent,
                textCommandContent = textCommandContent,
                screenshotContent = screenshotContent,
                scrcpyNewDisplayContent = scrcpyNewDisplayContent,
                appContent = appContent,
                settingContent = settingContent,
                deviceSettingsContent = deviceSettingsContent,
            )
        }
    }
}
