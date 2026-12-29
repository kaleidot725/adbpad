package jp.kaleidot725.adbpad.ui.dropdown

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.Lucide
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor

@Composable
fun <T> EnumDropDown(
    selectedValue: T?,
    values: List<T>,
    onValueSelected: (T?) -> Unit,
    displayName: (T?) -> String,
    label: String,
    enabled: Boolean = true,
    showNullOption: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)

    Box(modifier = modifier) {
        OutlinedTextField(
            value = displayName(selectedValue),
            onValueChange = { },
            label = { Text(label, style = MaterialTheme.typography.bodySmall) },
            readOnly = true,
            enabled = enabled,
            shape = shape,
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = UserColor.getGlassBorderColor(),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.35f),
                ),
            trailingIcon = {
                Icon(
                    imageVector = Lucide.ChevronDown,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            },
            textStyle = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth(),
        )

        // Invisible clickable overlay
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .clickable(enabled = enabled) {
                        if (enabled) expanded = true
                    },
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier =
                Modifier
                    .background(
                        color = UserColor.getDropdownBackgroundColor(),
                        shape = shape,
                    ).border(
                        width = 1.dp,
                        color = UserColor.getGlassBorderColor(),
                        shape = shape,
                    ),
        ) {
            if (showNullOption) {
                DropdownMenuItem(
                    text = { Text(displayName(null), style = MaterialTheme.typography.bodySmall) },
                    onClick = {
                        onValueSelected(null)
                        expanded = false
                    },
                )
            }

            values.forEach { value ->
                DropdownMenuItem(
                    text = { Text(displayName(value), style = MaterialTheme.typography.bodySmall) },
                    onClick = {
                        onValueSelected(value)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Preview
@Composable
private fun EnumDropDown_Preview() {
    AdbPadTheme {
        EnumDropDown(
            selectedValue = "A",
            values = listOf("A", "B"),
            onValueSelected = {},
            displayName = { it ?: "Auto" },
            label = "Sample",
        )
    }
}
