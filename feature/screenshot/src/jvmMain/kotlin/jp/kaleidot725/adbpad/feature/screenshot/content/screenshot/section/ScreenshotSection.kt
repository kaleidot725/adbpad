package jp.kaleidot725.adbpad.feature.screenshot.content.screenshot.section

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.feature.screenshot.content.screenshot.ScreenshotAction
import jp.kaleidot725.adbpad.feature.screenshot.content.screenshot.ScreenshotError
import jp.kaleidot725.adbpad.feature.screenshot.content.screenshot.ScreenshotState
import jp.kaleidot725.adbpad.feature.screenshot.content.screenshot.component.ScreenshotDetailMenu
import jp.kaleidot725.adbpad.feature.screenshot.content.screenshot.component.ScreenshotExplorer
import jp.kaleidot725.adbpad.feature.screenshot.content.screenshot.component.ScreenshotHeader
import jp.kaleidot725.adbpad.feature.screenshot.content.screenshot.component.ScreenshotViewer
import jp.kaleidot725.adbpad.ui.layout.ThreePaneLayout
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.textfield.DefaultTextField
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.SplitPaneState
import org.jetbrains.compose.splitpane.rememberSplitPaneState
import java.io.File

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun ScreenshotSection(
    state: ScreenshotState,
    onAction: (ScreenshotAction) -> Unit,
    splitterState: SplitPaneState,
    rightSplitterState: SplitPaneState,
) {
    val strings = LocalAppStrings.current
    val errorMessage =
        when (state.error) {
            ScreenshotError.INVALID_CHARACTERS -> strings.invalidCharactersMessage
            ScreenshotError.DUPLICATE_NAME -> strings.fileNameDuplicateMessage
            null -> null
        }
    val screenshotFile = state.preview.filePath?.let(::File)

    ThreePaneLayout(
        splitterState = splitterState,
        rightSplitterState = rightSplitterState,
        left = {
            Column(modifier = Modifier.fillMaxSize()) {
                ScreenshotHeader(
                    searchText = state.searchText,
                    sortType = state.sortType,
                    onUpdateSortType = { onAction(ScreenshotAction.UpdateSortType(it)) },
                    onUpdateSearchText = { onAction(ScreenshotAction.UpdateSearchText(it)) },
                    selectedCommand = state.selectedCommand,
                    onSelectCommand = { onAction(ScreenshotAction.SelectScreenshotCommand(it)) },
                    commands = state.commands,
                    canCapture = state.canExecute,
                    isCapturing = state.isCapturing,
                    onTakeScreenshot = { onAction(ScreenshotAction.TakeScreenshot(it)) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                )

                HorizontalDivider(color = UserColor.getSplitterColor())

                ScreenshotExplorer(
                    selectedScreenshot = state.preview,
                    screenshots = state.previews,
                    onSelectScreenShot = { onAction(ScreenshotAction.SelectScreenshot(it)) },
                    onDeleteScreenshot = { onAction(ScreenshotAction.DeleteScreenshot(it)) },
                    onNextScreenshot = { onAction(ScreenshotAction.NextScreenshot) },
                    onPreviousScreenshot = { onAction(ScreenshotAction.PreviousScreenshot) },
                    modifier = Modifier.weight(1.0f).fillMaxWidth(),
                )
            }
        },
        center = {
            Column(modifier = Modifier.fillMaxSize()) {
                if (screenshotFile != null) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        DefaultTextField(
                            id = "screenshot-name-${screenshotFile.absolutePath}-${state.renameResetKey}",
                            initialText = screenshotFile.nameWithoutExtension,
                            onUpdateText = { newText -> onAction(ScreenshotAction.RenameScreenshot(newText, true)) },
                            onConfirm = { newText -> onAction(ScreenshotAction.RenameScreenshot(newText, false)) },
                            errorMessage = errorMessage,
                            placeHolder = strings.screenshotNamePlaceholder,
                            modifier = Modifier.weight(1.0f).height(48.dp).padding(horizontal = 12.dp),
                        )
                    }
                    HorizontalDivider(color = UserColor.getSplitterColor())
                }

                ScreenshotViewer(
                    screenshot = state.preview,
                    isCapturing = state.isCapturing,
                    onOpenDirectory = { onAction(ScreenshotAction.OpenDirectory) },
                    onEditScreenshot = { onAction(ScreenshotAction.EditScreenshot) },
                    onCopyScreenshot = { onAction(ScreenshotAction.CopyScreenshotToClipboard) },
                    modifier = Modifier.weight(1.0f).fillMaxWidth(),
                )
            }
        },
        right =
            if (screenshotFile != null) {
                {
                    ScreenshotDetailMenu(
                        screenshot = state.preview,
                        onOpenDirectory = { onAction(ScreenshotAction.OpenDirectory) },
                        onEditScreenshot = { onAction(ScreenshotAction.EditScreenshot) },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            } else {
                null
            },
    )
}

@OptIn(ExperimentalSplitPaneApi::class)
@Preview
@Composable
private fun ScreenshotSection_Preview() {
    AdbPadTheme {
        ScreenshotSection(
            state = ScreenshotState(),
            onAction = {},
            splitterState = rememberSplitPaneState(),
            rightSplitterState = rememberSplitPaneState(initialPositionPercentage = 0.7f),
        )
    }
}
