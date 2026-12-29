package jp.kaleidot725.adbpad.feature.setting.content.setting.section

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.textfield.DefaultOutlineTextField
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.LocalAdbPadPalette

@Composable
fun SdkPathSettingsPane(
    initialized: Boolean,
    adbDirectoryPath: String,
    onChangeAdbDirectoryPath: (String) -> Unit,
    isValidAdbDirectoryPath: Boolean,
    adbPortNumber: String,
    onChangeAdbPortNumber: (String) -> Unit,
    isValidAdbPortNumber: Boolean,
    scrcpyBinaryPath: String,
    onChangeScrcpyBinaryPath: (String) -> Unit,
    isValidScrcpyBinaryPath: Boolean,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val palette = LocalAdbPadPalette.current
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Page Header
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = strings.categorySDK,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = palette.fgDefault,
            )
            Text(
                text = strings.settingSidebarSdkSub,
                fontSize = 12.sp,
                color = palette.fgMuted,
            )
            Spacer(Modifier.height(4.dp))
            HorizontalDivider(color = palette.borderMuted)
        }

        // ADB Section
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = strings.settingAdbHeader,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.fgDefault,
            )
            Text(
                text = strings.settingAdbDesc,
                fontSize = 11.sp,
                color = palette.fgMuted,
            )
        }

        DefaultOutlineTextField(
            id = initialized,
            initialText = adbDirectoryPath,
            onUpdateText = onChangeAdbDirectoryPath,
            label = strings.settingAdbDirectoryPathTitle,
            placeHolder = strings.settingAdbPathPlaceholder,
            modifier = Modifier.fillMaxWidth(),
            isError = !isValidAdbDirectoryPath,
        )

        DefaultOutlineTextField(
            id = initialized,
            initialText = adbPortNumber,
            onUpdateText = onChangeAdbPortNumber,
            label = strings.settingAdbPortNumberTitle,
            placeHolder = strings.settingAdbPortPlaceholder,
            modifier = Modifier.fillMaxWidth(),
            isError = !isValidAdbPortNumber,
        )

        HorizontalDivider(color = palette.borderMuted)

        // scrcpy Section
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = strings.settingScrcpyHeader,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.fgDefault,
            )
            Text(
                text = strings.settingScrcpyDesc,
                fontSize = 11.sp,
                color = palette.fgMuted,
            )
        }

        DefaultOutlineTextField(
            id = initialized,
            initialText = scrcpyBinaryPath,
            onUpdateText = onChangeScrcpyBinaryPath,
            label = strings.settingScrcpyBinaryPathTitle,
            placeHolder = strings.settingScrcpyPathPlaceholder,
            modifier = Modifier.fillMaxWidth(),
            isError = !isValidScrcpyBinaryPath,
        )
    }
}

@Preview
@Composable
private fun SdkPathSettingsPane_Preview() {
    AdbPadTheme {
        SdkPathSettingsPane(
            initialized = true,
            adbDirectoryPath = "",
            onChangeAdbDirectoryPath = {},
            isValidAdbDirectoryPath = true,
            adbPortNumber = "5037",
            onChangeAdbPortNumber = {},
            isValidAdbPortNumber = true,
            scrcpyBinaryPath = "",
            onChangeScrcpyBinaryPath = {},
            isValidScrcpyBinaryPath = true,
        )
    }
}
