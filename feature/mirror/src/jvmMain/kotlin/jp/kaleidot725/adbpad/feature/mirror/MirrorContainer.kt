package jp.kaleidot725.adbpad.feature.mirror

import jp.kaleidot725.pulse.mvi.PulseContainer
import jp.kaleidot725.pulse.mvi.PulseViewModel

class MirrorContainer(
    viewModels: List<PulseViewModel<*, *, *, MirrorBroadcast, MirrorUnicast>>,
) : PulseContainer<MirrorBroadcast, MirrorUnicast>(viewModels = viewModels)
