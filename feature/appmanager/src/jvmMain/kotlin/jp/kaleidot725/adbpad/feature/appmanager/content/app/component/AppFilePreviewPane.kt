package jp.kaleidot725.adbpad.feature.appmanager.content.app.component

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.composables.icons.lucide.Download
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Minus
import com.composables.icons.lucide.Plus
import com.composables.icons.lucide.Trash2
import com.composables.icons.lucide.Upload
import jp.kaleidot725.adbpad.domain.model.app.AppFileEntry
import jp.kaleidot725.adbpad.domain.model.app.AppFilePreview
import jp.kaleidot725.adbpad.feature.appmanager.content.app.AppFilePreviewState
import jp.kaleidot725.adbpad.ui.button.CommandIconButton
import jp.kaleidot725.adbpad.ui.button.CommandTextButton
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.theme.UserColor
import kotlinx.coroutines.launch
import net.engawapg.lib.zoomable.rememberZoomState
import net.engawapg.lib.zoomable.zoomable
import java.io.File

@Composable
fun AppFilePreviewPane(
    state: AppFilePreviewState,
    onSaveFile: () -> Unit,
    onOverwriteFile: () -> Unit,
    onDeleteFile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppFilePreviewHeader(
            entry = state.entry,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        )

        HorizontalDivider(color = UserColor.getSplitterColor())

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                state.errorMessage != null -> {
                    AppFilePreviewNoImage(
                        details = state.errorMessage,
                        modifier = Modifier.align(Alignment.Center).padding(16.dp),
                    )
                }
                state.preview is AppFilePreview.Image -> {
                    AppFileImagePreview(
                        preview = state.preview,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                state.preview is AppFilePreview.Text -> {
                    AppFileTextPreview(
                        text = state.preview.text,
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                    )
                }
                else -> {
                    AppFilePreviewNoImage(modifier = Modifier.align(Alignment.Center).padding(16.dp))
                }
            }
        }

        HorizontalDivider(color = UserColor.getSplitterColor())

        AppFilePreviewActions(
            canOverwrite = state.entry is AppFileEntry.File && !state.isBusy,
            canSave = state.entry is AppFileEntry.File && !state.isBusy,
            canDelete = state.entry is AppFileEntry.File && !state.isBusy,
            isOverwriting = state.isOverwriting,
            isSaving = state.isSaving,
            isDeleting = state.isDeleting,
            onOverwriteFile = onOverwriteFile,
            onSaveFile = onSaveFile,
            onDeleteFile = onDeleteFile,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AppFilePreviewHeader(
    entry: AppFileEntry?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = LocalAppStrings.current.appFilePreviewTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        if (entry != null) {
            Text(
                text = entry.name,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = entry.path,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            AppFilePreviewMetadata(entry)
        }
    }
}

@Composable
private fun AppFilePreviewMetadata(entry: AppFileEntry) {
    val type =
        when (entry) {
            is AppFileEntry.Directory -> "Directory"
            is AppFileEntry.File -> "File"
            is AppFileEntry.Link -> "Link"
            is AppFileEntry.Other -> "Other"
        }
    Text(
        text = "$type · ${formatAppFileSize(entry.size)} · ${entry.permissions}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
    Text(
        text = "${entry.date} ${entry.time}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun AppFilePreviewActions(
    canOverwrite: Boolean,
    canSave: Boolean,
    canDelete: Boolean,
    isOverwriting: Boolean,
    isSaving: Boolean,
    isDeleting: Boolean,
    onOverwriteFile: () -> Unit,
    onSaveFile: () -> Unit,
    onDeleteFile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp, alignment = Alignment.End),
        modifier =
            modifier.padding(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = 12.dp,
            ),
    ) {
        AppFilePreviewActionButton(
            text = LocalAppStrings.current.delete,
            icon = Lucide.Trash2,
            onClick = onDeleteFile,
            enabled = canDelete,
            isLoading = isDeleting,
            modifier = Modifier.weight(1f),
        )
        AppFilePreviewActionButton(
            text = LocalAppStrings.current.upload,
            icon = Lucide.Upload,
            onClick = onOverwriteFile,
            enabled = canOverwrite,
            isLoading = isOverwriting,
            modifier = Modifier.weight(1f),
        )
        AppFilePreviewActionButton(
            text = LocalAppStrings.current.download,
            icon = Lucide.Download,
            onClick = onSaveFile,
            enabled = canSave,
            isLoading = isSaving,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun AppFilePreviewActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    enabled: Boolean,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        modifier = modifier,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(12.dp),
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun AppFileImagePreview(
    preview: AppFilePreview.Image,
    modifier: Modifier = Modifier,
) {
    val zoomState = rememberZoomState()
    val coroutineScope = rememberCoroutineScope()

    BoxWithConstraints(modifier = modifier) {
        val constraints = this

        AsyncImage(
            model = File(preview.localFilePath),
            contentDescription = null,
            modifier =
                Modifier
                    .fillMaxSize()
                    .clip(RectangleShape)
                    .zoomable(zoomState),
        )

        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .background(
                        color = UserColor.getFloatingBackgroundColor(),
                        shape = RoundedCornerShape(4.dp),
                    ),
        ) {
            CommandIconButton(
                image = Lucide.Plus,
                onClick = {
                    coroutineScope.launch {
                        zoomState.changeScale(
                            targetScale = zoomState.scale + 0.5f,
                            position =
                                Offset(
                                    constraints.maxWidth.value / 2f,
                                    constraints.maxHeight.value / 2f,
                                ),
                            animationSpec = tween(),
                        )
                    }
                },
                modifier =
                    Modifier
                        .padding(4.dp)
                        .size(32.dp),
            )

            CommandIconButton(
                image = Lucide.Minus,
                onClick = {
                    coroutineScope.launch {
                        zoomState.changeScale(
                            targetScale = zoomState.scale - 0.5f,
                            position =
                                Offset(
                                    constraints.maxWidth.value / 2f,
                                    constraints.maxHeight.value / 2f,
                                ),
                            animationSpec = tween(),
                        )
                    }
                },
                modifier =
                    Modifier
                        .padding(4.dp)
                        .size(32.dp),
            )

            CommandTextButton(
                text = "100%",
                onClick = {
                    coroutineScope.launch {
                        zoomState.reset()
                    }
                },
                modifier =
                    Modifier
                        .padding(4.dp)
                        .size(32.dp),
            )
        }
    }
}

@Composable
private fun AppFileTextPreview(
    text: String,
    modifier: Modifier = Modifier,
) {
    val verticalScrollState = rememberScrollState()
    val horizontalScrollState = rememberScrollState()

    SelectionContainer {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
            modifier =
                modifier
                    .verticalScroll(verticalScrollState)
                    .horizontalScroll(horizontalScrollState),
        )
    }
}

@Composable
private fun AppFilePreviewNoImage(
    details: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = LocalAppStrings.current.appFilePreviewNoImage,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (!details.isNullOrBlank()) {
            Text(
                text = details,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview
@Composable
private fun AppFilePreviewPane_Preview() {
    AppFilePreviewPane(
        state =
            AppFilePreviewState(
                entry =
                    AppFileEntry.File(
                        name = "settings.json",
                        path = "/data/data/com.example/files/settings.json",
                        permissions = "-rw-r--r--",
                        size = 128,
                        date = "2026-05-10",
                        time = "12:00",
                    ),
                preview =
                    AppFilePreview.Text(
                        entry =
                            AppFileEntry.File(
                                name = "settings.json",
                                path = "/data/data/com.example/files/settings.json",
                                permissions = "-rw-r--r--",
                                size = 128,
                                date = "2026-05-10",
                                time = "12:00",
                            ),
                        text = "{\n  \"enabled\": true\n}",
                    ),
            ),
        onSaveFile = {},
        onOverwriteFile = {},
        onDeleteFile = {},
        modifier = Modifier.fillMaxSize(),
    )
}

private val AppFilePreviewState.isBusy: Boolean
    get() = isLoading || isSaving || isOverwriting || isDeleting
