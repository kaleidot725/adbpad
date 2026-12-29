package jp.kaleidot725.adbpad.feature.screenshot.content.screenshot.component

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import jp.kaleidot725.adbpad.domain.model.command.ScreenshotCommand

@Composable
fun ScreenshotMenu(
    selectedCommand: ScreenshotCommand,
    onSelectCommand: (ScreenshotCommand) -> Unit,
    commands: List<ScreenshotCommand>,
    canCapture: Boolean,
    isCapturing: Boolean,
    onTakeScreenshot: (ScreenshotCommand) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
    ) {
        ScreenshotDropDownButton(
            selectedCommand = selectedCommand,
            onSelectCommand = onSelectCommand,
            commands = commands,
            canCapture = canCapture,
            isCapturing = isCapturing,
            onTakeScreenshot = onTakeScreenshot,
        )
    }
}

@Preview
@Composable
private fun ScreenshotMenu_Preview() {
    ScreenshotMenu(
        selectedCommand = ScreenshotCommand.Both,
        onSelectCommand = {},
        commands = listOf(ScreenshotCommand.Current),
        canCapture = false,
        isCapturing = false,
        onTakeScreenshot = {},
    )
}
