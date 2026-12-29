package jp.kaleidot725.adbpad.feature.devicesetting.content.devicesetting.section

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceSettings
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.text.SubTitle
import jp.kaleidot725.adbpad.ui.textfield.DefaultOutlineTextField
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme

@Composable
fun DeviceGeneralPane(
    device: Device,
    deviceSettings: DeviceSettings,
    onUpdateDeviceSettings: (DeviceSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
                .padding(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SubTitle(
            text = LocalAppStrings.current.customDeviceNameLabel,
            modifier = Modifier.fillMaxWidth(),
        )

        DefaultOutlineTextField(
            id = device.serial,
            initialText = deviceSettings.customName ?: device.name,
            onUpdateText = { newName ->
                onUpdateDeviceSettings(
                    deviceSettings.copy(
                        customName = if (newName.isNotBlank() && newName != device.name) newName else null,
                    ),
                )
            },
            label = LocalAppStrings.current.customDeviceNameLabel,
            placeHolder = device.name,
            isError = false,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview
@Composable
private fun DeviceGeneralPane_Preview() {
    AdbPadTheme {
        DeviceGeneralPane(
            device = Device(serial = "emulator-5554", name = "Pixel 8", state = DeviceState.DEVICE),
            deviceSettings = DeviceSettings(deviceId = "emulator-5554"),
            onUpdateDeviceSettings = {},
        )
    }
}
