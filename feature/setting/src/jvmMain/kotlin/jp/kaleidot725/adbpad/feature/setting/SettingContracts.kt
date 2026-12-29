package jp.kaleidot725.adbpad.feature.setting

import jp.kaleidot725.pulse.mvi.PulseBroadcast
import jp.kaleidot725.pulse.mvi.PulseEvent
import jp.kaleidot725.pulse.mvi.PulseUnicast

data object SettingEvent : PulseEvent

data object SettingBroadcast : PulseBroadcast

data object SettingUnicast : PulseUnicast
