package jp.kaleidot725.adbpad.domain.model.mirror

import jp.kaleidot725.adbpad.domain.model.scrcpy.ScrcpyNewDisplayProfile

sealed interface MirrorStreamTarget {
    data object DeviceDisplay : MirrorStreamTarget

    data class VirtualDisplay(
        val profile: ScrcpyNewDisplayProfile,
    ) : MirrorStreamTarget
}
