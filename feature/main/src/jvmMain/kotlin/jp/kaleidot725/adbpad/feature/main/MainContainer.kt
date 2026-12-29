package jp.kaleidot725.adbpad.feature.main

import jp.kaleidot725.pulse.mvi.PulseContainer
import jp.kaleidot725.pulse.mvi.PulseViewModel

class MainContainer(
    viewModels: List<PulseViewModel<*, *, *, MainBroadcast, MainUnicast>>,
) : PulseContainer<MainBroadcast, MainUnicast>(viewModels = viewModels) {
    override fun onReceived(unicast: MainUnicast) {
        when (unicast) {
            MainUnicast.Refresh -> broadcast(MainBroadcast.Refresh)
        }
    }
}
