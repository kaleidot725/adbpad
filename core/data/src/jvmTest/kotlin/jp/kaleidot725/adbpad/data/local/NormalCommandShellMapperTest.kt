package jp.kaleidot725.adbpad.data.local

import jp.kaleidot725.adbpad.domain.model.command.DeviceControlCommand
import jp.kaleidot725.adbpad.domain.model.command.KeyCommand
import jp.kaleidot725.adbpad.domain.model.command.NormalCommand
import jp.kaleidot725.adbpad.domain.model.command.TextCommand
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NormalCommandShellMapperTest {
    @Test
    fun `toShellCommands maps multi-step normal commands accurately`() {
        assertEquals(
            listOf("setprop debug.layout true", "service call activity 1599295570"),
            NormalCommandShellMapper.toShellCommands(NormalCommand.LayoutBorderOn()),
        )
        assertEquals(
            listOf(
                "settings put global window_animation_scale 0",
                "settings put global transition_animation_scale 0",
                "settings put global animator_duration_scale 0",
            ),
            NormalCommandShellMapper.toShellCommands(NormalCommand.AnimationsOff()),
        )
        assertEquals(
            listOf("settings put global auto_time_zone 0", "cmd alarm set-timezone Asia/Tokyo"),
            NormalCommandShellMapper.toShellCommands(
                NormalCommand.SetTimeZone(country = "Japan", timeZoneId = "Asia/Tokyo", utcOffset = "UTC+09:00"),
            ),
        )
    }

    @Test
    fun `toShellCommands maps device control commands to keyevents`() {
        assertEquals(listOf("input keyevent 26"), NormalCommandShellMapper.toShellCommands(DeviceControlCommand.Power))
        assertEquals(listOf("input keyevent 4"), NormalCommandShellMapper.toShellCommands(DeviceControlCommand.Back))
        assertEquals(listOf("input keyevent 3"), NormalCommandShellMapper.toShellCommands(DeviceControlCommand.Home))
        assertEquals(listOf("input keyevent 187"), NormalCommandShellMapper.toShellCommands(DeviceControlCommand.Recents))
    }

    @Test
    fun `toShellCommands splits multiline text commands and preserves blank lines`() {
        val command = TextCommand(title = "login", text = "user\n\npass")
        assertEquals(
            listOf("input text user", "", "input text pass"),
            NormalCommandShellMapper.toShellCommands(command),
        )
    }

    @Test
    fun `toShellCommand formats key command`() {
        assertEquals("input keyevent 66", NormalCommandShellMapper.toShellCommand(KeyCommand(66)))
    }
}
