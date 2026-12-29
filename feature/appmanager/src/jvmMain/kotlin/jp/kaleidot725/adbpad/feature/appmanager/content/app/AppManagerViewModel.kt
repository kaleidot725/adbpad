package jp.kaleidot725.adbpad.feature.appmanager.content.app

import com.github.michaelbull.result.getOr
import jp.kaleidot725.adbpad.domain.model.app.AppDataDirectory
import jp.kaleidot725.adbpad.domain.model.app.AppFileEntry
import jp.kaleidot725.adbpad.domain.model.app.InstalledApp
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.sort.SortType
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.domain.repository.InstalledAppRepository
import jp.kaleidot725.adbpad.domain.repository.SettingRepository
import jp.kaleidot725.adbpad.feature.appmanager.AppManagerBroadcast
import jp.kaleidot725.adbpad.feature.appmanager.AppManagerUnicast
import jp.kaleidot725.adbpad.feature.appmanager.content.app.AppAction
import jp.kaleidot725.adbpad.feature.appmanager.content.app.AppFilePreviewState
import jp.kaleidot725.adbpad.feature.appmanager.content.app.AppFileTreeState
import jp.kaleidot725.adbpad.feature.appmanager.content.app.AppProcessState
import jp.kaleidot725.adbpad.feature.appmanager.content.app.AppState
import jp.kaleidot725.adbpad.ui.strings.AppStrings
import jp.kaleidot725.adbpad.ui.strings.toAppStrings
import jp.kaleidot725.pulse.mvi.PulseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import kotlinx.coroutines.withContext
import java.awt.KeyboardFocusManager
import java.io.File
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import javax.swing.filechooser.FileNameExtensionFilter

class AppManagerViewModel(
    private val deviceRepository: DeviceRepository,
    private val installedAppRepository: InstalledAppRepository,
    private val settingRepository: SettingRepository,
    private val appRefreshRepository: AppRefreshRepository,
) : PulseViewModel<AppState, AppAction, AppEvent, AppManagerBroadcast, AppManagerUnicast>(
        initialUiState = AppState(),
    ) {
    override fun onSetup() {
        collectSelectedDevice()
        collectAppFileTreeRoots()
        coroutineScope.launch {
            appRefreshRepository.refreshEvents.collect {
                reduceRefreshApps()
            }
        }
    }

    override fun onAction(uiAction: AppAction) {
        coroutineScope.launch {
            when (uiAction) {
                AppAction.RefreshApps -> reduceRefreshApps()
                is AppAction.UpdateSearchText -> reduceUpdateSearchText(uiAction.text)
                is AppAction.UpdateSortType -> reduceUpdateSortType(uiAction.sortType)
                is AppAction.SelectApp -> reduceSelectApp(uiAction.app)
                AppAction.InstallPackage -> reduceInstallPackage()
                is AppAction.UninstallApp -> reduceUninstallApp(uiAction.app)
                AppAction.SelectNextApp -> reduceSelectNextApp()
                AppAction.SelectPreviousApp -> reduceSelectPreviousApp()
                is AppAction.SelectDataFileNode -> reduceSelectDataFileNode(uiAction.entry)
                is AppAction.SelectSdCardDataFileNode -> reduceSelectSdCardDataFileNode(uiAction.entry)
                is AppAction.PreviewDataFileNode -> reducePreviewDataFileNode(uiAction.entry)
                is AppAction.PreviewSdCardDataFileNode -> reducePreviewSdCardDataFileNode(uiAction.entry)
                is AppAction.UploadAppFileNode -> reduceUploadAppFileNode(uiAction.directory, uiAction.entry)
                is AppAction.DeleteAppFileNode -> reduceDeleteAppFileNode(uiAction.directory, uiAction.entry)
                is AppAction.RefreshAppFileNode -> reduceRefreshAppFileNode(uiAction.directory, uiAction.entry)
                is AppAction.RenameAppFileNode -> reduceRenameAppFileNode(uiAction.directory, uiAction.entry)
                is AppAction.CreateAppDirectoryNode -> reduceCreateAppDirectoryNode(uiAction.directory, uiAction.parent)
                AppAction.SavePreviewFile -> reduceSavePreviewFile()
                AppAction.OverwritePreviewFile -> reduceOverwritePreviewFile()
                AppAction.DeletePreviewFile -> reduceDeletePreviewFile()
            }
        }
    }

    override fun onReceive(broadcast: AppManagerBroadcast) {
        coroutineScope.launch {
            reduceRefreshApps()
        }
    }

    private suspend fun reduceOverwritePreviewFile() {
        val device = currentState.selectedDevice ?: return
        val entry = currentState.filePreview.entry as? AppFileEntry.File ?: return
        if (currentState.filePreview.isOverwriting) return

        val source = selectConfirmedOverwriteAppFile(entry) ?: return

        update {
            copy(
                filePreview =
                    filePreview.copy(
                        isOverwriting = true,
                        errorMessage = null,
                    ),
            )
        }

        val result = installedAppRepository.overwriteAppFile(device, source.absolutePath, entry)
        if (result.isOk) {
            val updatedEntry = entry.copy(size = source.length())
            reloadCurrentAppFileTrees()
            update {
                copy(
                    selectedDataFile = selectedDataFile.replaceIfSamePath(updatedEntry),
                    selectedSdCardDataFile = selectedSdCardDataFile.replaceIfSamePath(updatedEntry),
                )
            }
            previewAppFile(updatedEntry)
        } else {
            update {
                copy(
                    filePreview =
                        filePreview.copy(
                            isOverwriting = false,
                            errorMessage = result.error.message.ifBlank { "Failed to overwrite file" },
                        ),
                )
            }
        }
    }

    private suspend fun reduceDeletePreviewFile() {
        val device = currentState.selectedDevice ?: return
        val entry = currentState.filePreview.entry as? AppFileEntry.File ?: return
        if (currentState.filePreview.isDeleting) return
        if (!confirmDeleteAppFile(entry)) return

        update {
            copy(
                filePreview =
                    filePreview.copy(
                        isDeleting = true,
                        errorMessage = null,
                    ),
            )
        }

        val result = installedAppRepository.deleteAppFile(device, entry)
        if (result.isOk) {
            reloadCurrentAppFileTrees()
            update {
                copy(
                    selectedDataFile = selectedDataFile?.takeUnless { it.path.isSameOrChildPath(entry.path) },
                    selectedSdCardDataFile = selectedSdCardDataFile?.takeUnless { it.path.isSameOrChildPath(entry.path) },
                    filePreview = AppFilePreviewState(),
                )
            }
        } else {
            update {
                copy(
                    filePreview =
                        filePreview.copy(
                            isDeleting = false,
                            errorMessage = result.error.message.ifBlank { "Failed to delete file" },
                        ),
                )
            }
        }
    }

    private fun AppFileEntry?.replaceIfSamePath(entry: AppFileEntry): AppFileEntry? = if (this?.path == entry.path) entry else this

    private suspend fun reduceUploadAppFileNode(
        directory: AppDataDirectory,
        entry: AppFileEntry,
    ) {
        val device = currentState.selectedDevice ?: return
        val source = selectUploadAppFile(entry) ?: return
        if (entry !is AppFileEntry.Directory && !confirmOverwriteAppFile(entry, source)) return

        val result = installedAppRepository.uploadAppFile(device, source.absolutePath, entry)
        if (result.isOk) {
            if (entry is AppFileEntry.Directory) {
                refreshAppFileTreeDirectory(directory, entry, expand = true)
            } else {
                val updatedEntry = entry.withUpdatedSize(source.length())
                update {
                    updateSelectedFile(
                        directory = directory,
                        selectedFile = selectedFile(directory).replaceIfSamePath(updatedEntry),
                    )
                }
                refreshAppFileTreeParent(directory, entry)
                if (currentState.filePreview.entry?.path == entry.path) {
                    previewAppFile(updatedEntry)
                }
            }
        } else {
            showAppFileOperationError(currentStrings().upload, result.error)
        }
    }

    private suspend fun reduceCreateAppDirectoryNode(
        directory: AppDataDirectory,
        parentEntry: AppFileEntry.Directory,
    ) {
        val device = currentState.selectedDevice ?: return
        val app = currentState.selectedApp ?: return
        val directoryName = inputAppDirectoryName() ?: return

        val result = installedAppRepository.createAppDirectory(device, parentEntry, directoryName)
        if (result.isOk) {
            if (parentEntry.path.trimEnd('/') == app.rootPath(directory).trimEnd('/')) {
                refreshCurrentAppFileTree(directory)
            } else {
                refreshAppFileTreeDirectory(directory, parentEntry, expand = true)
            }
        } else {
            showAppFileOperationError(currentStrings().createDirectory, result.error)
        }
    }

    private suspend fun reduceDeleteAppFileNode(
        directory: AppDataDirectory,
        entry: AppFileEntry,
    ) {
        val device = currentState.selectedDevice ?: return
        if (!confirmDeleteAppFile(entry)) return

        val result = installedAppRepository.deleteAppFile(device, entry)
        if (result.isOk) {
            update {
                updateFileTree(directory, selectFileTree(directory).clearDirectoryCache(entry.path))
                    .clearAppFileSelection(directory, entry)
            }
            refreshAppFileTreeParent(directory, entry)
        } else {
            showAppFileOperationError(currentStrings().delete, result.error)
        }
    }

    private suspend fun reduceRefreshAppFileNode(
        directory: AppDataDirectory,
        entry: AppFileEntry,
    ) {
        if (entry is AppFileEntry.Directory) {
            refreshAppFileTreeDirectory(directory, entry, expand = true)
        } else {
            refreshAppFileTreeParent(directory, entry)
            if (currentState.filePreview.entry?.path == entry.path) {
                previewAppFile(entry)
            }
        }
    }

    private suspend fun reduceRenameAppFileNode(
        directory: AppDataDirectory,
        entry: AppFileEntry,
    ) {
        val device = currentState.selectedDevice ?: return
        val newName = inputAppFileName(entry) ?: return
        if (newName == entry.name) return

        val result = installedAppRepository.renameAppFile(device, entry, newName)
        if (result.isOk) {
            update {
                updateFileTree(directory, selectFileTree(directory).clearDirectoryCache(entry.path))
                    .clearAppFileSelection(directory, entry)
            }
            refreshAppFileTreeParent(directory, entry)
        } else {
            showAppFileOperationError(currentStrings().rename, result.error)
        }
    }

    private suspend fun reduceRefreshApps() {
        if (currentState.processState != AppProcessState.Idle) return

        update { copy(processState = AppProcessState.Loading) }
        refreshApps(device = currentState.selectedDevice)
        update { copy(processState = AppProcessState.Idle) }
    }

    private suspend fun reduceUpdateSearchText(text: String) {
        update { copy(searchText = text) }
    }

    private suspend fun reduceUpdateSortType(sortType: SortType) {
        update { copy(sortType = sortType) }
    }

    private suspend fun reduceSelectApp(app: InstalledApp) {
        update {
            copy(
                selectedAppIndex = apps.indexOf(app).takeIf { it >= 0 },
            )
        }
    }

    private suspend fun reduceInstallPackage() {
        if (currentState.processState != AppProcessState.Idle) return

        val device = currentState.selectedDevice ?: return
        val packageFile = selectInstallApplication() ?: return

        update { copy(processState = AppProcessState.Installing) }
        val isInstalled = installedAppRepository.installPackage(device, packageFile.absolutePath).isOk
        if (isInstalled) refreshApps(device)
        update { copy(processState = AppProcessState.Idle) }
    }

    private suspend fun reduceUninstallApp(app: InstalledApp) {
        if (currentState.processState != AppProcessState.Idle) return
        val device = currentState.selectedDevice ?: return

        update { copy(processState = AppProcessState.Uninstalling) }
        val isUninstalled = installedAppRepository.uninstallInstalledApp(device, app).isOk
        if (isUninstalled) refreshApps(device)
        update { copy(processState = AppProcessState.Idle) }
    }

    private suspend fun reduceSelectNextApp() {
        val targetIndex = selectNextOrPreviousApp(offset = 1)
        update {
            copy(selectedAppIndex = targetIndex)
        }
    }

    private suspend fun reduceSelectPreviousApp() {
        val targetIndex = selectNextOrPreviousApp(offset = -1)
        update {
            copy(selectedAppIndex = targetIndex)
        }
    }

    private suspend fun reduceSelectDataFileNode(entry: AppFileEntry) {
        update { copy(selectedDataFile = entry) }
        if (entry is AppFileEntry.Directory) {
            toggleDataAppDirectory(entry)
        }
    }

    private suspend fun reduceSelectSdCardDataFileNode(entry: AppFileEntry) {
        update { copy(selectedSdCardDataFile = entry) }
        if (entry is AppFileEntry.Directory) {
            toggleSdCardDataAppDirectory(entry)
        }
    }

    private suspend fun reducePreviewDataFileNode(entry: AppFileEntry) {
        update { copy(selectedDataFile = entry) }
        previewAppFile(entry)
    }

    private suspend fun reducePreviewSdCardDataFileNode(entry: AppFileEntry) {
        update { copy(selectedSdCardDataFile = entry) }
        previewAppFile(entry)
    }

    private suspend fun reduceSavePreviewFile() {
        val device = currentState.selectedDevice ?: return
        val entry = currentState.filePreview.entry as? AppFileEntry.File ?: return
        if (currentState.filePreview.isSaving) return

        val destination = selectSaveAppFile(entry) ?: return

        update {
            copy(
                filePreview =
                    filePreview.copy(
                        isSaving = true,
                        errorMessage = null,
                    ),
            )
        }

        val result = installedAppRepository.saveAppFile(device, entry, destination.absolutePath)
        update {
            copy(
                filePreview =
                    filePreview.copy(
                        isSaving = false,
                        errorMessage =
                            if (result.isErr) {
                                result.error.message.ifBlank { "Failed to save file" }
                            } else {
                                null
                            },
                    ),
            )
        }
    }

    private fun collectSelectedDevice() {
        coroutineScope.launch {
            deviceRepository.selectedDevice.collectLatest { device ->
                if (device == null) {
                    update { AppState() }
                    return@collectLatest
                }

                update { copy(processState = AppProcessState.Loading) }
                update { copy(selectedDevice = device) }
                refreshApps(device)
                update { copy(processState = AppProcessState.Idle) }
            }
        }
    }

    private fun collectAppFileTreeRoots() {
        coroutineScope.launch {
            state
                .map { it.selectedDevice to it.selectedApp }
                .distinctUntilChanged()
                .collectLatest { (device, app) -> refreshAppFileTreeRoots(device, app) }
        }
    }

    private suspend fun selectInstallApplication(): File? =
        withContext(Dispatchers.Swing) {
            val chooser =
                JFileChooser().apply {
                    dialogTitle = currentStrings().selectInstallPackage
                    fileSelectionMode = JFileChooser.FILES_ONLY
                    isAcceptAllFileFilterUsed = false
                    fileFilter = FileNameExtensionFilter("APK", "apk")
                }
            val parent = KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
            val result = chooser.showOpenDialog(parent)
            if (result == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null
        }

    private suspend fun selectSaveAppFile(entry: AppFileEntry.File): File? =
        withContext(Dispatchers.Swing) {
            val chooser =
                JFileChooser().apply {
                    dialogTitle = currentStrings().download
                    fileSelectionMode = JFileChooser.FILES_ONLY
                    selectedFile = File(entry.name)
                }
            val parent = KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
            val result = chooser.showSaveDialog(parent)
            if (result == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null
        }

    private suspend fun selectUploadAppFile(entry: AppFileEntry): File? =
        withContext(Dispatchers.Swing) {
            val chooser =
                JFileChooser().apply {
                    dialogTitle =
                        if (entry is AppFileEntry.Directory) {
                            "Upload file to ${entry.name}"
                        } else {
                            "Upload file to replace ${entry.name}"
                        }
                    fileSelectionMode = JFileChooser.FILES_ONLY
                }
            val parent = KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
            val result = chooser.showOpenDialog(parent)
            if (result == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null
        }

    private suspend fun selectOverwriteAppFile(entry: AppFileEntry.File): File? =
        withContext(Dispatchers.Swing) {
            val chooser =
                JFileChooser().apply {
                    dialogTitle = "Overwrite ${entry.name}"
                    fileSelectionMode = JFileChooser.FILES_ONLY
                }
            val parent = KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
            val result = chooser.showOpenDialog(parent)
            if (result == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null
        }

    private suspend fun selectConfirmedOverwriteAppFile(entry: AppFileEntry.File): File? {
        val source = selectOverwriteAppFile(entry) ?: return null
        return if (confirmOverwriteAppFile(entry, source)) source else null
    }

    private suspend fun confirmOverwriteAppFile(
        entry: AppFileEntry,
        source: File,
    ): Boolean =
        withContext(Dispatchers.Swing) {
            val parent = KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
            val result =
                JOptionPane.showConfirmDialog(
                    parent,
                    "Overwrite ${entry.name} with ${source.name}?",
                    "Overwrite",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE,
                )
            result == JOptionPane.YES_OPTION
        }

    private suspend fun confirmDeleteAppFile(entry: AppFileEntry): Boolean =
        withContext(Dispatchers.Swing) {
            val parent = KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
            val targetType = if (entry is AppFileEntry.Directory) "directory" else "file"
            val result =
                JOptionPane.showConfirmDialog(
                    parent,
                    "Delete $targetType ${entry.name}?",
                    currentStrings().delete,
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE,
                )
            result == JOptionPane.YES_OPTION
        }

    private suspend fun inputAppFileName(entry: AppFileEntry): String? =
        withContext<String?>(Dispatchers.Swing) {
            val parent = KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
            var selectedName: String? = null
            var isSelecting = true
            while (isSelecting) {
                val input =
                    JOptionPane.showInputDialog(
                        parent,
                        "New name",
                        currentStrings().rename,
                        JOptionPane.PLAIN_MESSAGE,
                        null,
                        null,
                        entry.name,
                    ) as? String

                if (input == null) {
                    isSelecting = false
                } else {
                    val name = input.trim()
                    when {
                        name.isBlank() -> isSelecting = false
                        name.contains("/") -> {
                            JOptionPane.showMessageDialog(
                                parent,
                                "Name cannot contain /",
                                currentStrings().rename,
                                JOptionPane.ERROR_MESSAGE,
                            )
                        }
                        else -> {
                            selectedName = name
                            isSelecting = false
                        }
                    }
                }
            }
            selectedName
        }

    private suspend fun inputAppDirectoryName(): String? =
        withContext<String?>(Dispatchers.Swing) {
            val parent = KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
            var selectedName: String? = null
            var isSelecting = true
            while (isSelecting) {
                val input =
                    JOptionPane.showInputDialog(
                        parent,
                        currentStrings().createDirectory,
                        currentStrings().createDirectory,
                        JOptionPane.PLAIN_MESSAGE,
                        null,
                        null,
                        "new_directory",
                    ) as? String

                if (input == null) {
                    isSelecting = false
                } else {
                    val name = input.trim()
                    when {
                        name.isBlank() -> isSelecting = false
                        name.contains("/") -> {
                            JOptionPane.showMessageDialog(
                                parent,
                                "Name cannot contain /",
                                currentStrings().createDirectory,
                                JOptionPane.ERROR_MESSAGE,
                            )
                        }
                        else -> {
                            selectedName = name
                            isSelecting = false
                        }
                    }
                }
            }
            selectedName
        }

    private suspend fun showAppFileOperationError(
        title: String,
        exception: AdbPadError,
    ) {
        withContext(Dispatchers.Swing) {
            val parent = KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
            JOptionPane.showMessageDialog(
                parent,
                exception.message.ifBlank { "Failed to update file" },
                title,
                JOptionPane.ERROR_MESSAGE,
            )
        }
    }

    private fun selectNextOrPreviousApp(offset: Int): Int {
        val filteredApps = currentState.filteredApps
        if (filteredApps.isEmpty()) return 0

        val currentIndex = filteredApps.indexOf(currentState.selectedApp)
        val targetIndex = (currentIndex + offset).coerceIn(0, filteredApps.lastIndex)
        return currentState.apps.indexOf(filteredApps[targetIndex]).coerceAtLeast(0)
    }

    private suspend fun refreshApps(device: Device? = null) {
        val device = device ?: return
        val selectedApp = currentState.selectedApp
        val apps = installedAppRepository.getInstalledApps(device).getOr(emptyList())
        val selectedAppIndex =
            selectedApp
                ?.let { apps.indexOf(it) }
                ?.takeIf { it >= 0 }
                ?: apps.indices.firstOrNull()
        update {
            copy(
                apps = apps,
                selectedAppIndex = selectedAppIndex,
            )
        }
    }

    private suspend fun refreshAppFileTreeRoots(
        device: Device?,
        app: InstalledApp?,
    ) {
        if (device == null || app == null) {
            update {
                copy(
                    dataFileTree = AppFileTreeState(),
                    sdCardDataFileTree = AppFileTreeState(),
                    selectedDataFile = null,
                    selectedSdCardDataFile = null,
                    filePreview = AppFilePreviewState(),
                )
            }
        } else {
            refreshDataAppFileTree(device, app)
            refreshSdCardDataAppFileTree(device, app)
        }
    }

    private suspend fun reloadCurrentAppFileTrees() {
        val device = currentState.selectedDevice ?: return
        val app = currentState.selectedApp ?: return

        update {
            copy(
                dataFileTree = AppFileTreeState(),
                sdCardDataFileTree = AppFileTreeState(),
            )
        }

        refreshDataAppFileTree(device, app)
        refreshSdCardDataAppFileTree(device, app)
    }

    private suspend fun refreshCurrentAppFileTree(directory: AppDataDirectory) {
        val device = currentState.selectedDevice ?: return
        val app = currentState.selectedApp ?: return

        when (directory) {
            AppDataDirectory.Data -> refreshDataAppFileTree(device, app)
            AppDataDirectory.SdCardData -> refreshSdCardDataAppFileTree(device, app)
        }
    }

    private suspend fun refreshAppFileTreeParent(
        directory: AppDataDirectory,
        entry: AppFileEntry,
    ) {
        val app = currentState.selectedApp ?: return
        val parentPath = entry.parentPath() ?: return
        val rootPath = app.rootPath(directory).trimEnd('/')

        if (parentPath.trimEnd('/') == rootPath) {
            refreshCurrentAppFileTree(directory)
        } else {
            refreshAppFileTreeDirectory(
                directory = directory,
                entry = parentPath.toDirectoryEntry(),
                expand = false,
            )
        }
    }

    private suspend fun refreshAppFileTreeDirectory(
        directory: AppDataDirectory,
        entry: AppFileEntry.Directory,
        expand: Boolean,
    ) {
        val device = currentState.selectedDevice ?: return
        val packageName = currentState.selectedApp?.packageName ?: return

        update {
            val tree = selectFileTree(directory)
            updateFileTree(
                directory = directory,
                tree =
                    tree.copy(
                        expandedPaths = if (expand) tree.expandedPaths + entry.path else tree.expandedPaths,
                        loadingPaths = tree.loadingPaths + entry.path,
                        errorMessages = tree.errorMessages - entry.path,
                    ),
            )
        }

        val result = installedAppRepository.getAppFileChildren(device, entry)
        if (currentState.selectedApp?.packageName != packageName) return

        update {
            val tree = selectFileTree(directory)
            val nextTree =
                if (result.isOk) {
                    tree.copy(
                        childrenByPath = tree.childrenByPath + (entry.path to result.value),
                        loadingPaths = tree.loadingPaths - entry.path,
                        errorMessages = tree.errorMessages - entry.path,
                    )
                } else {
                    tree.copy(
                        loadingPaths = tree.loadingPaths - entry.path,
                        errorMessages =
                            tree.errorMessages + (entry.path to result.error.message.ifBlank { "Failed to load files" }),
                    )
                }
            updateFileTree(directory, nextTree)
        }
    }

    private suspend fun refreshDataAppFileTree(
        device: Device,
        app: InstalledApp,
    ) = refreshAppFileTree(
        device = device,
        app = app,
        directory = AppDataDirectory.Data,
        selectTree = { dataFileTree },
        updateTree = { copy(dataFileTree = it) },
    )

    private suspend fun refreshSdCardDataAppFileTree(
        device: Device,
        app: InstalledApp,
    ) = refreshAppFileTree(
        device = device,
        app = app,
        directory = AppDataDirectory.SdCardData,
        selectTree = { sdCardDataFileTree },
        updateTree = { copy(sdCardDataFileTree = it) },
    )

    private suspend fun refreshAppFileTree(
        device: Device,
        app: InstalledApp,
        directory: AppDataDirectory,
        selectTree: AppState.() -> AppFileTreeState,
        updateTree: AppState.(AppFileTreeState) -> AppState,
    ) {
        if (currentState.selectedDevice != device || currentState.selectedApp != app) return

        update {
            updateTree(
                selectTree().copy(
                    isLoading = true,
                    errorMessage = null,
                ),
            )
        }

        val result = installedAppRepository.getAppFiles(device, app, directory)
        update {
            val nextTree =
                if (result.isOk) {
                    selectTree().copy(
                        entries = result.value,
                        isLoading = false,
                        errorMessage = null,
                    )
                } else {
                    selectTree().copy(
                        isLoading = false,
                        errorMessage = result.error.message.ifBlank { "Failed to load files" },
                    )
                }

            updateTree(nextTree)
        }
    }

    private suspend fun toggleDataAppDirectory(entry: AppFileEntry.Directory) =
        toggleAppDirectory(
            entry = entry,
            selectTree = { dataFileTree },
            updateTree = { copy(dataFileTree = it) },
        )

    private suspend fun toggleSdCardDataAppDirectory(entry: AppFileEntry.Directory) =
        toggleAppDirectory(
            entry = entry,
            selectTree = { sdCardDataFileTree },
            updateTree = { copy(sdCardDataFileTree = it) },
        )

    private suspend fun toggleAppDirectory(
        entry: AppFileEntry.Directory,
        selectTree: AppState.() -> AppFileTreeState,
        updateTree: AppState.(AppFileTreeState) -> AppState,
    ) {
        val tree = currentState.selectTree()
        val isExpanded = tree.expandedPaths.contains(entry.path)
        val isLoaded = tree.childrenByPath.containsKey(entry.path)

        update {
            val currentTree = selectTree()
            val nextTree =
                if (isExpanded) {
                    currentTree.clearDirectoryCache(entry.path)
                } else {
                    currentTree.copy(expandedPaths = currentTree.expandedPaths + entry.path)
                }
            updateTree(nextTree)
        }

        if (!isExpanded && !isLoaded) {
            loadAppFileTreeChildren(entry, selectTree, updateTree)
        }
    }

    private fun AppState.selectFileTree(directory: AppDataDirectory): AppFileTreeState =
        when (directory) {
            AppDataDirectory.Data -> dataFileTree
            AppDataDirectory.SdCardData -> sdCardDataFileTree
        }

    private fun AppState.updateFileTree(
        directory: AppDataDirectory,
        tree: AppFileTreeState,
    ): AppState =
        when (directory) {
            AppDataDirectory.Data -> copy(dataFileTree = tree)
            AppDataDirectory.SdCardData -> copy(sdCardDataFileTree = tree)
        }

    private fun AppState.selectedFile(directory: AppDataDirectory): AppFileEntry? =
        when (directory) {
            AppDataDirectory.Data -> selectedDataFile
            AppDataDirectory.SdCardData -> selectedSdCardDataFile
        }

    private fun AppState.updateSelectedFile(
        directory: AppDataDirectory,
        selectedFile: AppFileEntry?,
    ): AppState =
        when (directory) {
            AppDataDirectory.Data -> copy(selectedDataFile = selectedFile)
            AppDataDirectory.SdCardData -> copy(selectedSdCardDataFile = selectedFile)
        }

    private fun AppState.clearAppFileSelection(
        directory: AppDataDirectory,
        entry: AppFileEntry,
    ): AppState {
        val nextSelectedFile =
            selectedFile(directory)
                ?.takeUnless { it.path.isSameOrChildPath(entry.path) }
        val nextFilePreview =
            filePreview
                .takeUnless { it.entry?.path?.isSameOrChildPath(entry.path) == true }
                ?: AppFilePreviewState()

        return updateSelectedFile(directory, nextSelectedFile).copy(filePreview = nextFilePreview)
    }

    private fun AppFileEntry.withUpdatedSize(size: Long): AppFileEntry =
        when (this) {
            is AppFileEntry.Directory -> copy(size = size)
            is AppFileEntry.File -> copy(size = size)
            is AppFileEntry.Link -> copy(size = size)
            is AppFileEntry.Other -> copy(size = size)
        }

    private fun AppFileEntry.parentPath(): String? =
        path
            .trimEnd('/')
            .substringBeforeLast('/', missingDelimiterValue = "")
            .takeIf { it.isNotBlank() }

    private fun String.toDirectoryEntry(): AppFileEntry.Directory =
        AppFileEntry.Directory(
            name = substringAfterLast('/'),
            path = this,
            permissions = "",
            size = 0L,
            date = "",
            time = "",
        )

    private fun InstalledApp.rootPath(directory: AppDataDirectory): String =
        when (directory) {
            AppDataDirectory.Data -> "/data/data/$packageName"
            AppDataDirectory.SdCardData -> "/sdcard/Android/data/$packageName"
        }

    private fun AppFileTreeState.clearDirectoryCache(path: String): AppFileTreeState =
        copy(
            expandedPaths = expandedPaths.filterNot { it.isSameOrChildPath(path) }.toSet(),
            childrenByPath = childrenByPath.filterKeys { !it.isSameOrChildPath(path) },
            loadingPaths = loadingPaths.filterNot { it.isSameOrChildPath(path) }.toSet(),
            errorMessages = errorMessages.filterKeys { !it.isSameOrChildPath(path) },
        )

    private fun String.isSameOrChildPath(parentPath: String): Boolean {
        val parent = parentPath.trimEnd('/')
        val current = trimEnd('/')
        return current == parent || current.startsWith("$parent/")
    }

    private suspend fun loadAppFileTreeChildren(
        entry: AppFileEntry.Directory,
        selectTree: AppState.() -> AppFileTreeState,
        updateTree: AppState.(AppFileTreeState) -> AppState,
    ) {
        val device = currentState.selectedDevice ?: return
        val packageName = currentState.selectedApp?.packageName ?: return

        update {
            val tree = selectTree()
            updateTree(
                tree.copy(
                    loadingPaths = tree.loadingPaths + entry.path,
                    errorMessages = tree.errorMessages - entry.path,
                ),
            )
        }

        val result = installedAppRepository.getAppFileChildren(device, entry)
        if (currentState.selectedApp?.packageName != packageName) return
        if (!currentState.selectTree().loadingPaths.contains(entry.path)) return

        update {
            val tree = selectTree()
            val nextTree =
                if (result.isOk) {
                    tree.copy(
                        childrenByPath = tree.childrenByPath + (entry.path to result.value),
                        loadingPaths = tree.loadingPaths - entry.path,
                        errorMessages = tree.errorMessages - entry.path,
                    )
                } else {
                    tree.copy(
                        loadingPaths = tree.loadingPaths - entry.path,
                        errorMessages =
                            tree.errorMessages + (entry.path to result.error.message.ifBlank { "Failed to load files" }),
                    )
                }

            updateTree(nextTree)
        }
    }

    private suspend fun previewAppFile(entry: AppFileEntry) {
        val device = currentState.selectedDevice ?: return
        update {
            copy(
                filePreview =
                    AppFilePreviewState(
                        entry = entry,
                        isLoading = true,
                    ),
            )
        }

        val result = installedAppRepository.getAppFilePreview(device, entry)
        update {
            if (result.isOk) {
                copy(
                    filePreview =
                        AppFilePreviewState(
                            entry = entry,
                            preview = result.value,
                        ),
                )
            } else {
                copy(
                    filePreview =
                        AppFilePreviewState(
                            entry = entry,
                            errorMessage = result.error.message.ifBlank { "Failed to load preview" },
                        ),
                )
            }
        }
    }

    private suspend fun currentStrings(): AppStrings = settingRepository.getLanguage().getOr(LanguageType.ENGLISH).toAppStrings()
}
