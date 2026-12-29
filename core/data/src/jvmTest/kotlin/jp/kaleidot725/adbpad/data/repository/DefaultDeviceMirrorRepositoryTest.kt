package jp.kaleidot725.adbpad.data.repository

import jp.kaleidot725.adbpad.domain.model.device.ScrcpyOptions
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorStreamTarget
import jp.kaleidot725.adbpad.domain.model.scrcpy.ScrcpyNewDisplayProfile
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DefaultDeviceMirrorRepositoryTest {
    @Test
    fun `buildServerCommand builds standard device mirror command`() {
        val cmd =
            DefaultDeviceMirrorRepository.buildServerCommand(
                scidHex = "01234567",
                target = MirrorStreamTarget.DeviceDisplay,
            )

        assertTrue(
            cmd.startsWith("shell:CLASSPATH=/data/local/tmp/adbpad-scrcpy-server.jar app_process / com.genymobile.scrcpy.Server 5.1"),
        )
        assertTrue(cmd.contains("scid=01234567"))
        assertTrue(cmd.contains("max_size=1080"))
        assertTrue(cmd.contains("max_fps=60"))
        assertFalse(cmd.contains("new_display="))
    }

    @Test
    fun `buildServerCommand includes new_display with dpi and custom options for virtual display`() {
        val profile =
            ScrcpyNewDisplayProfile(
                id = "tablet",
                displayName = "Tablet",
                width = 1600,
                height = 2560,
                densityDpi = 320,
                refreshRateHz = 60,
                options =
                    ScrcpyOptions(
                        maxSize = 1280,
                        maxFps = 30,
                        videoBitRate = 6_000_000,
                        showTouches = true,
                        stayAwake = true,
                    ),
            )

        val cmd =
            DefaultDeviceMirrorRepository.buildServerCommand(
                scidHex = "abcdef01",
                target = MirrorStreamTarget.VirtualDisplay(profile),
            )

        assertTrue(cmd.contains("new_display=1600x2560/320"))
        assertTrue(cmd.contains("max_size=1280"))
        assertTrue(cmd.contains("max_fps=30"))
        assertTrue(cmd.contains("video_bit_rate=6000000"))
        assertTrue(cmd.contains("show_touches=true"))
        assertTrue(cmd.contains("stay_awake=true"))
    }

    @Test
    fun `buildServerCommand omits dpi and max_size when unspecified on virtual display`() {
        val profile =
            ScrcpyNewDisplayProfile(
                id = "phone",
                displayName = "Phone",
                width = 1080,
                height = 1920,
                densityDpi = null,
                refreshRateHz = 60,
            )

        val cmd =
            DefaultDeviceMirrorRepository.buildServerCommand(
                scidHex = "00000042",
                target = MirrorStreamTarget.VirtualDisplay(profile),
            )

        assertTrue(cmd.contains("new_display=1080x1920 "))
        assertFalse(cmd.contains("max_size="))
    }
}
