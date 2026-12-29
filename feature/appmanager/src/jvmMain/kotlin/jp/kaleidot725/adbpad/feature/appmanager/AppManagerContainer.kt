package jp.kaleidot725.adbpad.feature.appmanager

import jp.kaleidot725.pulse.mvi.PulseContainer
import jp.kaleidot725.pulse.mvi.PulseViewModel

class AppManagerContainer(
    viewModels: List<PulseViewModel<*, *, *, AppManagerBroadcast, AppManagerUnicast>>,
) : PulseContainer<AppManagerBroadcast, AppManagerUnicast>(viewModels = viewModels) {
    override fun onReceived(unicast: AppManagerUnicast) {
        broadcast(AppManagerBroadcast)
    }
}
