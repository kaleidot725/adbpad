package jp.kaleidot725.adbpad.feature.appmanager.content.app.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings

@Composable
fun AppListEmptyState(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun AppListEmptyState_Preview() {
    AppListEmptyState(
        text = LocalAppStrings.current.notFoundApp,
        modifier = Modifier.width(240.dp).padding(16.dp),
    )
}
