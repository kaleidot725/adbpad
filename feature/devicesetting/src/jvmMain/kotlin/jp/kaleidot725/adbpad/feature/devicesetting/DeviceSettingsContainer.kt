package jp.kaleidot725.adbpad.feature.devicesetting

import jp.kaleidot725.pulse.mvi.PulseContainer
import jp.kaleidot725.pulse.mvi.PulseViewModel

class DeviceSettingsContainer(
    viewModels: List<PulseViewModel<*, *, *, DeviceSettingsBroadcast, DeviceSettingsUnicast>>,
) : PulseContainer<DeviceSettingsBroadcast, DeviceSettingsUnicast>(viewModels = viewModels) {
    override fun onReceived(unicast: DeviceSettingsUnicast) {
        broadcast(DeviceSettingsBroadcast)
    }
}
