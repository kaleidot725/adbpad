package jp.kaleidot725.adbpad.data.local

import dadb.AdbStream
import dadb.Dadb
import dadb.InstallResult
import dadb.SyncResult
import dadb.adbserver.AdbServer
import jp.kaleidot725.adbpad.data.model.ShellOutput
import jp.kaleidot725.adbpad.domain.model.device.DeviceState
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException
import java.io.OutputStreamWriter
import java.net.Socket
import java.nio.charset.StandardCharsets

open class AdbClient(
    private val host: String = DEFAULT_HOST,
) {
    private val port: Int
        get() =
            SettingFileCreator
                .load()
                .sdkPath.adbServerPort
                .takeIf { it > 0 } ?: DEFAULT_PORT

    open fun listDevices(): List<Pair<String, DeviceState>> {
        val output =
            Socket(host, port).use { socket ->
                sendAdbServerCommand(socket, "host:devices")
                readAdbServerString(DataInputStream(socket.getInputStream()))
            }

        return output
            .lines()
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val parts = line.split("\t")
                if (parts.size < 2) {
                    null
                } else {
                    parts[0] to parseDeviceState(parts[1].trim())
                }
            }
    }

    open fun shell(
        serial: String,
        command: String,
    ): ShellOutput =
        createDadb(serial).use { dadb ->
            val response = dadb.shell(command)
            ShellOutput(
                stdout = response.output.toByteArray(StandardCharsets.UTF_8),
                output = response.output,
                errorOutput = response.errorOutput,
                exitCode = response.exitCode,
            )
        }

    open fun execRawBytes(
        serial: String,
        destination: String,
    ): ByteArray =
        createDadb(serial).use { dadb ->
            dadb.open(destination).use { stream ->
                stream.source.readByteArray()
            }
        }

    open fun openStream(
        serial: String,
        destination: String,
    ): Pair<Dadb, AdbStream> {
        val dadb = createDadb(serial)
        return try {
            val stream = dadb.open(destination)
            dadb to stream
        } catch (e: Exception) {
            runCatching { dadb.close() }
            throw e
        }
    }

    open fun captureScreenPng(serial: String): ByteArray = execRawBytes(serial, "exec:screencap -p")

    fun push(
        serial: String,
        source: File,
        remotePath: String,
        mode: Int? = null,
    ): SyncResult =
        createDadb(serial).use { dadb ->
            if (mode != null) {
                dadb.push(source, remotePath, mode = mode)
            } else {
                dadb.push(source, remotePath)
            }
        }

    fun pull(
        serial: String,
        destination: File,
        remotePath: String,
    ): SyncResult =
        createDadb(serial).use { dadb ->
            dadb.pull(destination, remotePath)
        }

    fun install(
        serial: String,
        packageFile: File,
        reinstall: Boolean = true,
    ): InstallResult =
        createDadb(serial).use { dadb ->
            if (reinstall) {
                dadb.install(packageFile, "-r")
            } else {
                dadb.install(packageFile)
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

    private fun createDadb(serial: String): Dadb =
        AdbServer.createDadb(
            adbServerHost = host,
            adbServerPort = port,
            deviceQuery = "host:transport:$serial",
        )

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

    private fun parseDeviceState(raw: String): DeviceState =
        when (raw.lowercase()) {
            "offline" -> DeviceState.OFFLINE
            "bootloader" -> DeviceState.BOOTLOADER
            "device" -> DeviceState.DEVICE
            "host" -> DeviceState.HOST
            "recovery" -> DeviceState.RECOVERY
            "rescue" -> DeviceState.RESCUE
            "sideload" -> DeviceState.SIDELOAD
            "unauthorized" -> DeviceState.UNAUTHORIZED
            "authorizing" -> DeviceState.AUTHORIZING
            "connecting" -> DeviceState.CONNECTING
            else -> DeviceState.UNKNOWN
        }

    companion object {
        private const val DEFAULT_HOST = "localhost"
        private const val DEFAULT_PORT = 5037
    }
}
