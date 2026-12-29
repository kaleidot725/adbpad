package jp.kaleidot725.adbpad.feature.screenshot.content.screenshot

import com.github.michaelbull.result.getOr
import jp.kaleidot725.adbpad.core.utils.ClipBoardUtils
import jp.kaleidot725.adbpad.domain.model.command.ScreenshotCommand
import jp.kaleidot725.adbpad.domain.model.screenshot.Screenshot
import jp.kaleidot725.adbpad.domain.model.sort.SortType
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.domain.repository.ScreenshotCommandRepository
import jp.kaleidot725.adbpad.feature.screenshot.ScreenshotBroadcast
import jp.kaleidot725.adbpad.feature.screenshot.ScreenshotUnicast
import jp.kaleidot725.pulse.mvi.PulseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.awt.Desktop
import java.io.File

class ScreenshotViewModel(
    private val deviceRepository: DeviceRepository,
    private val screenshotCommandRepository: ScreenshotCommandRepository,
    private val appRefreshRepository: AppRefreshRepository,
) : PulseViewModel<ScreenshotState, ScreenshotAction, ScreenshotEvent, ScreenshotBroadcast, ScreenshotUnicast>(
        initialUiState = ScreenshotState(),
    ) {
    override fun onSetup() {
        coroutineScope.launch {
            reloadAll()
        }
        coroutineScope.launch {
            deviceRepository.selectedDevice.collectLatest { device ->
                update { copy(selectedDevice = device) }
            }
        }
        coroutineScope.launch {
            appRefreshRepository.refreshEvents.collect {
                reloadAll()
            }
        }
    }

    override fun onAction(uiAction: ScreenshotAction) {
        coroutineScope.launch {
            when (uiAction) {
                is ScreenshotAction.TakeScreenshot -> takeScreenshot(uiAction.command)
                ScreenshotAction.OpenDirectory -> openDirectory()
                ScreenshotAction.CopyScreenshotToClipboard -> copyScreenshotToClipboard()
                ScreenshotAction.DeleteScreenshotToClipboard -> deleteCurrentScreenshot()
                ScreenshotAction.EditScreenshot -> editScreenshot()
                is ScreenshotAction.RenameScreenshot -> renameScreenshot(uiAction.name, uiAction.isRealtime)
                is ScreenshotAction.DeleteScreenshot -> deleteSpecificScreenshot(uiAction.screenshot)
                is ScreenshotAction.SelectScreenshot -> update { copy(preview = uiAction.screenshot) }
                ScreenshotAction.NextScreenshot -> nextScreenshot()
                ScreenshotAction.PreviousScreenshot -> previousScreenshot()
                is ScreenshotAction.UpdateSearchText -> updateSearchText(uiAction.text)
                is ScreenshotAction.SelectScreenshotCommand -> update { copy(selectedCommand = uiAction.command) }
                is ScreenshotAction.UpdateSortType -> updateSortType(uiAction.sortType)
                ScreenshotAction.DismissError -> update { copy(error = null) }
            }
        }
    }

    override fun onReceive(broadcast: ScreenshotBroadcast) {
        coroutineScope.launch {
            reloadAll()
        }
    }

    private suspend fun reloadAll() {
        val commands = screenshotCommandRepository.getCommands().getOr(emptyList())
        update {
            copy(
                selectedCommand = commands.firstOrNull() ?: ScreenshotCommand.Both,
                commands = commands,
            )
        }
        initPreviews()
    }

    private suspend fun renameScreenshot(
        name: String,
        isRealtime: Boolean,
    ) {
        val currentScreenshot = currentState.preview
        val currentFile = currentScreenshot.filePath?.let(::File)
        if (currentFile?.nameWithoutExtension == name) {
            update { copy(error = null) }
            return
        }

        val isLegal = name.isNotEmpty() && name.none { ILLEGAL_FILENAME_CHARS.contains(it) }
        if (!isLegal) {
            update {
                copy(
                    error = ScreenshotError.INVALID_CHARACTERS,
                    renameResetKey = if (!isRealtime) renameResetKey + 1 else renameResetKey,
                )
            }
            return
        }

        val isDuplicate = currentState.previews.any { it.filePath?.let(::File)?.nameWithoutExtension == name }
        if (isDuplicate) {
            update {
                copy(
                    error = ScreenshotError.DUPLICATE_NAME,
                    renameResetKey = if (!isRealtime) renameResetKey + 1 else renameResetKey,
                )
            }
            return
        }

        update { copy(error = null) }

        val renameResult = screenshotCommandRepository.rename(currentScreenshot, name)
        if (renameResult.isErr) {
            update { copy(renameResetKey = if (!isRealtime) renameResetKey + 1 else renameResetKey) }
            return
        }

        val screenshots =
            screenshotCommandRepository
                .getScreenshots(currentState.searchText, currentState.sortType)
                .getOr(emptyList())
        val newScreenshot =
            screenshots.firstOrNull { it.filePath?.let(::File)?.nameWithoutExtension == name }
                ?: screenshots.firstOrNull()
                ?: Screenshot.EMPTY
        update { copy(previews = screenshots, preview = newScreenshot) }
    }

    private suspend fun updateSearchText(searchText: String) {
        val screenshots =
            screenshotCommandRepository
                .getScreenshots(searchText, currentState.sortType)
                .getOr(emptyList())
        update {
            copy(
                searchText = searchText,
                previews = screenshots.filter { it.fileName.startsWith(searchText) },
            )
        }
    }

    private suspend fun updateSortType(sortType: SortType) {
        val screenshots =
            screenshotCommandRepository
                .getScreenshots(currentState.searchText, sortType)
                .getOr(emptyList())
        update {
            copy(
                sortType = sortType,
                previews = screenshots.filter { it.fileName.startsWith(searchText) },
            )
        }
    }

    private suspend fun takeScreenshot(command: ScreenshotCommand) {
        val selectedDevice = state.value.selectedDevice ?: return
        screenshotCommandRepository.captureScreenshot(
            device = selectedDevice,
            command = command,
            onStart = {
                val commands = screenshotCommandRepository.getCommands().getOr(emptyList())
                update { copy(commands = commands, preview = Screenshot.EMPTY, isCapturing = true) }
            },
            onFailed = {
                val commands = screenshotCommandRepository.getCommands().getOr(emptyList())
                update { copy(commands = commands, preview = Screenshot.EMPTY, isCapturing = false) }
            },
            onComplete = { captured ->
                val commands = screenshotCommandRepository.getCommands().getOr(emptyList())
                val screenshots =
                    screenshotCommandRepository
                        .getScreenshots(currentState.searchText, currentState.sortType)
                        .getOr(emptyList())
                update {
                    copy(
                        commands = commands,
                        preview = captured,
                        previews = screenshots,
                        isCapturing = false,
                    )
                }
            },
        )
    }

    private suspend fun openDirectory() {
        val directory =
            currentState.preview.filePath?.let { File(it).parentFile }
                ?: currentState.previews
                    .firstOrNull()
                    ?.filePath
                    ?.let { File(it).parentFile }
                ?: return
        withContext(Dispatchers.IO) {
            if (directory.exists()) Desktop.getDesktop().open(directory)
        }
    }

    private fun copyScreenshotToClipboard() {
        val file = currentState.preview.filePath?.let(::File) ?: return
        ClipBoardUtils.copyFile(file)
    }

    private suspend fun deleteCurrentScreenshot() {
        screenshotCommandRepository.delete(currentState.preview)
        initPreviews()
    }

    private suspend fun editScreenshot() {
        val file = currentState.preview.filePath?.let(::File) ?: return
        withContext(Dispatchers.IO) {
            val desktop = Desktop.getDesktop()
            when {
                desktop.isSupported(Desktop.Action.EDIT) -> desktop.edit(file)
                desktop.isSupported(Desktop.Action.OPEN) -> desktop.open(file)
            }
        }
    }

    private suspend fun deleteSpecificScreenshot(screenshot: Screenshot) {
        screenshotCommandRepository.delete(screenshot)
        val screenshots =
            screenshotCommandRepository
                .getScreenshots(currentState.searchText, currentState.sortType)
                .getOr(emptyList())
        if (screenshots.isEmpty()) {
            update { copy(previews = screenshots, preview = Screenshot.EMPTY) }
        } else if (currentState.preview == screenshot) {
            update { copy(previews = screenshots, preview = screenshots.firstOrNull() ?: Screenshot.EMPTY) }
        } else {
            update { copy(previews = screenshots) }
        }
    }

    private fun nextScreenshot() {
        val nextIndex = currentState.previews.indexOf(currentState.preview) + 1
        val nextPreview = currentState.previews.getOrNull(nextIndex) ?: return
        update { copy(preview = nextPreview) }
    }

    private fun previousScreenshot() {
        val previousIndex = currentState.previews.indexOf(currentState.preview) - 1
        val previousPreview = currentState.previews.getOrNull(previousIndex) ?: return
        update { copy(preview = previousPreview) }
    }

    private suspend fun initPreviews() {
        val screenshots =
            screenshotCommandRepository
                .getScreenshots(currentState.searchText, currentState.sortType)
                .getOr(emptyList())
        update { copy(previews = screenshots, preview = screenshots.firstOrNull() ?: Screenshot.EMPTY) }
    }

    companion object {
        private val ILLEGAL_FILENAME_CHARS = setOf('\\', '/', ':', '*', '?', '"', '<', '>', '|')
    }
}
