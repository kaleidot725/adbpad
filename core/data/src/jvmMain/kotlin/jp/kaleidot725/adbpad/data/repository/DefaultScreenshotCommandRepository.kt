package jp.kaleidot725.adbpad.data.repository

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.data.local.AdbClient
import jp.kaleidot725.adbpad.data.local.NormalCommandShellMapper
import jp.kaleidot725.adbpad.data.local.OSContext
import jp.kaleidot725.adbpad.domain.model.command.NormalCommand
import jp.kaleidot725.adbpad.domain.model.command.ScreenshotCommand
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.screenshot.Screenshot
import jp.kaleidot725.adbpad.domain.model.sort.SortType
import jp.kaleidot725.adbpad.domain.repository.ScreenshotCommandRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.awt.image.BufferedImage
import java.io.File
import java.io.IOException
import java.util.Date
import javax.imageio.ImageIO
import kotlin.math.max

class DefaultScreenshotCommandRepository(
    private val adbClient: AdbClient,
) : ScreenshotCommandRepository {
    init {
        createDirectory()
    }

    override fun getCommands(): Result<List<ScreenshotCommand>, AdbPadError> =
        Ok(
            listOf(
                ScreenshotCommand.Both,
                ScreenshotCommand.Current,
                ScreenshotCommand.Light,
                ScreenshotCommand.Dark,
            ),
        )

    override suspend fun captureScreenshot(
        device: Device,
        command: ScreenshotCommand,
        onStart: suspend () -> Unit,
        onComplete: suspend (Screenshot) -> Unit,
        onFailed: suspend () -> Unit,
    ) {
        val date = Date()
        withContext(Dispatchers.IO) {
            onStart()
            val result =
                try {
                    when (command) {
                        ScreenshotCommand.Both -> sendBothCommand(device, date)
                        ScreenshotCommand.Light -> sendLightCommand(device, date)
                        ScreenshotCommand.Dark -> sendDarkCommand(device, date)
                        ScreenshotCommand.Current -> sendCurrentCommand(device, date)
                    }
                } catch (_: Exception) {
                    false
                }
            delay(300)
            if (result) {
                onComplete(Screenshot(getFileResult(date.time).absolutePath))
            } else {
                onFailed()
            }
        }
    }

    override suspend fun getScreenshots(
        searchText: String,
        sortType: SortType,
    ): Result<List<Screenshot>, AdbPadError> =
        withContext(Dispatchers.IO) {
            val files = getDirectory().listFiles() ?: emptyArray()
            val filteredFiles =
                files
                    .filter { file -> file.isFile }
                    .map { file -> Screenshot(file.absolutePath) }
                    .filter { it.fileName.startsWith(searchText) }
            val sorted =
                when (sortType) {
                    SortType.SORT_BY_NAME_ASC -> filteredFiles.sortedBy { it.fileName }
                    SortType.SORT_BY_NAME_DESC -> filteredFiles.sortedByDescending { it.fileName }
                }
            Ok(sorted)
        }

    override suspend fun rename(
        screenshot: Screenshot,
        name: String,
    ): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            val filePath = screenshot.filePath ?: return@withContext Err(AdbPadError.NotFound("Screenshot not found"))
            val file = File(filePath)
            if (!file.exists()) return@withContext Err(AdbPadError.NotFound("Screenshot file does not exist"))

            val extension = file.extension
            val newName = if (name.endsWith(".$extension")) name else "$name.$extension"
            val newFile = File(file.parent, newName)
            if (newFile.exists() && newFile.absolutePath != file.absolutePath) {
                return@withContext Err(AdbPadError.Io("Screenshot already exists: $newName"))
            }
            if (file.renameTo(newFile)) {
                Ok(Unit)
            } else {
                Err(AdbPadError.Io("Failed to rename screenshot"))
            }
        }

    override suspend fun delete(screenshot: Screenshot) {
        withContext(Dispatchers.IO) {
            screenshot.filePath?.let { File(it).delete() }
        }
    }

    private suspend fun sendBothCommand(
        device: Device,
        date: Date,
    ): Boolean {
        if (!sendCommand(device, NormalCommand.DarkThemeOn())) return false
        if (!capture(device, getFileA())) return false
        if (!sendCommand(device, NormalCommand.DarkThemeOff())) return false
        if (!capture(device, getFileB())) return false
        return concat(getFileA(), getFileB(), getFileResult(date.time))
    }

    private suspend fun sendDarkCommand(
        device: Device,
        date: Date,
    ): Boolean {
        if (!sendCommand(device, NormalCommand.DarkThemeOn())) return false
        return capture(device, getFileResult(date.time))
    }

    private suspend fun sendLightCommand(
        device: Device,
        date: Date,
    ): Boolean {
        if (!sendCommand(device, NormalCommand.DarkThemeOff())) return false
        return capture(device, getFileResult(date.time))
    }

    private suspend fun sendCurrentCommand(
        device: Device,
        date: Date,
    ): Boolean = capture(device, getFileResult(date.time))

    private suspend fun capture(
        device: Device,
        file: File,
        delayMs: Long = DEFAULT_DELAY,
    ): Boolean {
        delay(delayMs)
        createDirectory()
        val pngBytes = adbClient.captureScreenPng(device.serial)
        if (pngBytes.isEmpty()) return false
        file.writeBytes(pngBytes)
        return true
    }

    private fun concat(
        fileA: File,
        fileB: File,
        outputFile: File,
    ): Boolean =
        try {
            val inputA = ImageIO.read(fileA) ?: return false
            val inputB = ImageIO.read(fileB) ?: return false
            val totalWidth = inputA.width + inputB.width
            val maxHeight = max(inputA.height, inputB.height)
            val output = BufferedImage(totalWidth, maxHeight, BufferedImage.TYPE_INT_ARGB)

            output.graphics.drawImage(inputA, 0, 0, null)
            output.graphics.drawImage(inputB, inputA.width, 0, null)
            ImageIO.write(output, "PNG", outputFile)

            fileA.delete()
            fileB.delete()
            true
        } catch (_: IOException) {
            false
        }

    private suspend fun sendCommand(
        device: Device,
        command: NormalCommand,
    ): Boolean =
        withContext(Dispatchers.IO) {
            NormalCommandShellMapper.toShellCommands(command).forEach { shellCommand ->
                val result = adbClient.shell(device.serial, shellCommand)
                if (result.exitCode != 0) return@withContext false
            }
            true
        }

    companion object {
        private const val FILE_NAME_A = "screenshotA.png"
        private const val FILE_NAME_B = "screenshotB.png"
        private const val FILE_NAME_RESULT = "Screenshot"
        private const val DEFAULT_DELAY = 500L

        private fun createDirectory() {
            getDirectory().mkdirs()
        }

        private fun getDirectory(): File {
            val osContext = OSContext.resolveOSContext()
            return File(osContext.screenshotDirectory)
        }

        private fun getFileA(): File {
            val osContext = OSContext.resolveOSContext()
            return File(osContext.screenshotDirectory + FILE_NAME_A)
        }

        private fun getFileB(): File {
            val osContext = OSContext.resolveOSContext()
            return File(osContext.screenshotDirectory + FILE_NAME_B)
        }

        private fun getFileResult(time: Long): File {
            val osContext = OSContext.resolveOSContext()
            val fileName = "${FILE_NAME_RESULT}_$time.png"
            return File(osContext.screenshotDirectory + fileName)
        }
    }
}
