package jp.kaleidot725.adbpad.domain.repository

import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.scrcpy.ScrcpyNewDisplayProfile

interface ScrcpyProcessRepository {
    suspend fun launchScrcpy(device: Device): Result<Unit, AdbPadError>

    suspend fun launchScrcpyNewDisplay(
        device: Device,
        profile: ScrcpyNewDisplayProfile,
    ): Result<Unit, AdbPadError>

    fun terminateAllProcesses()
}
