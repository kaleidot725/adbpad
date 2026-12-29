package jp.kaleidot725.adbpad.feature.screenshot.content.screenshot.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.FolderOpen
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pencil
import jp.kaleidot725.adbpad.domain.model.screenshot.Screenshot
import jp.kaleidot725.adbpad.ui.layout.ExpandableSection
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ScreenshotDetailMenu(
    screenshot: Screenshot,
    onOpenDirectory: () -> Unit,
    onEditScreenshot: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val file = screenshot.filePath?.let(::File)
    Column(
        modifier = modifier,
    ) {
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ExpandableSection(title = LocalAppStrings.current.properties) {
                if (file != null) {
                    PropertyItem(label = LocalAppStrings.current.screenshotPropertyName, value = file.name)
                    PropertyItem(label = LocalAppStrings.current.screenshotPropertyPath, value = file.absolutePath)
                    PropertyItem(label = LocalAppStrings.current.screenshotPropertySize, value = formatFileSize(file.length()))
                    PropertyItem(
                        label = LocalAppStrings.current.screenshotPropertyDate,
                        value = SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.getDefault()).format(Date(file.lastModified())),
                    )
                } else {
                    Text(
                        text = LocalAppStrings.current.notFoundScreenshot,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val enabled = file != null
            ScreenshotActionButton(
                text = LocalAppStrings.current.open,
                icon = Lucide.FolderOpen,
                onClick = onOpenDirectory,
                enabled = enabled,
                modifier = Modifier.weight(1f),
            )
            ScreenshotActionButton(
                text = LocalAppStrings.current.edit,
                icon = Lucide.Pencil,
                onClick = onEditScreenshot,
                enabled = enabled,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ScreenshotActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Text(text = text)
        }
    }
}

@Composable
private fun PropertyItem(
    label: String,
    value: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private fun formatFileSize(size: Long): String {
    val kb = size / 1024.0
    val mb = kb / 1024.0
    return when {
        mb >= 1 -> "%.2f MB".format(mb)
        kb >= 1 -> "%.2f KB".format(kb)
        else -> "$size B"
    }
}

@Preview
@Composable
private fun ScreenshotDetailMenu_Preview() {
    AdbPadTheme {
        ScreenshotDetailMenu(
            screenshot = Screenshot.EMPTY,
            onOpenDirectory = {},
            onEditScreenshot = {},
        )
    }
}
