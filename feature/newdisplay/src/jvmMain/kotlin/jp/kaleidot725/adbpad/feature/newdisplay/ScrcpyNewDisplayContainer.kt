package jp.kaleidot725.adbpad.feature.newdisplay

import jp.kaleidot725.pulse.mvi.PulseContainer
import jp.kaleidot725.pulse.mvi.PulseViewModel

class ScrcpyNewDisplayContainer(
    viewModels: List<PulseViewModel<*, *, *, ScrcpyNewDisplayBroadcast, ScrcpyNewDisplayUnicast>>,
) : PulseContainer<ScrcpyNewDisplayBroadcast, ScrcpyNewDisplayUnicast>(viewModels = viewModels) {
    override fun onReceived(unicast: ScrcpyNewDisplayUnicast) {
        broadcast(ScrcpyNewDisplayBroadcast)
    }
}
