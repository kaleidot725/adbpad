package jp.kaleidot725.adbpad.feature.main.content.top

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.feature.main.content.top.section.TopSection
import jp.kaleidot725.pulse.mvi.PulseContent

@Composable
fun TopContent(
    viewModel: TopViewModel,
    onOpenDeviceSettings: (Device) -> Unit,
    onToggleNavigationRail: () -> Unit,
    onTopStateSync: ((TopState, (TopAction) -> Unit) -> Unit)? = null,
) {
    PulseContent(viewModel = viewModel) { state, onAction ->
        if (onTopStateSync != null) {
            SideEffect {
                onTopStateSync(state, onAction)
            }
        } else {
            TopSection(
                topState = state,
                onTopAction = onAction,
                onOpenDeviceSettings = onOpenDeviceSettings,
                onToggleNavigationRail = onToggleNavigationRail,
            )
        }
    }
}
