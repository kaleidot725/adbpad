package jp.kaleidot725.adbpad.data.repository

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.getOr
import jp.kaleidot725.adbpad.data.local.BinaryPathResolver
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.device.DeviceSettings
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.scrcpy.ScrcpyNewDisplayProfile
import jp.kaleidot725.adbpad.domain.model.setting.ScrcpySettings
import jp.kaleidot725.adbpad.domain.model.setting.SdkPath
import jp.kaleidot725.adbpad.domain.repository.DeviceSettingsRepository
import jp.kaleidot725.adbpad.domain.repository.ScrcpyProcessRepository
import jp.kaleidot725.adbpad.domain.repository.SettingRepository
import jp.kaleidot725.scrcpykt.ScrcpyClient
import jp.kaleidot725.scrcpykt.ScrcpyProcess
import jp.kaleidot725.scrcpykt.ScrcpyResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

class DefaultScrcpyProcessRepository(
    private val settingRepository: SettingRepository,
    private val deviceSettingsRepository: DeviceSettingsRepository,
) : ScrcpyProcessRepository {
    private val mirrorProcesses = ConcurrentHashMap<String, ScrcpyProcess>()
    private val newDisplayProcesses = ConcurrentHashMap<String, ScrcpyProcess>()

    override suspend fun launchScrcpy(device: Device): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            mirrorProcesses.remove(device.serial)?.terminate()

            val scrcpySettings = settingRepository.getScrcpySettings().getOr(ScrcpySettings())
            val adbSettings = settingRepository.getSdkPath().getOr(SdkPath())
            val deviceSettings =
                deviceSettingsRepository
                    .getDeviceSettings(device)
                    .getOr(DeviceSettings(deviceId = device.serial))
            val scrcpyOptions = deviceSettings.scrcpyOptions
            val displayName = deviceSettings.customName ?: device.name

            val scrcpyPath = BinaryPathResolver.resolveScrcpyPath(scrcpySettings.binaryPath)
            val adbPath = BinaryPathResolver.resolveAdbPath(adbSettings.adbDirectory)
            val client = ScrcpyClient.create(binaryPath = scrcpyPath, adbPath = adbPath)
            val result =
                client.mirror {
                    connection {
                        serial(device.serial)
                    }
                    video {
                        scrcpyOptions.maxSize?.let { maxSize(it) }
                        scrcpyOptions.videoBitRate?.let { bitRate(it) }
                        scrcpyOptions.maxFps?.let { maxFps(it) }
                        scrcpyOptions.videoCodec?.let { codec(it) }
                        scrcpyOptions.videoSource?.let { source(it) }
                        if (scrcpyOptions.noVideo) disableVideo()
                    }
                    audio {
                        if (scrcpyOptions.noAudio) {
                            disableAudio()
                        } else {
                            scrcpyOptions.audioBitRate?.let { bitRate(it) }
                            scrcpyOptions.audioCodec?.let { codec(it) }
                            scrcpyOptions.audioSource?.let { source(it) }
                            scrcpyOptions.audioBuffer?.let { buffer(it) }
                        }
                    }
                    display {
                        val title = scrcpyOptions.windowTitle ?: "$displayName - ${device.serial}"
                        windowTitle(title)
                        scrcpyOptions.displayId?.let { displayId(it) }
                        scrcpyOptions.windowX?.let { x ->
                            scrcpyOptions.windowY?.let { y -> windowPosition(x, y) }
                        }
                        scrcpyOptions.windowWidth?.let { width ->
                            scrcpyOptions.windowHeight?.let { height -> windowSize(width, height) }
                        }
                        if (scrcpyOptions.alwaysOnTop) alwaysOnTop()
                        if (scrcpyOptions.fullscreen) fullscreen()
                    }
                    control {
                        if (scrcpyOptions.stayAwake) stayAwake()
                        if (scrcpyOptions.turnScreenOff) turnScreenOff()
                        if (scrcpyOptions.powerOffOnClose) powerOffOnClose()
                        if (scrcpyOptions.showTouches) showTouches()
                        if (scrcpyOptions.disableScreensaver) disableScreensaver()
                    }
                }

            when (result) {
                is ScrcpyResult.Success -> {
                    mirrorProcesses[device.serial] = result.process
                    Ok(Unit)
                }

                is ScrcpyResult.Error -> Err(AdbPadError.Unknown("Failed to launch scrcpy"))
            }
        }

    override suspend fun launchScrcpyNewDisplay(
        device: Device,
        profile: ScrcpyNewDisplayProfile,
    ): Result<Unit, AdbPadError> =
        withContext(Dispatchers.IO) {
            val scrcpySettings = settingRepository.getScrcpySettings().getOr(ScrcpySettings())
            val adbSettings = settingRepository.getSdkPath().getOr(SdkPath())
            val scrcpyPath = BinaryPathResolver.resolveScrcpyPath(scrcpySettings.binaryPath)
            val adbPath = BinaryPathResolver.resolveAdbPath(adbSettings.adbDirectory)

            val key = "${device.serial}:${profile.id}"
            newDisplayProcesses.remove(key)?.terminate()

            val options = profile.options
            val client = ScrcpyClient.create(binaryPath = scrcpyPath, adbPath = adbPath)
            val defaultTitle = "${profile.displayName} - Virtual Display"
            val result =
                client.mirror {
                    connection {
                        serial(device.serial)
                    }
                    display {
                        windowTitle(options.windowTitle ?: defaultTitle)
                        newDisplay(profile.width, profile.height)
                        options.displayId?.let { displayId(it) }
                        options.windowX?.let { x ->
                            options.windowY?.let { y -> windowPosition(x, y) }
                        }
                        options.windowWidth?.let { width ->
                            options.windowHeight?.let { height -> windowSize(width, height) }
                        }
                        if (options.alwaysOnTop) alwaysOnTop()
                        if (options.fullscreen) fullscreen()
                    }
                    video {
                        options.maxSize?.let { maxSize(it) }
                        options.videoBitRate?.let { bitRate(it) }
                        options.maxFps?.let { maxFps(it) }
                        options.videoCodec?.let { codec(it) }
                        options.videoSource?.let { source(it) }
                        if (options.noVideo) disableVideo()
                    }
                    audio {
                        if (options.noAudio) {
                            disableAudio()
                        } else {
                            options.audioBitRate?.let { bitRate(it) }
                            options.audioCodec?.let { codec(it) }
                            options.audioSource?.let { source(it) }
                            options.audioBuffer?.let { buffer(it) }
                        }
                    }
                    control {
                        if (options.stayAwake) stayAwake()
                        if (options.turnScreenOff) turnScreenOff()
                        if (options.powerOffOnClose) powerOffOnClose()
                        if (options.showTouches) showTouches()
                        if (options.disableScreensaver) disableScreensaver()
                    }
                }

            when (result) {
                is ScrcpyResult.Success -> {
                    newDisplayProcesses[key] = result.process
                    Ok(Unit)
                }

                is ScrcpyResult.Error -> Err(AdbPadError.Unknown("Failed to launch scrcpy new display"))
            }
        }

    override fun terminateAllProcesses() {
        mirrorProcesses.values.forEach { runCatching { it.terminate() } }
        mirrorProcesses.clear()
        newDisplayProcesses.values.forEach { runCatching { it.terminate() } }
        newDisplayProcesses.clear()
    }
}
