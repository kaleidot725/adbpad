package jp.kaleidot725.adbpad.data.repository

import jp.kaleidot725.adbpad.data.local.AdbClient
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorSessionState
import jp.kaleidot725.adbpad.domain.model.scrcpy.ScrcpyNewDisplayProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test

class LiveEmulatorIntegrationTest {
    private fun requireOnlineDevice(adbClient: AdbClient): Device {
        assumeTrue(
            System.getProperty("adbpad.runDeviceTests") == "true",
            "Set -Dadbpad.runDeviceTests=true to run live ADB integration tests",
        )
        val online =
            runCatching { adbClient.listDevices() }
                .getOrDefault(emptyList())
                .firstOrNull { (_, state) -> state == DeviceState.DEVICE }
        assumeTrue(online != null, "No online ADB device connected")
        return Device(serial = online!!.first, name = "", state = online.second)
    }

    @Test
    fun `AdbClient lists devices, runs shell, captures PNG, and fetches installed apps`() =
        runBlocking {
            val adbClient = AdbClient()
            val device = requireOnlineDevice(adbClient)

            val shellResult = adbClient.shell(device.serial, "echo adbpad_ok")
            assertEquals(0, shellResult.exitCode)
            assertEquals("adbpad_ok", shellResult.output.trim())

            val pngBytes = adbClient.captureScreenPng(device.serial)
            assertTrue(pngBytes.size > 8, "PNG should be non-empty")
            assertEquals(0x89.toByte(), pngBytes[0])
            assertEquals(0x50.toByte(), pngBytes[1])
            assertEquals(0x4E.toByte(), pngBytes[2])
            assertEquals(0x47.toByte(), pngBytes[3])

            val appRepo = DefaultInstalledAppRepository(adbClient)
            val appsResult = appRepo.getInstalledApps(device)
            assertTrue(appsResult.isOk, "getInstalledApps failed: $appsResult")
        }

    @Test
    fun `DefaultDeviceMirrorRepository streams and decodes live H264 frames from device`() =
        runBlocking {
            val adbClient = AdbClient()
            val device = requireOnlineDevice(adbClient)
            val mirrorRepo = DefaultDeviceMirrorRepository(adbClient)

            try {
                val startResult = mirrorRepo.start(device)
                assertTrue(startResult.isOk, "Mirror start failed: $startResult")

                val deadline = System.currentTimeMillis() + 10_000L
                while (mirrorRepo.latestFrame.value == null && System.currentTimeMillis() < deadline) {
                    val state = mirrorRepo.sessionState.value
                    if (state is MirrorSessionState.Error) {
                        error("Mirror entered Error state: ${state.error}")
                    }
                    delay(100)
                }

                val frame = mirrorRepo.latestFrame.value
                assertNotNull(frame, "Expected at least one decoded MirrorFrame, state=${mirrorRepo.sessionState.value}")
                assertTrue(frame!!.width > 0 && frame.height > 0, "Invalid frame dimensions: ${frame.width}x${frame.height}")
                assertEquals(frame.width * frame.height * 4, frame.bgraBytes.size)
            } finally {
                mirrorRepo.stop()
                assertEquals(MirrorSessionState.Idle, mirrorRepo.sessionState.value)
            }
        }

    @Test
    fun `DefaultDeviceMirrorRepository streams main display and virtual display concurrently as tabs`() =
        runBlocking {
            val adbClient = AdbClient()
            val device = requireOnlineDevice(adbClient)
            val mirrorRepo = DefaultDeviceMirrorRepository(adbClient)
            val profile =
                ScrcpyNewDisplayProfile(
                    id = "live-virtual-test",
                    displayName = "Test Virtual",
                    width = 720,
                    height = 1280,
                    densityDpi = 320,
                    refreshRateHz = 60,
                )
            val mainId = DefaultDeviceMirrorRepository.MAIN_STREAM_ID
            val virtualId = DefaultDeviceMirrorRepository.virtualDisplayStreamId(device.serial, profile.id)

            try {
                assertTrue(mirrorRepo.start(device, activate = true).isOk)
                val virtualStart = mirrorRepo.startVirtualDisplay(device, profile)
                assertTrue(virtualStart.isOk, "Virtual display start failed: $virtualStart")

                assertEquals(2, mirrorRepo.streams.value.size)
                assertEquals(virtualId, mirrorRepo.activeStreamId.value)

                val deadline = System.currentTimeMillis() + 12_000L
                while (
                    (
                        mirrorRepo.latestFrames.value[mainId] == null ||
                            mirrorRepo.latestFrames.value[virtualId] == null
                    ) &&
                    System.currentTimeMillis() < deadline
                ) {
                    val errored = mirrorRepo.streams.value.firstOrNull { it.sessionState is MirrorSessionState.Error }
                    if (errored != null) {
                        error("Stream ${errored.id} failed: ${errored.sessionState}")
                    }
                    delay(100)
                }

                val mainFrame = mirrorRepo.latestFrames.value[mainId]
                val virtualFrame = mirrorRepo.latestFrames.value[virtualId]
                assertNotNull(mainFrame, "Expected decoded frame for main stream")
                assertNotNull(virtualFrame, "Expected decoded frame for virtual display stream")
                assertEquals(720, virtualFrame!!.width)
                assertEquals(1280, virtualFrame.height)

                // Switch tab back to main and close virtual tab without stopping main
                mirrorRepo.selectStream(mainId)
                assertEquals(mainId, mirrorRepo.activeStreamId.value)

                mirrorRepo.closeStream(virtualId)
                assertEquals(1, mirrorRepo.streams.value.size)
                assertEquals(mainId, mirrorRepo.activeStreamId.value)
            } finally {
                mirrorRepo.stop()
                assertTrue(mirrorRepo.streams.value.isEmpty())
            }
        }
}
