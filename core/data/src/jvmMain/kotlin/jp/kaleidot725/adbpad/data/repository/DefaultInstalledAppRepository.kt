package jp.kaleidot725.adbpad.data.repository

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.data.local.AdbClient
import jp.kaleidot725.adbpad.data.local.AdbInstallResult
import jp.kaleidot725.adbpad.data.local.AdbSyncResult
import jp.kaleidot725.adbpad.data.model.ShellOutput
import jp.kaleidot725.adbpad.domain.model.app.AppDataDirectory
import jp.kaleidot725.adbpad.domain.model.app.AppFileEntry
import jp.kaleidot725.adbpad.domain.model.app.AppFilePreview
import jp.kaleidot725.adbpad.domain.model.app.InstalledApp
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.repository.InstalledAppRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.Locale
import kotlin.io.path.createTempFile

class DefaultInstalledAppRepository(
    private val adbClient: AdbClient,
) : InstalledAppRepository {
    override suspend fun getInstalledApps(device: Device): Result<List<InstalledApp>, AdbPadError> =
        withContext(Dispatchers.IO) {
            try {
                val result = adbClient.shell(device.serial, "pm list packages -3")
                if (result.exitCode != 0) {
                    return@withContext Err(AdbPadError.Adb(result.errorMessage("Failed to list installed apps")))
                }
                val apps =
                    result.output
                        .lineSequence()
                        .mapNotNull { it.toInstalledApp() }
                        .sortedBy { it.packageName.lowercase(Locale.getDefault()) }
                        .toList()
                Ok(apps)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                Err(AdbPadError.Adb(exception.message ?: "Failed to list installed apps"))
            }
        }

    override suspend fun installPackage(
        device: Device,
        packageFilePath: String,
    ): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            try {
                val packageFile = File(packageFilePath)
                when (val result = adbClient.install(device.serial, packageFile, reinstall = true)) {
                    is AdbInstallResult.Success -> Ok(Unit)
                    is AdbInstallResult.Failure -> Err(AdbPadError.Adb(result.reason))
                }
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                Err(AdbPadError.Adb(exception.message ?: "Failed to install package"))
            }
        }

    override suspend fun uninstallInstalledApp(
        device: Device,
        app: InstalledApp,
    ): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            try {
                val result = adbClient.shell(device.serial, "pm uninstall ${app.packageName}")
                if (result.exitCode == 0 && !result.output.contains("Failure", ignoreCase = true)) {
                    Ok(Unit)
                } else {
                    Err(AdbPadError.Adb(result.errorMessage("Failed to uninstall ${app.packageName}")))
                }
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                Err(AdbPadError.Adb(exception.message ?: "Failed to uninstall ${app.packageName}"))
            }
        }

    override suspend fun getAppFiles(
        device: Device,
        app: InstalledApp,
        directory: AppDataDirectory,
    ): Result<List<AppFileEntry>, AdbPadError> =
        withContext(Dispatchers.IO) {
            try {
                val rootPath = getRootPath(app, directory)
                Ok(listRemoteFiles(device, rootPath))
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                Err(AdbPadError.Adb(exception.message ?: "Failed to list files"))
            }
        }

    override suspend fun getAppFileChildren(
        device: Device,
        directory: AppFileEntry.Directory,
    ): Result<List<AppFileEntry>, AdbPadError> =
        withContext(Dispatchers.IO) {
            try {
                Ok(listRemoteFiles(device, directory.path))
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                Err(AdbPadError.Adb(exception.message ?: "Failed to list directory"))
            }
        }

    override suspend fun getAppFilePreview(
        device: Device,
        entry: AppFileEntry,
    ): Result<AppFilePreview, AdbPadError> =
        withContext(Dispatchers.IO) {
            try {
                if (entry !is AppFileEntry.File) return@withContext Ok(AppFilePreview.Unsupported(entry))

                val preview =
                    when {
                        entry.size == 0L && entry.isTextFile() -> AppFilePreview.Text(entry, "")
                        entry.size == 0L -> AppFilePreview.Unsupported(entry)
                        entry.isImageFile() -> AppFilePreview.Image(entry, pullAppFile(device, entry).absolutePath)
                        entry.isTextFile() -> AppFilePreview.Text(entry, pullAppFile(device, entry).readText())
                        else -> AppFilePreview.Unsupported(entry)
                    }
                Ok(preview)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                Err(AdbPadError.Adb(exception.message ?: "Failed to preview file"))
            }
        }

    override suspend fun saveAppFile(
        device: Device,
        entry: AppFileEntry.File,
        destinationPath: String,
    ): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            try {
                val target = prepareDestinationFile(File(destinationPath))
                if (entry.size == 0L) {
                    target.outputStream().use { }
                } else {
                    pullAppFile(device, entry, target)
                }
                Ok(Unit)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                Err(AdbPadError.Io(exception.message ?: "Failed to save file"))
            }
        }

    override suspend fun overwriteAppFile(
        device: Device,
        sourcePath: String,
        destination: AppFileEntry.File,
    ): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            try {
                val source = File(sourcePath)
                if (!source.isFile) throw IOException("${source.name} is not a file")

                val privateDataPath = destination.path.toPrivateDataPath()
                if (privateDataPath != null) {
                    pushPrivateDataFile(device, source, privateDataPath, destination.name)
                } else {
                    val pushResult = adbClient.push(device.serial, source, destination.path)
                    if (pushResult is AdbSyncResult.Failure) {
                        throw IOException("Failed to overwrite ${destination.name}: ${pushResult.reason}")
                    }
                }
                Ok(Unit)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                Err(AdbPadError.Io(exception.message ?: "Failed to overwrite file"))
            }
        }

    override suspend fun uploadAppFile(
        device: Device,
        sourcePath: String,
        destination: AppFileEntry,
    ): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            try {
                val source = File(sourcePath)
                if (!source.isFile) throw IOException("${source.name} is not a file")

                val destinationPath =
                    when (destination) {
                        is AppFileEntry.Directory -> destination.path.resolveChildPath(source.name)
                        else -> destination.path
                    }
                val privateDataPath = destinationPath.toPrivateDataPath()
                if (privateDataPath != null) {
                    pushPrivateDataFile(device, source, privateDataPath, source.name)
                } else {
                    val pushResult = adbClient.push(device.serial, source, destinationPath)
                    if (pushResult is AdbSyncResult.Failure) {
                        throw IOException("Failed to upload ${source.name}: ${pushResult.reason}")
                    }
                }
                Ok(Unit)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                Err(AdbPadError.Io(exception.message ?: "Failed to upload file"))
            }
        }

    override suspend fun deleteAppFile(
        device: Device,
        entry: AppFileEntry,
    ): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            try {
                val commandPrefix = if (entry is AppFileEntry.Directory) "rm -rf" else "rm -f"
                val privateDataPath = entry.path.toPrivateDataPath()
                val result =
                    if (privateDataPath != null) {
                        executeRunAsCommand(
                            device = device,
                            packageName = privateDataPath.packageName,
                            command = "$commandPrefix ${privateDataPath.relativePath.toShellArgument()}",
                        )
                    } else {
                        adbClient.shell(device.serial, "$commandPrefix ${entry.path.toShellArgument()}")
                    }

                if (result.exitCode != 0) throw IOException(result.errorMessage("Failed to delete ${entry.name}"))
                Ok(Unit)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                Err(AdbPadError.Adb(exception.message ?: "Failed to delete file"))
            }
        }

    override suspend fun renameAppFile(
        device: Device,
        entry: AppFileEntry,
        name: String,
    ): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            try {
                val normalizedName = AppFileOperationCommand.normalizeFileName(name)
                val parentPath = entry.parentPath() ?: throw IOException("Cannot rename ${entry.name}")
                val destinationPath = parentPath.resolveChildPath(normalizedName)
                val sourcePrivateDataPath = entry.path.toPrivateDataPath()
                val destinationPrivateDataPath = destinationPath.toPrivateDataPath()
                val result =
                    if (sourcePrivateDataPath != null) {
                        if (
                            destinationPrivateDataPath == null ||
                            sourcePrivateDataPath.packageName != destinationPrivateDataPath.packageName
                        ) {
                            throw IOException("Cannot rename ${entry.name}")
                        }
                        executeRunAsCommand(
                            device = device,
                            packageName = sourcePrivateDataPath.packageName,
                            command =
                                "mv ${sourcePrivateDataPath.relativePath.toShellArgument()} " +
                                    destinationPrivateDataPath.relativePath.toShellArgument(),
                        )
                    } else {
                        adbClient.shell(
                            device.serial,
                            "mv ${entry.path.toShellArgument()} ${destinationPath.toShellArgument()}",
                        )
                    }

                if (result.exitCode != 0) throw IOException(result.errorMessage("Failed to rename ${entry.name}"))
                Ok(Unit)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                Err(AdbPadError.Adb(exception.message ?: "Failed to rename file"))
            }
        }

    override suspend fun createAppDirectory(
        device: Device,
        parent: AppFileEntry.Directory,
        name: String,
    ): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            try {
                val directoryName = AppFileOperationCommand.normalizeFileName(name)
                val directoryPath = parent.path.resolveChildPath(directoryName)
                val privateDataPath = directoryPath.toPrivateDataPath()
                val result =
                    if (privateDataPath != null) {
                        executeRunAsCommand(
                            device = device,
                            packageName = privateDataPath.packageName,
                            command = AppFileOperationCommand.mkdirCommand(privateDataPath.relativePath),
                        )
                    } else {
                        adbClient.shell(device.serial, AppFileOperationCommand.mkdirCommand(directoryPath))
                    }

                if (result.exitCode != 0) throw IOException(result.errorMessage("Failed to create $directoryName"))
                Ok(Unit)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                Err(AdbPadError.Adb(exception.message ?: "Failed to create directory"))
            }
        }

    private fun pullAppFile(
        device: Device,
        entry: AppFileEntry.File,
    ): File {
        val localFile = createPreviewFile(entry)
        pullAppFile(device, entry, localFile)
        return localFile
    }

    private fun pullAppFile(
        device: Device,
        entry: AppFileEntry.File,
        localFile: File,
    ) {
        val privateDataPath = entry.path.toPrivateDataPath()
        if (privateDataPath != null) {
            val bytes =
                adbClient.execRawBytes(
                    serial = device.serial,
                    destination =
                        "exec:run-as ${privateDataPath.packageName.toShellArgument()} " +
                            "cat ${privateDataPath.relativePath.toShellArgument()}",
                )
            localFile.writeBytes(bytes)
            return
        }

        val pullResult = adbClient.pull(device.serial, localFile, entry.path)
        if (pullResult is AdbSyncResult.Failure) {
            throw IOException("Failed to load ${entry.name}: ${pullResult.reason}")
        }
    }

    private fun pushPrivateDataFile(
        device: Device,
        source: File,
        privateDataPath: PrivateDataPath,
        targetName: String,
    ) {
        val remoteTempFile = "/data/local/tmp/adbpad-${System.nanoTime()}-${source.name.toSafeRemoteFileName()}"
        try {
            val pushResult = adbClient.push(device.serial, source, remoteTempFile, mode = 0b110100100)
            if (pushResult is AdbSyncResult.Failure) {
                throw IOException("Failed to upload ${source.name}: ${pushResult.reason}")
            }
            val result =
                executeRunAsCommand(
                    device = device,
                    packageName = privateDataPath.packageName,
                    command =
                        "cp ${remoteTempFile.toShellArgument()} " +
                            privateDataPath.relativePath.toShellArgument(),
                )
            if (result.exitCode != 0) throw IOException(result.errorMessage("Failed to upload $targetName"))
        } finally {
            runCatching {
                adbClient.shell(device.serial, "rm -f ${remoteTempFile.toShellArgument()}")
            }
        }
    }

    private fun createPreviewFile(entry: AppFileEntry.File): File {
        val extension = entry.extension()
        val suffix = if (extension.isBlank()) ".tmp" else ".$extension"
        return createTempFile(prefix = "adbpad-preview-", suffix = suffix)
            .toFile()
            .apply { deleteOnExit() }
    }

    private fun prepareDestinationFile(destination: File): File {
        if (destination.exists() && destination.isDirectory) {
            throw IOException("${destination.name} is a directory")
        }
        destination.parentFile?.mkdirs()
        if (!destination.exists() && !destination.createNewFile()) {
            throw IOException("Failed to create ${destination.name}")
        }
        return destination
    }

    private fun getRootPath(
        app: InstalledApp,
        directory: AppDataDirectory,
    ): String =
        when (directory) {
            AppDataDirectory.Data -> "/data/data/${app.packageName}"
            AppDataDirectory.SdCardData -> "/sdcard/Android/data/${app.packageName}"
        }

    private fun listRemoteFiles(
        device: Device,
        directory: String,
    ): List<AppFileEntry> {
        val privateDataPath = directory.toPrivateDataPath()
        val result =
            if (privateDataPath != null) {
                executeRunAsCommand(
                    device = device,
                    packageName = privateDataPath.packageName,
                    command = "ls -la ${privateDataPath.relativePath.toShellArgument()}",
                )
            } else {
                adbClient.shell(device.serial, "ls -la ${directory.toShellArgument()}")
            }
        if (result.exitCode != 0) throw IOException(result.errorMessage("Failed to load $directory"))
        return result.output.toAppFileEntriesFromLs(directory)
    }

    private fun String.toInstalledApp(): InstalledApp? {
        val line = trim()
        if (!line.startsWith(PACKAGE_PREFIX)) return null
        return InstalledApp(packageName = line.removePrefix(PACKAGE_PREFIX))
    }

    private fun executeRunAsCommand(
        device: Device,
        packageName: String,
        command: String,
    ): ShellOutput = adbClient.shell(device.serial, "run-as ${packageName.toShellArgument()} $command")

    private fun AppFileEntry.parentPath(): String? =
        path
            .trimEnd('/')
            .substringBeforeLast('/', missingDelimiterValue = "")
            .takeIf { it.isNotBlank() }

    private fun AppFileEntry.File.isImageFile(): Boolean = extension() in IMAGE_FILE_EXTENSIONS

    private fun AppFileEntry.File.isTextFile(): Boolean {
        val normalizedName = name.lowercase(Locale.getDefault())
        return extension() in TEXT_FILE_EXTENSIONS || normalizedName in TEXT_FILE_NAMES
    }

    private fun AppFileEntry.File.extension(): String =
        name
            .substringAfterLast('.', missingDelimiterValue = "")
            .lowercase(Locale.getDefault())

    companion object {
        private const val PACKAGE_PREFIX = "package:"
        private val IMAGE_FILE_EXTENSIONS = setOf("bmp", "gif", "jpeg", "jpg", "png", "webp")
        private val TEXT_FILE_EXTENSIONS =
            setOf(
                "cfg",
                "conf",
                "css",
                "csv",
                "gradle",
                "htm",
                "html",
                "ini",
                "java",
                "js",
                "json",
                "kt",
                "kts",
                "log",
                "md",
                "properties",
                "sh",
                "toml",
                "txt",
                "xml",
                "yaml",
                "yml",
            )
        private val TEXT_FILE_NAMES = setOf("changelog", "license", "notice", "readme")
    }
}

internal object AppFileOperationCommand {
    fun normalizeFileName(name: String): String {
        val normalizedName = name.trim()
        if (normalizedName.isBlank() || normalizedName.contains("/")) {
            throw IOException("Invalid name")
        }
        return normalizedName
    }

    fun mkdirCommand(path: String): String = "mkdir -p ${path.toShellArgument()}"
}

internal fun String.toPrivateDataPath(): PrivateDataPath? {
    if (!startsWith(DATA_DIRECTORY_PREFIX)) return null
    val withoutPrefix = removePrefix(DATA_DIRECTORY_PREFIX)
    val packageName = withoutPrefix.substringBefore('/').takeIf { it.isNotBlank() } ?: return null
    val relativePath =
        withoutPrefix
            .substringAfter('/', missingDelimiterValue = ".")
            .ifBlank { "." }
    return PrivateDataPath(packageName = packageName, relativePath = relativePath)
}

internal fun String.toAppFileEntriesFromLs(directory: String): List<AppFileEntry> =
    lineSequence()
        .mapNotNull { it.toAppFileEntryFromLs(directory) }
        .filterNot { it.name == "." || it.name == ".." }
        .sortedWith(appFileEntryComparator())
        .toList()

internal fun String.toShellArgument(): String = "'${replace("'", "'\\''")}'"

internal fun String.toSafeRemoteFileName(): String =
    replace(REMOTE_FILE_NAME_REGEX, "_")
        .ifBlank { "file" }

internal fun String.resolveChildPath(name: String): String = if (endsWith("/")) "$this$name" else "$this/$name"

internal data class PrivateDataPath(
    val packageName: String,
    val relativePath: String,
)

private enum class RemoteFileType {
    DIRECTORY,
    REGULAR_FILE,
    SYMBOLIC_LINK,
    OTHER,
}

private fun String.toAppFileEntryFromLs(directory: String): AppFileEntry? {
    val match = LS_LINE_REGEX.matchEntire(trim()) ?: return null
    val permissions = match.groupValues[1]
    val size = match.groupValues[4].filter { it.isDigit() }.toLongOrNull() ?: 0L
    val date = match.groupValues[5]
    val time = match.groupValues[6]
    var name = match.groupValues[7]
    val type =
        when (permissions.firstOrNull()) {
            '-' -> RemoteFileType.REGULAR_FILE
            'd' -> RemoteFileType.DIRECTORY
            'l' -> RemoteFileType.SYMBOLIC_LINK
            else -> RemoteFileType.OTHER
        }

    if (type == RemoteFileType.SYMBOLIC_LINK) {
        name = name.substringBefore(" -> ").trim()
    }

    val path = directory.resolveChildPath(name)
    return when (type) {
        RemoteFileType.DIRECTORY ->
            AppFileEntry.Directory(name = name, path = path, permissions = permissions, size = size, date = date, time = time)
        RemoteFileType.REGULAR_FILE ->
            AppFileEntry.File(name = name, path = path, permissions = permissions, size = size, date = date, time = time)
        RemoteFileType.SYMBOLIC_LINK ->
            AppFileEntry.Link(name = name, path = path, permissions = permissions, size = size, date = date, time = time)
        RemoteFileType.OTHER ->
            AppFileEntry.Other(name = name, path = path, permissions = permissions, size = size, date = date, time = time)
    }
}

private fun appFileEntryComparator(): Comparator<AppFileEntry> =
    compareByDescending<AppFileEntry> { it.isDirectory }
        .thenBy { it.name.lowercase(Locale.getDefault()) }

private const val DATA_DIRECTORY_PREFIX = "/data/data/"
private val REMOTE_FILE_NAME_REGEX = Regex("[^A-Za-z0-9._-]")
private val LS_LINE_REGEX =
    Regex(
        "^([bcdlsp-][-r][-w][-xsS][-r][-w][-xsS][-r][-w][-xstST])\\s+" +
            "(?:\\d+\\s+)?(\\S+)\\s+(\\S+)\\s+([\\d\\s,]*)\\s+" +
            "(\\d{4}-\\d\\d-\\d\\d)\\s+(\\d\\d:\\d\\d)\\s+(.*)$",
    )
