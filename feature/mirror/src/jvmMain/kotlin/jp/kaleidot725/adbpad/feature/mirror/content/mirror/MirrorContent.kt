package jp.kaleidot725.adbpad.feature.mirror.content.mirror

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.feature.mirror.content.mirror.section.MirrorSection
import jp.kaleidot725.pulse.mvi.PulseContent

@Composable
fun MirrorContent(
    viewModel: MirrorViewModel,
    onClose: () -> Unit,
    paneWidth: Dp = 380.dp,
    onResizeDelta: (Dp) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    PulseContent(viewModel = viewModel) { state, onAction ->
        MirrorSection(
            state = state,
            onAction = onAction,
            onClose = onClose,
            paneWidth = paneWidth,
            onResizeDelta = onResizeDelta,
            modifier = modifier,
        )
    }
}
