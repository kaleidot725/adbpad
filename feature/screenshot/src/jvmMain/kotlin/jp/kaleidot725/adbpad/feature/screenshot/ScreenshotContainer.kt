package jp.kaleidot725.adbpad.feature.screenshot

import jp.kaleidot725.pulse.mvi.PulseContainer
import jp.kaleidot725.pulse.mvi.PulseViewModel

class ScreenshotContainer(
    viewModels: List<PulseViewModel<*, *, *, ScreenshotBroadcast, ScreenshotUnicast>>,
) : PulseContainer<ScreenshotBroadcast, ScreenshotUnicast>(viewModels = viewModels) {
    override fun onReceived(unicast: ScreenshotUnicast) {
        broadcast(ScreenshotBroadcast)
    }
}
