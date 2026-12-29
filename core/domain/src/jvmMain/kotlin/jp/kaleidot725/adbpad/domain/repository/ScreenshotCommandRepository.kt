package jp.kaleidot725.adbpad.domain.repository

import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.command.ScreenshotCommand
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.screenshot.Screenshot
import jp.kaleidot725.adbpad.domain.model.sort.SortType

interface ScreenshotCommandRepository {
    fun getCommands(): Result<List<ScreenshotCommand>, AdbPadError>

    suspend fun captureScreenshot(
        device: Device,
        command: ScreenshotCommand,
        onStart: suspend () -> Unit,
        onComplete: suspend (Screenshot) -> Unit,
        onFailed: suspend () -> Unit,
    )

    suspend fun getScreenshots(
        searchText: String,
        sortType: SortType,
    ): Result<List<Screenshot>, AdbPadError>

    suspend fun rename(
        screenshot: Screenshot,
        name: String,
    ): Result<Unit, AdbPadError>

    suspend fun delete(screenshot: Screenshot)
}
