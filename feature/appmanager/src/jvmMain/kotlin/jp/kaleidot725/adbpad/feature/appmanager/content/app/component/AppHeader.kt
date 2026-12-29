package jp.kaleidot725.adbpad.feature.appmanager.content.app.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.PackagePlus
import com.composables.icons.lucide.RefreshCw
import jp.kaleidot725.adbpad.domain.model.sort.SortType
import jp.kaleidot725.adbpad.ui.dropdown.SearchSortDropBox
import jp.kaleidot725.adbpad.ui.indicator.RunningIndicator
import jp.kaleidot725.adbpad.ui.modifier.clickableBackground
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.textfield.DefaultTextField
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme

@Composable
fun AppHeader(
    searchText: String,
    sortType: SortType,
    isLoading: Boolean,
    isInstalling: Boolean,
    canInstall: Boolean,
    onUpdateSortType: (SortType) -> Unit,
    onUpdateSearchText: (String) -> Unit,
    onRefresh: () -> Unit,
    onInstall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SearchSortDropBox(
            selectedSortType = sortType,
            onSelectType = onUpdateSortType,
        )

        DefaultTextField(
            initialText = searchText,
            onUpdateText = onUpdateSearchText,
            placeHolder = LocalAppStrings.current.search,
            modifier = Modifier.weight(1f),
        )

        Box(
            modifier =
                Modifier
                    .padding(vertical = 4.dp, horizontal = 4.dp)
                    .size(32.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .clickableBackground(isDarker = MaterialTheme.colorScheme.surface.luminance() <= 0.5)
                    .clickable(enabled = !isLoading) { onRefresh() },
            contentAlignment = Alignment.Center,
        ) {
            if (isLoading) {
                RunningIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            } else {
                Icon(
                    imageVector = Lucide.RefreshCw,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Box(
            modifier =
                Modifier
                    .padding(vertical = 4.dp, horizontal = 4.dp)
                    .size(32.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .clickableBackground(isDarker = MaterialTheme.colorScheme.surface.luminance() <= 0.5)
                    .clickable(enabled = canInstall && !isInstalling) { onInstall() },
            contentAlignment = Alignment.Center,
        ) {
            if (isInstalling) {
                RunningIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            } else {
                Icon(
                    imageVector = Lucide.PackagePlus,
                    contentDescription = LocalAppStrings.current.installApp,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Preview
@Composable
private fun AppHeader_Preview() {
    AdbPadTheme {
        AppHeader(
            searchText = "",
            sortType = SortType.SORT_BY_NAME_ASC,
            isLoading = false,
            isInstalling = false,
            canInstall = true,
            onUpdateSortType = {},
            onUpdateSearchText = {},
            onRefresh = {},
            onInstall = {},
        )
    }
}
