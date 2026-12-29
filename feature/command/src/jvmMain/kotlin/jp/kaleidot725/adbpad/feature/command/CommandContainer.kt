package jp.kaleidot725.adbpad.feature.command

import jp.kaleidot725.pulse.mvi.PulseContainer
import jp.kaleidot725.pulse.mvi.PulseViewModel

class CommandContainer(
    viewModels: List<PulseViewModel<*, *, *, CommandBroadcast, CommandUnicast>>,
) : PulseContainer<CommandBroadcast, CommandUnicast>(viewModels = viewModels) {
    override fun onReceived(unicast: CommandUnicast) {
        broadcast(CommandBroadcast)
    }
}
