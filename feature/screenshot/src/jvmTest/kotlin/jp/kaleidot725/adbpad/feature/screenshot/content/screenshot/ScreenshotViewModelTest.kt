package jp.kaleidot725.adbpad.feature.screenshot.content.screenshot

import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.command.ScreenshotCommand
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.screenshot.Screenshot
import jp.kaleidot725.adbpad.domain.model.sort.SortType
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.domain.repository.ScreenshotCommandRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ScreenshotViewModelTest {
    @Test
    fun `validates invalid and duplicate screenshot rename and updates preview on valid rename`() =
        runBlocking {
            val s1 = Screenshot("/tmp/shot_a.png")
            val s2 = Screenshot("/tmp/shot_b.png")
            val repo = FakeScreenshotRepository(mutableListOf(s1, s2))
            val viewModel = ScreenshotViewModel(FakeDeviceRepository(), repo, FakeRefreshRepository())
            viewModel.onSetup()

            awaitCondition { viewModel.state.value.previews.size == 2 }
            assertEquals(s1, viewModel.state.value.preview)

            viewModel.onAction(ScreenshotAction.RenameScreenshot("bad/name"))
            awaitCondition { viewModel.state.value.error == ScreenshotError.INVALID_CHARACTERS }

            viewModel.onAction(ScreenshotAction.RenameScreenshot("shot_b"))
            awaitCondition { viewModel.state.value.error == ScreenshotError.DUPLICATE_NAME }

            viewModel.onAction(ScreenshotAction.RenameScreenshot("shot_renamed"))
            awaitCondition { viewModel.state.value.preview.filePath == "/tmp/shot_renamed.png" }
            assertNull(viewModel.state.value.error)
        }

    private suspend fun awaitCondition(
        timeoutMs: Long = 2000L,
        predicate: () -> Boolean,
    ) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (!predicate() && System.currentTimeMillis() < deadline) {
            delay(10)
        }
        assertTrue(predicate(), "Timed out waiting for expected state")
    }

    private class FakeDeviceRepository : DeviceRepository {
        override val selectedDevice: Flow<Device?> = MutableSharedFlow(replay = 1)

        override suspend fun selectDevice(device: Device?): Result<Unit, AdbPadError> = Ok(Unit)

        override suspend fun updateDevices(): Result<List<Device>, AdbPadError> = Ok(emptyList())
    }

    private class FakeScreenshotRepository(
        val items: MutableList<Screenshot>,
    ) : ScreenshotCommandRepository {
        override fun getCommands(): Result<List<ScreenshotCommand>, AdbPadError> =
            Ok(listOf(ScreenshotCommand.Both, ScreenshotCommand.Current))

        override suspend fun captureScreenshot(
            device: Device,
            command: ScreenshotCommand,
            onStart: suspend () -> Unit,
            onComplete: suspend (Screenshot) -> Unit,
            onFailed: suspend () -> Unit,
        ) {
            onStart()
            val created = Screenshot("/tmp/captured.png")
            items.add(created)
            onComplete(created)
        }

        override suspend fun getScreenshots(
            searchText: String,
            sortType: SortType,
        ): Result<List<Screenshot>, AdbPadError> {
            val filtered = items.filter { it.fileName.startsWith(searchText) }
            val sorted =
                when (sortType) {
                    SortType.SORT_BY_NAME_ASC -> filtered.sortedBy { it.fileName }
                    SortType.SORT_BY_NAME_DESC -> filtered.sortedByDescending { it.fileName }
                }
            return Ok(sorted)
        }

        override suspend fun rename(
            screenshot: Screenshot,
            name: String,
        ): Result<Unit, AdbPadError> {
            val idx = items.indexOf(screenshot)
            if (idx >= 0) {
                items[idx] = Screenshot("/tmp/$name.png")
            }
            return Ok(Unit)
        }

        override suspend fun delete(screenshot: Screenshot) {
            items.remove(screenshot)
        }
    }

    private class FakeRefreshRepository : AppRefreshRepository {
        override val refreshEvents: Flow<Unit> = MutableSharedFlow(extraBufferCapacity = 1)

        override fun triggerRefresh() {}
    }
}
