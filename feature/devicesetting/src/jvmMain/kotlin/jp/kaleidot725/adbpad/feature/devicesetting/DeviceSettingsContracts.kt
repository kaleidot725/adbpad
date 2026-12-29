package jp.kaleidot725.adbpad.feature.devicesetting

import jp.kaleidot725.pulse.mvi.PulseBroadcast
import jp.kaleidot725.pulse.mvi.PulseEvent
import jp.kaleidot725.pulse.mvi.PulseUnicast

data object DeviceSettingsEvent : PulseEvent

data object DeviceSettingsBroadcast : PulseBroadcast

data object DeviceSettingsUnicast : PulseUnicast
