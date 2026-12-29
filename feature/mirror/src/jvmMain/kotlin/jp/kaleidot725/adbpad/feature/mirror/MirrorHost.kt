package jp.kaleidot725.adbpad.feature.mirror

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.feature.mirror.content.mirror.MirrorContent
import jp.kaleidot725.adbpad.feature.mirror.content.mirror.MirrorViewModel
import jp.kaleidot725.pulse.mvi.PulseHost
import jp.kaleidot725.pulse.navigation.rememberPulseContainer
import jp.kaleidot725.pulse.navigation.rememberPulseViewModel
import org.koin.core.context.GlobalContext
import org.koin.core.parameter.parametersOf

@Composable
fun MirrorHost(
    onClose: () -> Unit,
    paneWidth: Dp = 380.dp,
    onResizeDelta: (Dp) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val koin = GlobalContext.get()
    val viewModel = rememberPulseViewModel { koin.get<MirrorViewModel>() }
    val container =
        rememberPulseContainer {
            koin.get<MirrorContainer> { parametersOf(listOf(viewModel)) }
        }

    PulseHost(container = container) { _, _ ->
        MirrorContent(
            viewModel = viewModel,
            onClose = onClose,
            paneWidth = paneWidth,
            onResizeDelta = onResizeDelta,
            modifier = modifier,
        )
    }
}
