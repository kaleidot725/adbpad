package jp.kaleidot725.adbpad.feature.screenshot.content.screenshot

import jp.kaleidot725.adbpad.domain.model.command.ScreenshotCommand
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.screenshot.Screenshot
import jp.kaleidot725.adbpad.domain.model.sort.SortType
import jp.kaleidot725.pulse.mvi.PulseAction
import jp.kaleidot725.pulse.mvi.PulseEvent
import jp.kaleidot725.pulse.mvi.PulseState

enum class ScreenshotError {
    INVALID_CHARACTERS,
    DUPLICATE_NAME,
}

data class ScreenshotState(
    val searchText: String = "",
    val preview: Screenshot = Screenshot.EMPTY,
    val previews: List<Screenshot> = emptyList(),
    val selectedCommand: ScreenshotCommand = ScreenshotCommand.Both,
    val commands: List<ScreenshotCommand> = emptyList(),
    val selectedDevice: Device? = null,
    val isCapturing: Boolean = false,
    val sortType: SortType = SortType.SORT_BY_NAME_ASC,
    val error: ScreenshotError? = null,
    val renameResetKey: Int = 0,
) : PulseState {
    val canExecute: Boolean = selectedDevice != null
}

sealed class ScreenshotAction : PulseAction {
    data class UpdateSearchText(
        val text: String,
    ) : ScreenshotAction()

    data class UpdateSortType(
        val sortType: SortType,
    ) : ScreenshotAction()

    data class SelectScreenshotCommand(
        val command: ScreenshotCommand,
    ) : ScreenshotAction()

    data class TakeScreenshot(
        val command: ScreenshotCommand,
    ) : ScreenshotAction()

    data object OpenDirectory : ScreenshotAction()

    data object CopyScreenshotToClipboard : ScreenshotAction()

    data object DeleteScreenshotToClipboard : ScreenshotAction()

    data object EditScreenshot : ScreenshotAction()

    data class RenameScreenshot(
        val name: String,
        val isRealtime: Boolean = false,
    ) : ScreenshotAction()

    data class DeleteScreenshot(
        val screenshot: Screenshot,
    ) : ScreenshotAction()

    data class SelectScreenshot(
        val screenshot: Screenshot,
    ) : ScreenshotAction()

    data object NextScreenshot : ScreenshotAction()

    data object PreviousScreenshot : ScreenshotAction()

    data object DismissError : ScreenshotAction()
}

data object ScreenshotEvent : PulseEvent
