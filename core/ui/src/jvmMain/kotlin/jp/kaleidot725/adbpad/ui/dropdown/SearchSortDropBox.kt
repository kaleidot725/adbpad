package jp.kaleidot725.adbpad.ui.dropdown

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Search
import jp.kaleidot725.adbpad.domain.model.sort.SortType
import jp.kaleidot725.adbpad.ui.modifier.clickableBackground
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor

@Composable
fun SearchSortDropBox(
    selectedSortType: SortType,
    onSelectType: (SortType) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val buttonShape = RoundedCornerShape(8.dp)
    val menuShape = RoundedCornerShape(10.dp)

    Box(modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier =
                Modifier
                    .padding(4.dp)
                    .clip(buttonShape)
                    .clickableBackground(shape = buttonShape, isDarker = !UserColor.isLightTheme())
                    .clickable { expanded = true }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            Icon(
                imageVector = Lucide.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Icon(
                imageVector = Lucide.ChevronDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp),
            )
        }
    }

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
        modifier =
            Modifier
                .background(
                    color = UserColor.getDropdownBackgroundColor(),
                    shape = menuShape,
                ).border(
                    width = 1.dp,
                    color = UserColor.getGlassBorderColor(),
                    shape = menuShape,
                ),
    ) {
        SortType.entries.forEach { sortType ->
            DropdownMenuItem(
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(18.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selectedSortType == sortType) {
                                Icon(
                                    imageVector = Lucide.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }

                        Text(
                            text =
                                when (sortType) {
                                    SortType.SORT_BY_NAME_ASC -> LocalAppStrings.current.sortByNameAsc
                                    SortType.SORT_BY_NAME_DESC -> LocalAppStrings.current.sortByNameDesc
                                },
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                },
                onClick = {
                    expanded = false
                    onSelectType(sortType)
                },
            )
        }
    }
}

@Preview
@Composable
private fun SearchSortDropBox_Preview() {
    AdbPadTheme {
        SearchSortDropBox(
            selectedSortType = SortType.SORT_BY_NAME_ASC,
            onSelectType = {},
        )
    }
}
