package jp.kaleidot725.adbpad.feature.main

import jp.kaleidot725.pulse.mvi.PulseBroadcast
import jp.kaleidot725.pulse.mvi.PulseUnicast

sealed interface MainBroadcast : PulseBroadcast {
    data object Refresh : MainBroadcast
}

sealed interface MainUnicast : PulseUnicast {
    data object Refresh : MainUnicast
}
