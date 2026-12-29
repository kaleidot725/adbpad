package jp.kaleidot725.adbpad.domain.model.mirror

import jp.kaleidot725.adbpad.domain.model.device.Device

data class MirrorStream(
    val id: String,
    val deviceName: String,
    val device: Device,
    val target: MirrorStreamTarget,
    val sessionState: MirrorSessionState = MirrorSessionState.Idle,
) {
    val isClosable: Boolean
        get() = target is MirrorStreamTarget.VirtualDisplay
}
