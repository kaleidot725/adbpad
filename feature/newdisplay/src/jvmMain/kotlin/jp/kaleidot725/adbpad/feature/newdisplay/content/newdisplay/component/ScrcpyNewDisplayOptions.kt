package jp.kaleidot725.adbpad.feature.newdisplay.content.newdisplay.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.domain.model.device.ScrcpyOptions
import jp.kaleidot725.adbpad.ui.dropdown.EnumDropDown
import jp.kaleidot725.adbpad.ui.layout.ExpandableSection
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.textfield.DefaultOutlineTextField
import jp.kaleidot725.scrcpykt.option.VideoCodec
import jp.kaleidot725.scrcpykt.option.VideoSource

@Composable
fun ScrcpyNewDisplayOptions(
    isEditable: Boolean,
    selectedProfileId: String?,
    inputWidth: String,
    inputHeight: String,
    inputDpi: String,
    scrcpyOptions: ScrcpyOptions,
    onUpdateInputWidth: (String) -> Unit,
    onUpdateInputHeight: (String) -> Unit,
    onUpdateInputDpi: (String) -> Unit,
    onUpdateScrcpyOptions: (ScrcpyOptions) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Virtual Display Options
        ExpandableSection(title = LocalAppStrings.current.virtualDisplayOptionsSection) {
            if (isEditable) {
                // Width
                DefaultOutlineTextField(
                    id = "width-$selectedProfileId",
                    initialText = inputWidth,
                    onUpdateText = onUpdateInputWidth,
                    label = LocalAppStrings.current.virtualDisplayWidthLabel,
                    placeHolder = "1080",
                    isError = false,
                    modifier = Modifier.fillMaxWidth(),
                )

                // Height
                DefaultOutlineTextField(
                    id = "height-$selectedProfileId",
                    initialText = inputHeight,
                    onUpdateText = onUpdateInputHeight,
                    label = LocalAppStrings.current.virtualDisplayHeightLabel,
                    placeHolder = "1920",
                    isError = false,
                    modifier = Modifier.fillMaxWidth(),
                )

                // DPI
                DefaultOutlineTextField(
                    id = "dpi-$selectedProfileId",
                    initialText = inputDpi,
                    onUpdateText = onUpdateInputDpi,
                    label = LocalAppStrings.current.virtualDisplayDpiLabel,
                    placeHolder = "440",
                    isError = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // Video Options
        ExpandableSection(title = LocalAppStrings.current.videoOptionsSection) {
            // Max Size
            DefaultOutlineTextField(
                id = "maxSize",
                initialText = scrcpyOptions.maxSize?.toString() ?: "",
                onUpdateText = { text ->
                    onUpdateScrcpyOptions(scrcpyOptions.copy(maxSize = text.toIntOrNull()))
                },
                label = LocalAppStrings.current.maxSizeLabel,
                placeHolder = "1920",
                isError = false,
                modifier = Modifier.fillMaxWidth(),
            )

            // Video Bit Rate
            DefaultOutlineTextField(
                id = "videoBitRate",
                initialText = scrcpyOptions.videoBitRate?.toString() ?: "",
                onUpdateText = { text ->
                    onUpdateScrcpyOptions(scrcpyOptions.copy(videoBitRate = text.toIntOrNull()))
                },
                label = LocalAppStrings.current.videoBitRateLabel,
                placeHolder = "8000000",
                isError = false,
                modifier = Modifier.fillMaxWidth(),
            )

            // Max FPS
            DefaultOutlineTextField(
                id = "maxFps",
                initialText = scrcpyOptions.maxFps?.toString() ?: "",
                onUpdateText = { text ->
                    onUpdateScrcpyOptions(scrcpyOptions.copy(maxFps = text.toIntOrNull()))
                },
                label = LocalAppStrings.current.maxFpsLabel,
                placeHolder = "60",
                isError = false,
                modifier = Modifier.fillMaxWidth(),
            )

            val autoLabel = LocalAppStrings.current.autoLabel
            // Video Codec Dropdown
            EnumDropDown(
                selectedValue = scrcpyOptions.videoCodec,
                values = VideoCodec.entries.toList(),
                onValueSelected = { codec ->
                    onUpdateScrcpyOptions(scrcpyOptions.copy(videoCodec = codec))
                },
                displayName = { it?.value ?: autoLabel },
                label = LocalAppStrings.current.videoCodecLabel,
                modifier = Modifier.fillMaxWidth(),
            )

            // Video Source Dropdown
            EnumDropDown(
                selectedValue = scrcpyOptions.videoSource,
                values = VideoSource.entries.toList(),
                onValueSelected = { source ->
                    onUpdateScrcpyOptions(scrcpyOptions.copy(videoSource = source))
                },
                displayName = { it?.value ?: autoLabel },
                label = LocalAppStrings.current.videoSourceLabel,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Display Options
        ExpandableSection(title = LocalAppStrings.current.displayOptionsSection) {
            // Window X
            DefaultOutlineTextField(
                id = "windowX",
                initialText = scrcpyOptions.windowX?.toString() ?: "",
                onUpdateText = { text ->
                    onUpdateScrcpyOptions(scrcpyOptions.copy(windowX = text.toIntOrNull()))
                },
                label = LocalAppStrings.current.windowXLabel,
                placeHolder = "100",
                isError = false,
                modifier = Modifier.fillMaxWidth(),
            )

            // Window Y
            DefaultOutlineTextField(
                id = "windowY",
                initialText = scrcpyOptions.windowY?.toString() ?: "",
                onUpdateText = { text ->
                    onUpdateScrcpyOptions(scrcpyOptions.copy(windowY = text.toIntOrNull()))
                },
                label = LocalAppStrings.current.windowYLabel,
                placeHolder = "100",
                isError = false,
                modifier = Modifier.fillMaxWidth(),
            )

            // Window Width
            DefaultOutlineTextField(
                id = "windowWidth",
                initialText = scrcpyOptions.windowWidth?.toString() ?: "",
                onUpdateText = { text ->
                    onUpdateScrcpyOptions(scrcpyOptions.copy(windowWidth = text.toIntOrNull()))
                },
                label = LocalAppStrings.current.windowWidthLabel,
                placeHolder = "800",
                isError = false,
                modifier = Modifier.fillMaxWidth(),
            )

            // Window Height
            DefaultOutlineTextField(
                id = "windowHeight",
                initialText = scrcpyOptions.windowHeight?.toString() ?: "",
                onUpdateText = { text ->
                    onUpdateScrcpyOptions(scrcpyOptions.copy(windowHeight = text.toIntOrNull()))
                },
                label = LocalAppStrings.current.windowHeightLabel,
                placeHolder = "600",
                isError = false,
                modifier = Modifier.fillMaxWidth(),
            )

            // Boolean Options
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Checkbox(
                        checked = scrcpyOptions.fullscreen,
                        onCheckedChange = { onUpdateScrcpyOptions(scrcpyOptions.copy(fullscreen = it)) },
                    )
                    Text(
                        LocalAppStrings.current.fullscreenLabel,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Checkbox(
                        checked = scrcpyOptions.alwaysOnTop,
                        onCheckedChange = { onUpdateScrcpyOptions(scrcpyOptions.copy(alwaysOnTop = it)) },
                    )
                    Text(
                        LocalAppStrings.current.alwaysOnTopLabel,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun ScrcpyNewDisplayOptions_Preview() {
    ScrcpyNewDisplayOptions(
        isEditable = true,
        selectedProfileId = "sample",
        inputWidth = "1080",
        inputHeight = "1920",
        inputDpi = "440",
        scrcpyOptions = ScrcpyOptions(),
        onUpdateInputWidth = {},
        onUpdateInputHeight = {},
        onUpdateInputDpi = {},
        onUpdateScrcpyOptions = {},
    )
}
