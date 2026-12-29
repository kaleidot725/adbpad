package jp.kaleidot725.adbpad.ui.textfield

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor

@Composable
fun DefaultOutlineTextField(
    id: Any? = null,
    label: String,
    initialText: String,
    placeHolder: String,
    isError: Boolean,
    onUpdateText: (String) -> Unit,
    maxLines: Int = 1,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var localText by remember(id) { mutableStateOf(initialText) }
    LaunchedEffect(id, initialText) {
        localText = initialText
    }

    val textStyle = MaterialTheme.typography.bodySmall
    OutlinedTextField(
        label = { Text(label, style = textStyle) },
        placeholder = { Text(placeHolder, style = textStyle) },
        value = localText,
        onValueChange = {
            localText = it
            onUpdateText(it)
        },
        maxLines = maxLines,
        textStyle = textStyle.copy(color = MaterialTheme.colorScheme.onSurface),
        shape = RoundedCornerShape(10.dp),
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = UserColor.getGlassBorderColor(),
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.35f),
            ),
        isError = isError,
        enabled = enabled,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun DefaultOutlineTextField_Preview() {
    AdbPadTheme {
        DefaultOutlineTextField(
            initialText = "",
            placeHolder = "Search",
            onUpdateText = {},
            label = "LABEL",
            isError = false,
        )
    }
}
