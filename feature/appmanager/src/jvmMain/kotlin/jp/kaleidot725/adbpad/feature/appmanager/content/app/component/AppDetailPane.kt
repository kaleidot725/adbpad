package jp.kaleidot725.adbpad.feature.appmanager.content.app.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.domain.model.app.AppFileEntry
import jp.kaleidot725.adbpad.domain.model.app.InstalledApp
import jp.kaleidot725.adbpad.feature.appmanager.content.app.AppFileTreeState
import jp.kaleidot725.adbpad.feature.appmanager.content.app.component.tree.AppFileTreeView
import jp.kaleidot725.adbpad.ui.layout.ExpandableSection
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme

@Composable
fun AppDetailPane(
    app: InstalledApp?,
    isProcessing: Boolean,
    dataFileTree: AppFileTreeState,
    sdCardDataFileTree: AppFileTreeState,
    selectedDataFile: AppFileEntry?,
    selectedSdCardDataFile: AppFileEntry?,
    onSelectDataFileNode: (AppFileEntry) -> Unit,
    onSelectSdCardDataFileNode: (AppFileEntry) -> Unit,
    onPreviewDataFileNode: (AppFileEntry) -> Unit,
    onPreviewSdCardDataFileNode: (AppFileEntry) -> Unit,
    onUploadDataFileNode: (AppFileEntry) -> Unit,
    onUploadSdCardDataFileNode: (AppFileEntry) -> Unit,
    onDeleteDataFileNode: (AppFileEntry) -> Unit,
    onDeleteSdCardDataFileNode: (AppFileEntry) -> Unit,
    onRefreshDataFileNode: (AppFileEntry) -> Unit,
    onRefreshSdCardDataFileNode: (AppFileEntry) -> Unit,
    onRenameDataFileNode: (AppFileEntry) -> Unit,
    onRenameSdCardDataFileNode: (AppFileEntry) -> Unit,
    onCreateDataFileDirectoryNode: (AppFileEntry.Directory) -> Unit,
    onCreateSdCardDataFileDirectoryNode: (AppFileEntry.Directory) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (app == null) {
        AppDetailEmptyState(modifier = modifier)
    } else {
        Column(
            modifier =
                modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppInitialIcon(
                    name = app.displayName,
                    isLoading = isProcessing,
                    modifier = Modifier.size(48.dp),
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = app.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            ExpandableSection(title = LocalAppStrings.current.appDetailsTitle) {
                AppDetailPropertyRow(
                    label = LocalAppStrings.current.appPackageName,
                    value = app.packageName,
                )
            }

            val dataDir = "/data/data/${app.packageName}"
            val sdCardDataDir = "/sdcard/Android/data/${app.packageName}"
            ExpandableSection(title = LocalAppStrings.current.appDataDirectory) {
                AppDetailPropertyRow(
                    label = LocalAppStrings.current.appPathInfo,
                    value = dataDir,
                )
                AppFileTreeView(
                    root = dataDir.toAppFileRootDirectory(),
                    tree = dataFileTree,
                    selectedFile = selectedDataFile,
                    onSelectNode = onSelectDataFileNode,
                    onPreviewNode = onPreviewDataFileNode,
                    onUploadNode = onUploadDataFileNode,
                    onDeleteNode = onDeleteDataFileNode,
                    onRefreshNode = onRefreshDataFileNode,
                    onRenameNode = onRenameDataFileNode,
                    onCreateDirectoryNode = onCreateDataFileDirectoryNode,
                )
            }

            ExpandableSection(title = LocalAppStrings.current.appSdCardDataDirectory) {
                AppDetailPropertyRow(
                    label = LocalAppStrings.current.appPathInfo,
                    value = sdCardDataDir,
                )
                AppFileTreeView(
                    root = sdCardDataDir.toAppFileRootDirectory(),
                    tree = sdCardDataFileTree,
                    selectedFile = selectedSdCardDataFile,
                    onSelectNode = onSelectSdCardDataFileNode,
                    onPreviewNode = onPreviewSdCardDataFileNode,
                    onUploadNode = onUploadSdCardDataFileNode,
                    onDeleteNode = onDeleteSdCardDataFileNode,
                    onRefreshNode = onRefreshSdCardDataFileNode,
                    onRenameNode = onRenameSdCardDataFileNode,
                    onCreateDirectoryNode = onCreateSdCardDataFileDirectoryNode,
                )
            }
        }
    }
}

private fun String.toAppFileRootDirectory(): AppFileEntry.Directory =
    AppFileEntry.Directory(
        name = substringAfterLast('/').ifBlank { this },
        path = this,
        permissions = "",
        size = 0L,
        date = "",
        time = "",
    )

@Preview
@Composable
private fun AppDetailPane_Preview() {
    AdbPadTheme {
        AppDetailPane(
            app = InstalledApp("com.example.app"),
            isProcessing = false,
            dataFileTree = AppFileTreeState(),
            sdCardDataFileTree = AppFileTreeState(),
            selectedDataFile = null,
            selectedSdCardDataFile = null,
            onSelectDataFileNode = {},
            onSelectSdCardDataFileNode = {},
            onPreviewDataFileNode = {},
            onPreviewSdCardDataFileNode = {},
            onUploadDataFileNode = {},
            onUploadSdCardDataFileNode = {},
            onDeleteDataFileNode = {},
            onDeleteSdCardDataFileNode = {},
            onRefreshDataFileNode = {},
            onRefreshSdCardDataFileNode = {},
            onRenameDataFileNode = {},
            onRenameSdCardDataFileNode = {},
            onCreateDataFileDirectoryNode = {},
            onCreateSdCardDataFileDirectoryNode = {},
        )
    }
}
