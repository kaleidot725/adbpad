package jp.kaleidot725.adbpad.feature.text

import jp.kaleidot725.pulse.mvi.PulseContainer
import jp.kaleidot725.pulse.mvi.PulseViewModel

class TextCommandContainer(
    viewModels: List<PulseViewModel<*, *, *, TextCommandBroadcast, TextCommandUnicast>>,
) : PulseContainer<TextCommandBroadcast, TextCommandUnicast>(viewModels = viewModels) {
    override fun onReceived(unicast: TextCommandUnicast) {
        broadcast(TextCommandBroadcast)
    }
}
