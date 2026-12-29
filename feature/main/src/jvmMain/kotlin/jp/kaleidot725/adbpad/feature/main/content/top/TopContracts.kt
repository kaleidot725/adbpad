package jp.kaleidot725.adbpad.feature.main.content.top

import jp.kaleidot725.adbpad.domain.model.command.DeviceControlCommand
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.pulse.mvi.PulseAction
import jp.kaleidot725.pulse.mvi.PulseEvent
import jp.kaleidot725.pulse.mvi.PulseState

data class TopState(
    val devices: List<Device> = emptyList(),
    val selectedDevice: Device? = null,
) : PulseState

sealed class TopAction : PulseAction {
    data class SelectDevice(
        val device: Device,
    ) : TopAction()

    data class ExecuteCommand(
        val command: DeviceControlCommand,
    ) : TopAction()

    data object LaunchScrcpy : TopAction()

    data object Refresh : TopAction()
}

data object TopEvent : PulseEvent
