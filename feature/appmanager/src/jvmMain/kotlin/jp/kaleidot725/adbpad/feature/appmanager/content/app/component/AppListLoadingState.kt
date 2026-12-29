package jp.kaleidot725.adbpad.feature.appmanager.content.app.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.ui.indicator.RunningIndicator
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings

@Composable
fun AppListLoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RunningIndicator(color = MaterialTheme.colorScheme.primary)
        Text(
            text = LocalAppStrings.current.loadingAppList,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview
@Composable
private fun AppListLoadingState_Preview() {
    AppListLoadingState(modifier = Modifier.width(240.dp).padding(16.dp))
}
