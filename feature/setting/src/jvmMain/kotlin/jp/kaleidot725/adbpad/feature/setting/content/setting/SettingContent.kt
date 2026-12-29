package jp.kaleidot725.adbpad.feature.setting.content.setting

import androidx.compose.runtime.Composable
import jp.kaleidot725.adbpad.feature.setting.content.setting.section.SettingSection
import jp.kaleidot725.pulse.mvi.PulseContent

@Composable
fun SettingContent(
    viewModel: SettingViewModel,
    onDismiss: () -> Unit,
) {
    PulseContent(
        viewModel = viewModel,
        onEvent = { onDismiss() },
    ) { state, onAction ->
        SettingSection(
            state = state,
            onAction = onAction,
        )
    }
}
