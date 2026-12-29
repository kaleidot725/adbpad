package jp.kaleidot725.adbpad.data.local

import jp.kaleidot725.adbpad.domain.model.command.DeviceControlCommand
import jp.kaleidot725.adbpad.domain.model.command.KeyCommand
import jp.kaleidot725.adbpad.domain.model.command.NormalCommand
import jp.kaleidot725.adbpad.domain.model.command.TextCommand

object NormalCommandShellMapper {
    fun toShellCommands(command: NormalCommand): List<String> =
        when (command) {
            is NormalCommand.PointerLocationOn -> listOf("settings put system pointer_location 1")
            is NormalCommand.PointerLocationOff -> listOf("settings put system pointer_location 0")
            is NormalCommand.LayoutBorderOn ->
                listOf("setprop debug.layout true", "service call activity 1599295570")
            is NormalCommand.LayoutBorderOff ->
                listOf("setprop debug.layout false", "service call activity 1599295570")
            is NormalCommand.TapEffectOn -> listOf("settings put system show_touches 1")
            is NormalCommand.TapEffectOff -> listOf("settings put system show_touches 0")
            is NormalCommand.SleepModeOff -> listOf("settings put global stay_on_while_plugged_in 7")
            is NormalCommand.SleepModeOn -> listOf("settings put global stay_on_while_plugged_in 0")
            is NormalCommand.DarkThemeOn -> listOf("cmd uimode night yes")
            is NormalCommand.DarkThemeOff -> listOf("cmd uimode night no")
            is NormalCommand.WifiOn -> listOf("svc wifi enable")
            is NormalCommand.WifiOff -> listOf("svc wifi disable")
            is NormalCommand.DataOn -> listOf("svc data enable")
            is NormalCommand.DataOff -> listOf("svc data disable")
            is NormalCommand.WifiAndDataOn -> listOf("svc wifi enable", "svc data enable")
            is NormalCommand.WifiAndDataOff -> listOf("svc wifi disable", "svc data disable")
            is NormalCommand.ScreenPinningOff -> listOf("am task lock stop")
            is NormalCommand.EnableGestureNavigation ->
                listOf("cmd overlay enable com.android.internal.systemui.navbar.gestural")
            is NormalCommand.EnableTwoButtonNavigation ->
                listOf("cmd overlay enable com.android.internal.systemui.navbar.twobutton")
            is NormalCommand.EnableThreeButtonNavigation ->
                listOf("cmd overlay enable com.android.internal.systemui.navbar.threebutton")
            is NormalCommand.AirplaneModeOn ->
                listOf(
                    "settings put global airplane_mode_on 1",
                    "am broadcast -a android.intent.action.AIRPLANE_MODE",
                )
            is NormalCommand.AirplaneModeOff ->
                listOf(
                    "settings put global airplane_mode_on 0",
                    "am broadcast -a android.intent.action.AIRPLANE_MODE",
                )
            is NormalCommand.BluetoothOn -> listOf("svc bluetooth enable")
            is NormalCommand.BluetoothOff -> listOf("svc bluetooth disable")
            is NormalCommand.LocationOn -> listOf("settings put secure location_mode 3")
            is NormalCommand.LocationOff -> listOf("settings put secure location_mode 0")
            is NormalCommand.AnimationsOn ->
                listOf(
                    "settings put global window_animation_scale 1",
                    "settings put global transition_animation_scale 1",
                    "settings put global animator_duration_scale 1",
                )
            is NormalCommand.AnimationsOff ->
                listOf(
                    "settings put global window_animation_scale 0",
                    "settings put global transition_animation_scale 0",
                    "settings put global animator_duration_scale 0",
                )
            is NormalCommand.AutoRotateOn -> listOf("settings put system accelerometer_rotation 1")
            is NormalCommand.AutoRotateOff -> listOf("settings put system accelerometer_rotation 0")
            is NormalCommand.FontScaleSmall -> listOf("settings put system font_scale 0.85")
            is NormalCommand.FontScaleNormal -> listOf("settings put system font_scale 1.0")
            is NormalCommand.FontScaleLarge -> listOf("settings put system font_scale 1.15")
            is NormalCommand.FontScaleHuge -> listOf("settings put system font_scale 1.3")
            is NormalCommand.FontScaleExtraLarge -> listOf("settings put system font_scale 1.5")
            is NormalCommand.FontScaleMaximum -> listOf("settings put system font_scale 2.0")
            is NormalCommand.RtlLayoutOn -> listOf("settings put global debug.force_rtl 1")
            is NormalCommand.RtlLayoutOff -> listOf("settings put global debug.force_rtl 0")
            is NormalCommand.BatterySaverOn -> listOf("settings put global low_power 1")
            is NormalCommand.BatterySaverOff -> listOf("settings put global low_power 0")
            is NormalCommand.DataSaverOn -> listOf("cmd netpolicy set restrict-background true")
            is NormalCommand.DataSaverOff -> listOf("cmd netpolicy set restrict-background false")
            is NormalCommand.DozeModeOn -> listOf("dumpsys deviceidle enable")
            is NormalCommand.DozeModeOff -> listOf("dumpsys deviceidle disable")
            is NormalCommand.ScreenRotation0 -> listOf("settings put system user_rotation 0")
            is NormalCommand.ScreenRotation90 -> listOf("settings put system user_rotation 1")
            is NormalCommand.ScreenRotation180 -> listOf("settings put system user_rotation 2")
            is NormalCommand.ScreenRotation270 -> listOf("settings put system user_rotation 3")
            is NormalCommand.SetAutoTimeZone -> listOf("settings put global auto_time_zone 1")
            is NormalCommand.SetTimeZone ->
                listOf(
                    "settings put global auto_time_zone 0",
                    "cmd alarm set-timezone ${command.timeZoneId}",
                )
        }

    fun toShellCommands(command: DeviceControlCommand): List<String> =
        when (command) {
            DeviceControlCommand.Power -> listOf("input keyevent 26")
            DeviceControlCommand.VolumeUp -> listOf("input keyevent 24")
            DeviceControlCommand.VolumeDown -> listOf("input keyevent 25")
            DeviceControlCommand.VolumeMute -> listOf("input keyevent 164")
            DeviceControlCommand.Back -> listOf("input keyevent 4")
            DeviceControlCommand.Home -> listOf("input keyevent 3")
            DeviceControlCommand.Recents -> listOf("input keyevent 187")
        }

    fun toShellCommands(command: TextCommand): List<String> =
        command.text.split('\n').map { line ->
            if (line.isEmpty()) "" else "input text $line"
        }

    fun toShellCommand(command: KeyCommand): String = "input keyevent ${command.keycode}"
}
