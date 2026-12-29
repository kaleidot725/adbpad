package jp.kaleidot725.adbpad

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import com.github.michaelbull.result.getOr
import jp.kaleidot725.adbpad.di.dataModule
import jp.kaleidot725.adbpad.di.domainModule
import jp.kaleidot725.adbpad.di.featureModule
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.adbpad.domain.model.setting.WindowSize
import jp.kaleidot725.adbpad.domain.model.setting.WindowSizePreset
import jp.kaleidot725.adbpad.domain.repository.DeviceMirrorRepository
import jp.kaleidot725.adbpad.domain.repository.SettingRepository
import jp.kaleidot725.adbpad.domain.usecase.ShutdownAppUseCase
import jp.kaleidot725.adbpad.feature.main.content.top.TopAction
import jp.kaleidot725.adbpad.feature.main.content.top.TopState
import jp.kaleidot725.adbpad.feature.main.content.top.component.TopBarLeftControls
import jp.kaleidot725.adbpad.feature.main.content.top.component.TopBarRightControls
import jp.kaleidot725.adbpad.ui.strings.title
import jp.kaleidot725.adbpad.ui.strings.toAppStrings
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.paletteFor
import jp.kaleidot725.adbpad.ui.theme.resolveThemeVariant
import jp.kaleidot725.adbpad.ui.topbar.adbTopBarBackdrop
import kotlinx.coroutines.runBlocking
import org.jetbrains.jewel.foundation.theme.JewelTheme
import org.jetbrains.jewel.intui.standalone.theme.IntUiTheme
import org.jetbrains.jewel.intui.standalone.theme.darkThemeDefinition
import org.jetbrains.jewel.intui.standalone.theme.default
import org.jetbrains.jewel.intui.standalone.theme.lightThemeDefinition
import org.jetbrains.jewel.intui.window.decoratedWindow
import org.jetbrains.jewel.intui.window.styling.dark
import org.jetbrains.jewel.intui.window.styling.light
import org.jetbrains.jewel.ui.ComponentStyling
import org.jetbrains.jewel.ui.component.Text
import org.jetbrains.jewel.window.DecoratedWindow
import org.jetbrains.jewel.window.TitleBar
import org.jetbrains.jewel.window.newFullscreenControls
import org.jetbrains.jewel.window.styling.TitleBarColors
import org.jetbrains.jewel.window.styling.TitleBarStyle
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import java.awt.Dimension
import java.awt.Taskbar
import javax.imageio.ImageIO

private val RAIL_COLLAPSE_THRESHOLD = 120.dp
private val RAIL_MAX_EXPANDED_WIDTH = 280.dp
private val RAIL_COLLAPSED_WIDTH = 44.dp
private val RAIL_DEFAULT_EXPANDED_WIDTH = 208.dp
private val MIRROR_MIN_WIDTH = 260.dp
private val MIRROR_DEFAULT_WIDTH = 380.dp
private val MIRROR_MAX_WIDTH = 760.dp
private val TITLE_CENTER_VISIBLE_BREAKPOINT = 1080.dp

fun main() {
    System.setProperty("apple.laf.useScreenMenuBar", "true")
    System.setProperty("apple.awt.application.name", "AdbPad")

    val appIconImage =
        runCatching {
            Thread
                .currentThread()
                .contextClassLoader
                .getResourceAsStream("icon.png")
                ?.use { ImageIO.read(it) }
        }.getOrNull()
    if (appIconImage != null) {
        runCatching {
            if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
                Taskbar.getTaskbar().iconImage = appIconImage
            }
        }
    }
    val appIconPainter = appIconImage?.let { BitmapPainter(it.toComposeImageBitmap()) }

    startKoin {
        modules(
            dataModule,
            domainModule,
            featureModule,
        )
    }

    val koin = GlobalContext.get()
    val settingRepository = koin.get<SettingRepository>()
    val deviceMirrorRepository = koin.get<DeviceMirrorRepository>()
    val shutdownAppUseCase = koin.get<ShutdownAppUseCase>()
    val initialSize = runBlocking { settingRepository.getWindowSize().getOr(WindowSize.DEFAULT).normalized() }
    val initialLanguage = runBlocking { settingRepository.getLanguage().getOr(LanguageType.ENGLISH) }
    val initialAppearance = runBlocking { settingRepository.getAppearance().getOr(Appearance.SYSTEM) }
    val initialAccentColor = runBlocking { settingRepository.getAccentColor().getOr(AccentColor.GREEN) }
    val initialFontScale = runBlocking { settingRepository.getFontScale().getOr(FontScale.SCALE_100) }

    application {
        val windowState =
            remember {
                WindowState(width = initialSize.width.dp, height = initialSize.height.dp)
            }
        var isAlwaysOnTop by remember { mutableStateOf(false) }
        var language by remember { mutableStateOf(initialLanguage) }
        var appearance by remember { mutableStateOf(initialAppearance) }
        var accentColor by remember { mutableStateOf(initialAccentColor) }
        var fontScale by remember { mutableStateOf(initialFontScale) }
        var appliedWindowSize by remember { mutableStateOf(initialSize) }
        var showSettingsWindow by remember { mutableStateOf(false) }
        var deviceSettingsTarget by remember { mutableStateOf<Device?>(null) }
        var isMirrorPaneVisible by remember { mutableStateOf(false) }
        var mirrorPaneWidth by remember { mutableStateOf(MIRROR_DEFAULT_WIDTH) }

        LaunchedEffect(deviceMirrorRepository) {
            deviceMirrorRepository.openPaneRequests.collect {
                isMirrorPaneVisible = true
            }
        }

        var isRailCollapsed by remember { mutableStateOf(false) }
        var railExpandedWidth by remember { mutableStateOf(RAIL_DEFAULT_EXPANDED_WIDTH) }
        var railDragWidth by remember { mutableStateOf<Dp?>(null) }
        val effectiveRailCollapsed =
            railDragWidth?.let { it < RAIL_COLLAPSE_THRESHOLD } ?: isRailCollapsed

        var topBarState by remember { mutableStateOf(TopState()) }
        var topBarActionHandler by remember { mutableStateOf<(TopAction) -> Unit>({}) }

        val systemDark = isSystemInDarkTheme()
        val themeVariant = resolveThemeVariant(appearance, systemDark)
        val useDark = themeVariant.isDark
        val palette = paletteFor(themeVariant)
        val strings = language.toAppStrings()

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
                title = strings.windowTitle,
                icon = appIconPainter,
                state = windowState,
                alwaysOnTop = isAlwaysOnTop,
                onCloseRequest = {
                    runBlocking { deviceMirrorRepository.stop() }
                    shutdownAppUseCase()
                    exitApplication()
                },
            ) {
                LaunchedEffect(window) {
                    window.minimumSize = Dimension(WindowSize.MIN.width, WindowSize.MIN.height)
                }

                TitleBar(
                    Modifier
                        .newFullscreenControls()
                        .adbTopBarBackdrop(themeVariant, rightIllustrationInsetDp = 56f),
                ) {
                    Box(
                        modifier = Modifier.align(Alignment.Start).padding(start = 6.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        AdbPadTheme(
                            isDark = systemDark,
                            appearance = appearance,
                            accentColor = accentColor,
                            language = language,
                        ) {
                            TopBarLeftControls(
                                topState = topBarState,
                                onTopAction = topBarActionHandler,
                                onOpenDeviceSettings = { device -> deviceSettingsTarget = device },
                                isMirrorPaneVisible = isMirrorPaneVisible,
                                onToggleMirrorPane = { isMirrorPaneVisible = !isMirrorPaneVisible },
                            )
                        }
                    }

                    if (windowState.size.width >= TITLE_CENTER_VISIBLE_BREAKPOINT) {
                        Text(
                            text = strings.windowTitle,
                            color = palette.fgDefault,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    Box(
                        modifier = Modifier.align(Alignment.End).padding(end = 6.dp),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        AdbPadTheme(
                            isDark = systemDark,
                            appearance = appearance,
                            accentColor = accentColor,
                            language = language,
                        ) {
                            TopBarRightControls(
                                topState = topBarState,
                                onTopAction = topBarActionHandler,
                                onOpenSettings = { showSettingsWindow = true },
                            )
                        }
                    }
                }

                MenuBar {
                    Menu(strings.menuWindow) {
                        CheckboxItem(
                            text = strings.menuWindowMaximize,
                            checked = windowState.placement == WindowPlacement.Maximized,
                            onCheckedChange = {
                                windowState.placement =
                                    if (windowState.placement == WindowPlacement.Maximized) {
                                        WindowPlacement.Floating
                                    } else {
                                        WindowPlacement.Maximized
                                    }
                            },
                        )
                        CheckboxItem(
                            text = strings.menuWindowMinimize,
                            checked = windowState.isMinimized,
                            onCheckedChange = {
                                windowState.isMinimized = !windowState.isMinimized
                            },
                        )
                        CheckboxItem(
                            text = strings.menuWindowFullscreen,
                            checked = windowState.placement == WindowPlacement.Fullscreen,
                            onCheckedChange = {
                                windowState.placement =
                                    if (windowState.placement == WindowPlacement.Fullscreen) {
                                        WindowPlacement.Floating
                                    } else {
                                        WindowPlacement.Fullscreen
                                    }
                            },
                        )
                        CheckboxItem(
                            text = strings.menuWindowAlwaysOnTop,
                            checked = isAlwaysOnTop,
                            onCheckedChange = {
                                isAlwaysOnTop = !isAlwaysOnTop
                            },
                        )
                        Separator()
                        WindowSizePreset.entries.forEach { preset ->
                            Item(
                                text = preset.title(strings),
                                onClick = {
                                    windowState.placement = WindowPlacement.Floating
                                    windowState.size = DpSize(preset.size.width.dp, preset.size.height.dp)
                                    appliedWindowSize = preset.size
                                },
                            )
                        }
                    }
                }

                DisposableEffect(Unit) {
                    onDispose {
                        runBlocking {
                            settingRepository.updateWindowSize(
                                WindowSize(width = window.width, height = window.height).normalized(),
                            )
                        }
                    }
                }

                AdbPadApp(
                    onExitApplication = ::exitApplication,
                    onLanguageChanged = { language = it },
                    onAppearanceChanged = { nextAppearance, nextAccent ->
                        appearance = nextAppearance
                        accentColor = nextAccent
                    },
                    onFontScaleChanged = { fontScale = it },
                    onWindowSizeChanged = { nextSize ->
                        val normalized = nextSize.normalized()
                        if (normalized != appliedWindowSize) {
                            appliedWindowSize = normalized
                            windowState.placement = WindowPlacement.Floating
                            windowState.size = DpSize(normalized.width.dp, normalized.height.dp)
                        }
                    },
                    onOpenSettingsWindow = { showSettingsWindow = true },
                    onOpenDeviceSettingsWindow = { device -> deviceSettingsTarget = device },
                    isNavigationRailCollapsed = effectiveRailCollapsed,
                    railExpandedWidth = railExpandedWidth,
                    railDragWidth = railDragWidth,
                    onRailDragStart = {
                        railDragWidth = if (isRailCollapsed) RAIL_COLLAPSED_WIDTH else railExpandedWidth
                    },
                    onRailDragDelta = { deltaDp ->
                        val current = railDragWidth ?: if (isRailCollapsed) RAIL_COLLAPSED_WIDTH else railExpandedWidth
                        railDragWidth = (current + deltaDp).coerceIn(RAIL_COLLAPSED_WIDTH, RAIL_MAX_EXPANDED_WIDTH)
                    },
                    onRailDragEnd = {
                        val finalWidth = railDragWidth
                        if (finalWidth != null) {
                            if (finalWidth < RAIL_COLLAPSE_THRESHOLD) {
                                isRailCollapsed = true
                            } else {
                                isRailCollapsed = false
                                railExpandedWidth = finalWidth.coerceIn(RAIL_COLLAPSE_THRESHOLD, RAIL_MAX_EXPANDED_WIDTH)
                            }
                        }
                        railDragWidth = null
                    },
                    onTopStateSync = { nextState, nextHandler ->
                        topBarState = nextState
                        topBarActionHandler = nextHandler
                    },
                    isMirrorPaneVisible = isMirrorPaneVisible,
                    mirrorPaneWidth = mirrorPaneWidth,
                    onMirrorPaneResizeDelta = { deltaDp ->
                        mirrorPaneWidth = (mirrorPaneWidth - deltaDp).coerceIn(MIRROR_MIN_WIDTH, MIRROR_MAX_WIDTH)
                    },
                    onCloseMirrorPane = { isMirrorPaneVisible = false },
                )
            }
        }

        if (showSettingsWindow) {
            SettingsWindow(
                appearance = appearance,
                accentColor = accentColor,
                fontScale = fontScale,
                language = language,
                iconPainter = appIconPainter,
                onCloseRequest = { showSettingsWindow = false },
            )
        }

        val targetDevice = deviceSettingsTarget
        if (targetDevice != null) {
            DeviceSettingsWindow(
                device = targetDevice,
                appearance = appearance,
                accentColor = accentColor,
                fontScale = fontScale,
                language = language,
                iconPainter = appIconPainter,
                onCloseRequest = { deviceSettingsTarget = null },
            )
        }
    }
}

@Composable
internal fun createTitleBarStyle(
    useDark: Boolean,
    fg: Color,
    border: Color,
    hover: Color,
    pressed: Color,
): TitleBarStyle =
    if (useDark) {
        TitleBarStyle.dark(
            colors =
                TitleBarColors.dark(
                    backgroundColor = Color.Transparent,
                    inactiveBackground = Color.Transparent,
                    contentColor = fg,
                    borderColor = border,
                    iconButtonHoveredBackground = hover,
                    iconButtonPressedBackground = pressed,
                ),
        )
    } else {
        TitleBarStyle.light(
            colors =
                TitleBarColors.light(
                    backgroundColor = Color.Transparent,
                    inactiveBackground = Color.Transparent,
                    contentColor = fg,
                    borderColor = border,
                    iconButtonHoveredBackground = hover,
                    iconButtonPressedBackground = pressed,
                ),
        )
    }
