package jp.kaleidot725.adbpad.domain.repository

import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.app.AppDataDirectory
import jp.kaleidot725.adbpad.domain.model.app.AppFileEntry
import jp.kaleidot725.adbpad.domain.model.app.AppFilePreview
import jp.kaleidot725.adbpad.domain.model.app.InstalledApp
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError

interface InstalledAppRepository {
    suspend fun getInstalledApps(device: Device): Result<List<InstalledApp>, AdbPadError>

    suspend fun installPackage(
        device: Device,
        packageFilePath: String,
    ): Result<Unit, AdbPadError>

    suspend fun uninstallInstalledApp(
        device: Device,
        app: InstalledApp,
    ): Result<Unit, AdbPadError>

    suspend fun getAppFiles(
        device: Device,
        app: InstalledApp,
        directory: AppDataDirectory,
    ): Result<List<AppFileEntry>, AdbPadError>

    suspend fun getAppFileChildren(
        device: Device,
        directory: AppFileEntry.Directory,
    ): Result<List<AppFileEntry>, AdbPadError>

    suspend fun getAppFilePreview(
        device: Device,
        entry: AppFileEntry,
    ): Result<AppFilePreview, AdbPadError>

    suspend fun saveAppFile(
        device: Device,
        entry: AppFileEntry.File,
        destinationPath: String,
    ): Result<Unit, AdbPadError>

    suspend fun overwriteAppFile(
        device: Device,
        sourcePath: String,
        destination: AppFileEntry.File,
    ): Result<Unit, AdbPadError>

    suspend fun uploadAppFile(
        device: Device,
        sourcePath: String,
        destination: AppFileEntry,
    ): Result<Unit, AdbPadError>

    suspend fun deleteAppFile(
        device: Device,
        entry: AppFileEntry,
    ): Result<Unit, AdbPadError>

    suspend fun renameAppFile(
        device: Device,
        entry: AppFileEntry,
        name: String,
    ): Result<Unit, AdbPadError>

    suspend fun createAppDirectory(
        device: Device,
        parent: AppFileEntry.Directory,
        name: String,
    ): Result<Unit, AdbPadError>
}
