package jp.kaleidot725.adbpad.feature.devicesetting.content.devicesetting.section

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceSettings
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.feature.devicesetting.content.devicesetting.DeviceSettingCategory
import jp.kaleidot725.adbpad.feature.devicesetting.content.devicesetting.DeviceSettingsAction
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.LocalAdbPadPalette

@Composable
fun DeviceSettingsSection(
    device: Device,
    deviceSettings: DeviceSettings,
    selectedCategory: DeviceSettingCategory,
    isSaving: Boolean,
    onAction: (DeviceSettingsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val palette = LocalAdbPadPalette.current
    val buttonShape = RoundedCornerShape(6.dp)

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(palette.canvasDefault),
    ) {
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            DeviceCategorySidebar(
                categories = DeviceSettingCategory.entries,
                selectedCategory = selectedCategory,
                onCategorySelected = { onAction(DeviceSettingsAction.SelectCategory(it)) },
            )

            VerticalDivider(
                thickness = 1.dp,
                color = palette.borderDefault,
                modifier = Modifier.fillMaxHeight(),
            )

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                when (selectedCategory) {
                    DeviceSettingCategory.DEVICE -> {
                        DeviceGeneralPane(
                            device = device,
                            deviceSettings = deviceSettings,
                            onUpdateDeviceSettings = { onAction(DeviceSettingsAction.UpdateSettings(it)) },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    DeviceSettingCategory.SCRCPY -> {
                        DeviceScrcpyPane(
                            deviceSettings = deviceSettings,
                            onUpdateDeviceSettings = { onAction(DeviceSettingsAction.UpdateSettings(it)) },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = palette.borderDefault)

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(palette.canvasSubtle)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Spacer(Modifier.weight(1f))
            OutlinedButton(
                onClick = { onAction(DeviceSettingsAction.Cancel) },
                enabled = !isSaving,
                shape = buttonShape,
                border = BorderStroke(1.dp, palette.borderDefault),
            ) {
                Text(
                    text = strings.cancel,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.width(84.dp),
                    textAlign = TextAlign.Center,
                )
            }
            Button(
                onClick = { onAction(DeviceSettingsAction.Save) },
                enabled = !isSaving,
                shape = buttonShape,
            ) {
                if (isSaving) {
                    Box(modifier = Modifier.width(84.dp)) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp).align(Alignment.Center),
                            strokeWidth = 2.dp,
                        )
                    }
                } else {
                    Text(
                        text = strings.save,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.width(84.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun DeviceSettingsSection_Preview() {
    AdbPadTheme {
        DeviceSettingsSection(
            device = Device(serial = "emulator-5554", name = "Pixel 8", state = DeviceState.DEVICE),
            deviceSettings = DeviceSettings(deviceId = "emulator-5554"),
            selectedCategory = DeviceSettingCategory.DEVICE,
            isSaving = false,
            onAction = {},
        )
    }
}
