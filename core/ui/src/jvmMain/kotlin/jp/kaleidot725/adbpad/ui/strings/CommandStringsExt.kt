package jp.kaleidot725.adbpad.ui.strings

import jp.kaleidot725.adbpad.domain.model.command.NormalCommand
import jp.kaleidot725.adbpad.domain.model.command.ScreenshotCommand
import jp.kaleidot725.adbpad.domain.model.setting.AccentColor
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.WindowSizePreset

fun NormalCommand.title(strings: AppStrings): String =
    when (this) {
        is NormalCommand.PointerLocationOn -> strings.commandPointerLocationOnTitle
        is NormalCommand.PointerLocationOff -> strings.commandPointerLocationOffTitle
        is NormalCommand.LayoutBorderOn -> strings.commandLayoutBorderOnTitle
        is NormalCommand.LayoutBorderOff -> strings.commandLayoutBorderOffTitle
        is NormalCommand.TapEffectOn -> strings.commandTapEffectOnTitle
        is NormalCommand.TapEffectOff -> strings.commandTapEffectOffTitle
        is NormalCommand.SleepModeOff -> strings.commandSleepModeOffTitle
        is NormalCommand.SleepModeOn -> strings.commandSleepModeOnTitle
        is NormalCommand.DarkThemeOn -> strings.commandDarkThemeOnTitle
        is NormalCommand.DarkThemeOff -> strings.commandDarkThemeOffTitle
        is NormalCommand.WifiOn -> strings.commandWifiOnTitle
        is NormalCommand.WifiOff -> strings.commandWifiOffTitle
        is NormalCommand.DataOn -> strings.commandDataOnTitle
        is NormalCommand.DataOff -> strings.commandDataOffTitle
        is NormalCommand.WifiAndDataOn -> strings.commandWifiAndDataOnTitle
        is NormalCommand.WifiAndDataOff -> strings.commandWifiAndDataOffTitle
        is NormalCommand.ScreenPinningOff -> strings.commandScreenPinningOffTitle
        is NormalCommand.EnableGestureNavigation -> strings.commandEnableGestureNavigationTitle
        is NormalCommand.EnableTwoButtonNavigation -> strings.commandEnableTwoButtonNavigationTitle
        is NormalCommand.EnableThreeButtonNavigation -> strings.commandEnableThreeButtonNavigationTitle
        is NormalCommand.AirplaneModeOn -> strings.commandAirplaneModeOnTitle
        is NormalCommand.AirplaneModeOff -> strings.commandAirplaneModeOffTitle
        is NormalCommand.BluetoothOn -> strings.commandBluetoothOnTitle
        is NormalCommand.BluetoothOff -> strings.commandBluetoothOffTitle
        is NormalCommand.LocationOn -> strings.commandLocationOnTitle
        is NormalCommand.LocationOff -> strings.commandLocationOffTitle
        is NormalCommand.AnimationsOn -> strings.commandAnimationsOnTitle
        is NormalCommand.AnimationsOff -> strings.commandAnimationsOffTitle
        is NormalCommand.AutoRotateOn -> strings.commandAutoRotateOnTitle
        is NormalCommand.AutoRotateOff -> strings.commandAutoRotateOffTitle
        is NormalCommand.FontScaleSmall -> strings.commandFontScaleSmallTitle
        is NormalCommand.FontScaleNormal -> strings.commandFontScaleNormalTitle
        is NormalCommand.FontScaleLarge -> strings.commandFontScaleLargeTitle
        is NormalCommand.FontScaleHuge -> strings.commandFontScaleHugeTitle
        is NormalCommand.FontScaleExtraLarge -> strings.commandFontScaleExtraLargeTitle
        is NormalCommand.FontScaleMaximum -> strings.commandFontScaleMaximumTitle
        is NormalCommand.RtlLayoutOn -> strings.commandRtlLayoutOnTitle
        is NormalCommand.RtlLayoutOff -> strings.commandRtlLayoutOffTitle
        is NormalCommand.BatterySaverOn -> strings.commandBatterySaverOnTitle
        is NormalCommand.BatterySaverOff -> strings.commandBatterySaverOffTitle
        is NormalCommand.DataSaverOn -> strings.commandDataSaverOnTitle
        is NormalCommand.DataSaverOff -> strings.commandDataSaverOffTitle
        is NormalCommand.DozeModeOn -> strings.commandDozeModeOnTitle
        is NormalCommand.DozeModeOff -> strings.commandDozeModeOffTitle
        is NormalCommand.ScreenRotation0 -> strings.commandScreenRotation0Title
        is NormalCommand.ScreenRotation90 -> strings.commandScreenRotation90Title
        is NormalCommand.ScreenRotation180 -> strings.commandScreenRotation180Title
        is NormalCommand.ScreenRotation270 -> strings.commandScreenRotation270Title
        is NormalCommand.SetAutoTimeZone -> strings.commandAutoTimeZoneTitle
        is NormalCommand.SetTimeZone -> String.format(strings.commandManualTimeZoneTitleFormat, country)
    }

fun NormalCommand.details(strings: AppStrings): String =
    when (this) {
        is NormalCommand.PointerLocationOn -> strings.commandPointerLocationOnDetails
        is NormalCommand.PointerLocationOff -> strings.commandPointerLocationOffDetails
        is NormalCommand.LayoutBorderOn -> strings.commandLayoutBorderOnDetails
        is NormalCommand.LayoutBorderOff -> strings.commandLayoutBorderOffDetails
        is NormalCommand.TapEffectOn -> strings.commandTapEffectOnDetails
        is NormalCommand.TapEffectOff -> strings.commandTapEffectOffDetails
        is NormalCommand.SleepModeOff -> strings.commandSleepModeOffDetails
        is NormalCommand.SleepModeOn -> strings.commandSleepModeOnDetails
        is NormalCommand.DarkThemeOn -> strings.commandDarkThemeOnDetails
        is NormalCommand.DarkThemeOff -> strings.commandDarkThemeOffDetails
        is NormalCommand.WifiOn -> strings.commandWifiOnDetails
        is NormalCommand.WifiOff -> strings.commandWifiOffDetails
        is NormalCommand.DataOn -> strings.commandDataOnDetails
        is NormalCommand.DataOff -> strings.commandDataOffDetails
        is NormalCommand.WifiAndDataOn -> strings.commandWifiAndDataOnDetails
        is NormalCommand.WifiAndDataOff -> strings.commandWifiAndDataOffDetails
        is NormalCommand.ScreenPinningOff -> strings.commandScreenPinningOffDetails
        is NormalCommand.EnableGestureNavigation -> strings.commandEnableGestureNavigationDetails
        is NormalCommand.EnableTwoButtonNavigation -> strings.commandEnableTwoButtonNavigationDetails
        is NormalCommand.EnableThreeButtonNavigation -> strings.commandEnableThreeButtonNavigationDetails
        is NormalCommand.AirplaneModeOn -> strings.commandAirplaneModeOnDetails
        is NormalCommand.AirplaneModeOff -> strings.commandAirplaneModeOffDetails
        is NormalCommand.BluetoothOn -> strings.commandBluetoothOnDetails
        is NormalCommand.BluetoothOff -> strings.commandBluetoothOffDetails
        is NormalCommand.LocationOn -> strings.commandLocationOnDetails
        is NormalCommand.LocationOff -> strings.commandLocationOffDetails
        is NormalCommand.AnimationsOn -> strings.commandAnimationsOnDetails
        is NormalCommand.AnimationsOff -> strings.commandAnimationsOffDetails
        is NormalCommand.AutoRotateOn -> strings.commandAutoRotateOnDetails
        is NormalCommand.AutoRotateOff -> strings.commandAutoRotateOffDetails
        is NormalCommand.FontScaleSmall -> strings.commandFontScaleSmallDetails
        is NormalCommand.FontScaleNormal -> strings.commandFontScaleNormalDetails
        is NormalCommand.FontScaleLarge -> strings.commandFontScaleLargeDetails
        is NormalCommand.FontScaleHuge -> strings.commandFontScaleHugeDetails
        is NormalCommand.FontScaleExtraLarge -> strings.commandFontScaleExtraLargeDetails
        is NormalCommand.FontScaleMaximum -> strings.commandFontScaleMaximumDetails
        is NormalCommand.RtlLayoutOn -> strings.commandRtlLayoutOnDetails
        is NormalCommand.RtlLayoutOff -> strings.commandRtlLayoutOffDetails
        is NormalCommand.BatterySaverOn -> strings.commandBatterySaverOnDetails
        is NormalCommand.BatterySaverOff -> strings.commandBatterySaverOffDetails
        is NormalCommand.DataSaverOn -> strings.commandDataSaverOnDetails
        is NormalCommand.DataSaverOff -> strings.commandDataSaverOffDetails
        is NormalCommand.DozeModeOn -> strings.commandDozeModeOnDetails
        is NormalCommand.DozeModeOff -> strings.commandDozeModeOffDetails
        is NormalCommand.ScreenRotation0 -> strings.commandScreenRotation0Details
        is NormalCommand.ScreenRotation90 -> strings.commandScreenRotation90Details
        is NormalCommand.ScreenRotation180 -> strings.commandScreenRotation180Details
        is NormalCommand.ScreenRotation270 -> strings.commandScreenRotation270Details
        is NormalCommand.SetAutoTimeZone -> strings.commandAutoTimeZoneDetails
        is NormalCommand.SetTimeZone -> String.format(strings.commandManualTimeZoneDetailsFormat, timeZoneId, utcOffset)
    }

fun ScreenshotCommand.title(strings: AppStrings): String =
    when (this) {
        ScreenshotCommand.Dark -> strings.screenshotTakeByDarkTheme
        ScreenshotCommand.Light -> strings.screenshotTakeByLightTheme
        ScreenshotCommand.Current -> strings.screenshotTakeByCurrentTheme
        ScreenshotCommand.Both -> strings.screenshotTakeByBothTheme
    }

fun AccentColor.title(strings: AppStrings): String =
    when (this) {
        AccentColor.BLUE -> strings.accentColorBlue
        AccentColor.PURPLE -> strings.accentColorPurple
        AccentColor.GREEN -> strings.accentColorGreen
        AccentColor.ORANGE -> strings.accentColorOrange
        AccentColor.RED -> strings.accentColorRed
        AccentColor.TEAL -> strings.accentColorTeal
        AccentColor.INDIGO -> strings.accentColorIndigo
        AccentColor.MONO -> strings.accentColorMono
    }

fun Appearance.title(strings: AppStrings): String =
    when (this) {
        Appearance.DARK -> strings.dark
        Appearance.LIGHT -> strings.light
        Appearance.SYSTEM -> strings.system
        Appearance.FOREST -> "Forest"
        Appearance.SAND -> "Sand"
        Appearance.NIGHT_SEA -> "Night Sea"
        Appearance.SAKURA -> "Sakura"
        Appearance.MATCHA -> "Matcha"
        Appearance.SKY -> "Sky"
        Appearance.PAPER -> "Paper"
        Appearance.LAVENDER -> "Lavender"
        Appearance.MIDNIGHT -> "Midnight"
        Appearance.ESPRESSO -> "Espresso"
        Appearance.SUNSET -> "Sunset"
        Appearance.DRACULA -> "Dracula"
        Appearance.NORD -> "Nord"
    }

fun WindowSizePreset.title(strings: AppStrings): String =
    when (this) {
        WindowSizePreset.COMPACT -> strings.windowSizeCompact
        WindowSizePreset.STANDARD -> strings.windowSizeStandard
        WindowSizePreset.LARGE -> strings.windowSizeLarge
        WindowSizePreset.WIDE -> strings.windowSizeWide
    }
