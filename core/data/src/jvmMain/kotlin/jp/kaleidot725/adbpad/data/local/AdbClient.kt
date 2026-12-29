package jp.kaleidot725.adbpad.data.local

import com.malinskiy.adam.AndroidDebugBridgeClientFactory
import com.malinskiy.adam.request.Feature
import com.malinskiy.adam.request.device.FetchDeviceFeaturesRequest
import com.malinskiy.adam.request.device.ListDevicesRequest
import com.malinskiy.adam.request.pkg.StreamingPackageInstallRequest
import com.malinskiy.adam.request.shell.v1.ShellCommandRequest
import com.malinskiy.adam.request.sync.PullRequest
import com.malinskiy.adam.request.sync.PushRequest
import jp.kaleidot725.adbpad.data.model.ShellOutput
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import kotlinx.coroutines.runBlocking
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException
import java.io.OutputStreamWriter
import java.net.Socket
import java.nio.charset.StandardCharsets
import com.malinskiy.adam.request.device.DeviceState as AdamDeviceState
import com.malinskiy.adam.request.shell.v2.ShellCommandRequest as ShellV2CommandRequest

sealed interface AdbSyncResult {
    data object Success : AdbSyncResult

    data class Failure(
        val reason: String,
    ) : AdbSyncResult
}

sealed interface AdbInstallResult {
    data object Success : AdbInstallResult

    data class Failure(
        val reason: String,
    ) : AdbInstallResult
}

open class AdbClient(
    private val host: String = DEFAULT_HOST,
) {
    private val port: Int
        get() =
            SettingFileCreator
                .load()
                .sdkPath.adbServerPort
                .takeIf { it > 0 } ?: DEFAULT_PORT

    private fun createAdamClient() =
        AndroidDebugBridgeClientFactory()
            .apply {
                port = this@AdbClient.port
            }.build()

    open fun listDevices(): List<Pair<String, DeviceState>> =
        runBlocking {
            val client = createAdamClient()
            client.execute(ListDevicesRequest()).map { raw ->
                raw.serial to raw.state.toDeviceState()
            }
        }

    open fun shell(
        serial: String,
        command: String,
    ): ShellOutput =
        runBlocking {
            val client = createAdamClient()
            val features = runCatching { client.execute(FetchDeviceFeaturesRequest(serial), serial) }.getOrDefault(emptyList())
            if (features.contains(Feature.SHELL_V2)) {
                val response = client.execute(ShellV2CommandRequest(command), serial)
                ShellOutput(
                    stdout = response.stdout,
                    output = response.output,
                    errorOutput = response.errorOutput,
                    exitCode = response.exitCode,
                )
            } else {
                val response = client.execute(ShellCommandRequest(command), serial)
                ShellOutput(
                    stdout = response.output.toByteArray(StandardCharsets.UTF_8),
                    output = response.output,
                    errorOutput = "",
                    exitCode = response.exitCode,
                )
            }
        }

    open fun execRawBytes(
        serial: String,
        destination: String,
    ): ByteArray =
        Socket(host, port).use { socket ->
            sendAdbServerCommand(socket, "host:transport:$serial")
            sendAdbServerCommand(socket, destination)
            val buffer = ByteArrayOutputStream()
            socket.getInputStream().copyTo(buffer)
            buffer.toByteArray()
        }

    open fun captureScreenPng(serial: String): ByteArray = execRawBytes(serial, "exec:screencap -p")

    fun push(
        serial: String,
        source: File,
        remotePath: String,
        mode: Int? = null,
    ): AdbSyncResult =
        runBlocking {
            try {
                val client = createAdamClient()
                val features = client.execute(FetchDeviceFeaturesRequest(serial), serial)
                val request =
                    if (mode != null) {
                        PushRequest(source, remotePath, features, mode = String.format("%04o", mode))
                    } else {
                        PushRequest(source, remotePath, features)
                    }
                val isPushed = client.execute(request, serial)
                if (isPushed) {
                    AdbSyncResult.Success
                } else {
                    AdbSyncResult.Failure("Push failed")
                }
            } catch (e: Exception) {
                AdbSyncResult.Failure(e.message ?: "Push failed")
            }
        }

    fun pull(
        serial: String,
        destination: File,
        remotePath: String,
    ): AdbSyncResult =
        runBlocking {
            try {
                val client = createAdamClient()
                val features = client.execute(FetchDeviceFeaturesRequest(serial), serial)
                val isPulled = client.execute(PullRequest(remotePath, destination, features), serial)
                if (isPulled) {
                    AdbSyncResult.Success
                } else {
                    AdbSyncResult.Failure("Pull failed")
                }
            } catch (e: Exception) {
                AdbSyncResult.Failure(e.message ?: "Pull failed")
            }
        }

    fun install(
        serial: String,
        packageFile: File,
        reinstall: Boolean = true,
    ): AdbInstallResult =
        runBlocking {
            try {
                val client = createAdamClient()
                val features = client.execute(FetchDeviceFeaturesRequest(serial), serial)
                val result =
                    client.execute(
                        StreamingPackageInstallRequest(
                            pkg = packageFile,
                            supportedFeatures = features,
                            reinstall = reinstall,
                        ),
                        serial,
                    )
                if (result.success) {
                    AdbInstallResult.Success
                } else {
                    AdbInstallResult.Failure(result.output.ifBlank { "Install failed" })
                }
            } catch (e: Exception) {
                AdbInstallResult.Failure(e.message ?: "Install failed")
            }
        }

    open fun startServer(
        adbBinaryPath: String,
        serverPort: Int,
    ): Boolean = runAdbProcess(adbBinaryPath, serverPort, "start-server")

    open fun stopServer(
        adbBinaryPath: String,
        serverPort: Int,
    ): Boolean = runAdbProcess(adbBinaryPath, serverPort, "kill-server")

    private fun runAdbProcess(
        adbBinaryPath: String,
        serverPort: Int,
        subCommand: String,
    ): Boolean {
        val executable = BinaryPathResolver.resolveAdbPath(adbBinaryPath)
        val command =
            buildList {
                add(executable)
                if (serverPort > 0) {
                    add("-P")
                    add(serverPort.toString())
                }
                add(subCommand)
            }
        val process =
            ProcessBuilder(command)
                .redirectErrorStream(true)
                .start()
        return process.waitFor() == 0
    }

    private fun sendAdbServerCommand(
        socket: Socket,
        command: String,
    ) {
        val inputStream = DataInputStream(socket.getInputStream())
        val outputStream = DataOutputStream(socket.getOutputStream())
        val payloadBytes = command.toByteArray(StandardCharsets.UTF_8)
        OutputStreamWriter(outputStream, StandardCharsets.UTF_8).apply {
            write(String.format("%04x", payloadBytes.size))
            write(command)
            flush()
        }
        val status = readFixedString(inputStream, 4)
        if (status != "OKAY") {
            val error = readAdbServerString(inputStream)
            throw IOException("ADB server command failed ($command): $error")
        }
    }

    private fun readAdbServerString(inputStream: DataInputStream): String {
        val lengthHex = readFixedString(inputStream, 4)
        val length = lengthHex.toInt(16)
        return readFixedString(inputStream, length)
    }

    private fun readFixedString(
        inputStream: DataInputStream,
        length: Int,
    ): String {
        val buffer = ByteArray(length)
        inputStream.readFully(buffer)
        return String(buffer, StandardCharsets.UTF_8)
    }

    private fun AdamDeviceState.toDeviceState(): DeviceState =
        when (this) {
            AdamDeviceState.OFFLINE -> DeviceState.OFFLINE
            AdamDeviceState.BOOTLOADER -> DeviceState.BOOTLOADER
            AdamDeviceState.DEVICE -> DeviceState.DEVICE
            AdamDeviceState.HOST -> DeviceState.HOST
            AdamDeviceState.RECOVERY -> DeviceState.RECOVERY
            AdamDeviceState.RESCUE -> DeviceState.RESCUE
            AdamDeviceState.SIDELOAD -> DeviceState.SIDELOAD
            AdamDeviceState.UNAUTHORIZED -> DeviceState.UNAUTHORIZED
            AdamDeviceState.AUTHORIZING -> DeviceState.AUTHORIZING
            AdamDeviceState.CONNECTING -> DeviceState.CONNECTING
            AdamDeviceState.UNKNOWN -> DeviceState.UNKNOWN
        }

    companion object {
        private const val DEFAULT_HOST = "localhost"
        private const val DEFAULT_PORT = 5037
    }
}
