package jp.kaleidot725.adbpad.feature.setting

import jp.kaleidot725.pulse.mvi.PulseContainer
import jp.kaleidot725.pulse.mvi.PulseViewModel

class SettingContainer(
    viewModels: List<PulseViewModel<*, *, *, SettingBroadcast, SettingUnicast>>,
) : PulseContainer<SettingBroadcast, SettingUnicast>(viewModels = viewModels) {
    override fun onReceived(unicast: SettingUnicast) {
        broadcast(SettingBroadcast)
    }
}
