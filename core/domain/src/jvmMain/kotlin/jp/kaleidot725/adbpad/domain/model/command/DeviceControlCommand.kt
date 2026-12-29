package jp.kaleidot725.adbpad.domain.model.command

sealed interface DeviceControlCommand {
    data object Power : DeviceControlCommand

    data object VolumeUp : DeviceControlCommand

    data object VolumeDown : DeviceControlCommand

    data object VolumeMute : DeviceControlCommand

    data object Back : DeviceControlCommand

    data object Home : DeviceControlCommand

    data object Recents : DeviceControlCommand
}
