package jp.kaleidot725.adbpad

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.rememberWindowState
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.adbpad.feature.devicesetting.DeviceSettingsHost
import jp.kaleidot725.adbpad.ui.strings.toAppStrings
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.paletteFor
import jp.kaleidot725.adbpad.ui.theme.resolveThemeVariant
import jp.kaleidot725.adbpad.ui.topbar.adbTopBarBackdrop
import jp.kaleidot725.pulse.navigation.rememberPulseNavEntryDecorators
import org.jetbrains.jewel.foundation.theme.JewelTheme
import org.jetbrains.jewel.intui.standalone.theme.IntUiTheme
import org.jetbrains.jewel.intui.standalone.theme.darkThemeDefinition
import org.jetbrains.jewel.intui.standalone.theme.default
import org.jetbrains.jewel.intui.standalone.theme.lightThemeDefinition
import org.jetbrains.jewel.intui.window.decoratedWindow
import org.jetbrains.jewel.ui.ComponentStyling
import org.jetbrains.jewel.ui.component.Text
import org.jetbrains.jewel.window.DecoratedWindow
import org.jetbrains.jewel.window.TitleBar
import org.jetbrains.jewel.window.newFullscreenControls
import java.awt.Dimension

private data object DeviceSettingsRoute : NavKey

@Composable
fun DeviceSettingsWindow(
    device: Device,
    appearance: Appearance,
    accentColor: AccentColor,
    fontScale: FontScale,
    language: LanguageType,
    iconPainter: Painter?,
    onCloseRequest: () -> Unit,
) {
    val backStack = remember { mutableStateListOf<NavKey>(DeviceSettingsRoute) }
    val systemDark = isSystemInDarkTheme()
    val strings = language.toAppStrings()
    val themeVariant = resolveThemeVariant(appearance, systemDark)
    val useDark = themeVariant.isDark
    val palette = paletteFor(themeVariant)
    val windowTitle = "${strings.deviceSettingsTitle} — ${device.displayName}"

    val themeDefinition =
        if (useDark) JewelTheme.darkThemeDefinition() else JewelTheme.lightThemeDefinition()
    val titleBarStyle =
        createTitleBarStyle(
            useDark = useDark,
            fg = palette.fgDefault,
            border = palette.borderDefault,
            hover = palette.canvasInset,
            pressed = palette.borderMuted,
        )

    IntUiTheme(
        theme = themeDefinition,
        styling = ComponentStyling.default().decoratedWindow(titleBarStyle = titleBarStyle),
    ) {
        DecoratedWindow(
            onCloseRequest = onCloseRequest,
            title = windowTitle,
            icon = iconPainter,
            state = rememberWindowState(width = 860.dp, height = 600.dp),
        ) {
            LaunchedEffect(window) {
                window.minimumSize = Dimension(720, 480)
            }

            TitleBar(Modifier.newFullscreenControls().adbTopBarBackdrop(themeVariant, rightIllustrationInsetDp = 42f)) {
                Text(
                    text = windowTitle,
                    color = palette.fgDefault,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            AdbPadTheme(
                isDark = systemDark,
                appearance = appearance,
                accentColor = accentColor,
                fontScale = fontScale,
                language = language,
            ) {
                NavDisplay(
                    backStack = backStack,
                    onBack = onCloseRequest,
                    entryDecorators = rememberPulseNavEntryDecorators(),
                    entryProvider =
                        entryProvider {
                            entry<DeviceSettingsRoute> {
                                DeviceSettingsHost(onDismiss = onCloseRequest)
                            }
                        },
                )
            }
        }
    }
}
