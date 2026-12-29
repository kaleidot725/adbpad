package jp.kaleidot725.adbpad.data.repository

import jp.kaleidot725.adbpad.data.local.AdbClient
import jp.kaleidot725.adbpad.data.local.NormalCommandShellMapper
import jp.kaleidot725.adbpad.domain.model.command.DeviceControlCommand
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.repository.DeviceControlCommandRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DefaultDeviceControlCommandRepository(
    private val adbClient: AdbClient,
) : DeviceControlCommandRepository {
    override suspend fun sendCommand(
        device: Device,
        command: DeviceControlCommand,
        onStart: suspend () -> Unit,
        onComplete: suspend () -> Unit,
        onFailed: suspend () -> Unit,
    ) {
        withContext(Dispatchers.IO) {
            try {
                onStart()
                NormalCommandShellMapper.toShellCommands(command).forEach { shellCommand ->
                    val result = adbClient.shell(device.serial, shellCommand)
                    if (result.exitCode != 0) {
                        onFailed()
                        return@withContext
                    }
                }
                onComplete()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                onFailed()
            }
        }
    }
}
