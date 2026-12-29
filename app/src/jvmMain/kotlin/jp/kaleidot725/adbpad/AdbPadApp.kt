package jp.kaleidot725.adbpad

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import jp.kaleidot725.adbpad.feature.appmanager.AppManagerHost
import jp.kaleidot725.adbpad.feature.command.CommandHost
import jp.kaleidot725.adbpad.feature.devicesetting.DeviceSettingsHost
import jp.kaleidot725.adbpad.feature.main.MainHost
import jp.kaleidot725.adbpad.feature.newdisplay.ScrcpyNewDisplayHost
import jp.kaleidot725.adbpad.feature.screenshot.ScreenshotHost
import jp.kaleidot725.adbpad.feature.setting.SettingHost
import jp.kaleidot725.adbpad.feature.text.TextCommandHost
import jp.kaleidot725.pulse.navigation.rememberPulseNavEntryDecorators
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi

private data object MainRoute : NavKey

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun AdbPadApp(onExitApplication: () -> Unit) {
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
                        settingContent = {
                            SettingHost()
                        },
                        deviceSettingsContent = {
                            DeviceSettingsHost()
                        },
                    )
                }
            },
    )
}
