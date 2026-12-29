package jp.kaleidot725.adbpad.feature.mirror

import jp.kaleidot725.pulse.mvi.PulseBroadcast
import jp.kaleidot725.pulse.mvi.PulseUnicast

sealed class MirrorBroadcast : PulseBroadcast

sealed class MirrorUnicast : PulseUnicast
