package jp.kaleidot725.adbpad.feature.setting.content.setting.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import jp.kaleidot725.adbpad.ui.textfield.DefaultOutlineTextField

@Composable
fun SettingField(
    title: String,
    initialInput: String,
    isError: Boolean,
    onValueChange: (String) -> Unit,
) {
    DefaultOutlineTextField(
        initialText = initialInput,
        onUpdateText = onValueChange,
        label = title,
        modifier = Modifier.fillMaxWidth(),
        isError = isError,
        placeHolder = "",
    )
}

@Preview
@Composable
private fun SettingField_Preview() {
    SettingField("TITLE", "INPUT", false) {}
}
