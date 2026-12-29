package jp.kaleidot725.adbpad.ui.dropdown

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.Lucide
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.LocalAdbPadPalette

@Composable
fun <T> CompactDropDown(
    items: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable (T) -> Unit)? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    val palette = LocalAdbPadPalette.current
    val shape = RoundedCornerShape(6.dp)

    Box(modifier = modifier) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .clip(shape)
                    .background(palette.canvasSubtle)
                    .border(
                        width = 1.dp,
                        color = if (expanded) palette.accentFg else palette.borderDefault,
                        shape = shape,
                    ).clickable { expanded = true }
                    .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (leading != null) {
                leading(selected)
            }
            Text(
                text = labelOf(selected),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = palette.fgDefault,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Lucide.ChevronDown,
                contentDescription = null,
                tint = palette.fgMuted,
                modifier = Modifier.size(13.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier =
                Modifier
                    .widthIn(min = 180.dp)
                    .background(palette.canvasDefault, shape)
                    .border(1.dp, palette.borderDefault, shape),
        ) {
            items.forEach { item ->
                val isSelected = item == selected
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(modifier = Modifier.size(14.dp), contentAlignment = Alignment.Center) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Lucide.Check,
                                        contentDescription = null,
                                        tint = palette.accentFg,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                            if (leading != null) {
                                leading(item)
                            }
                            Text(
                                text = labelOf(item),
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) palette.accentFg else palette.fgDefault,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(item)
                    },
                )
            }
        }
    }
}

@Preview
@Composable
private fun CompactDropDown_Preview() {
    AdbPadTheme {
        CompactDropDown(
            items = listOf("80%", "90%", "100%", "110%"),
            selected = "100%",
            labelOf = { it },
            onSelect = {},
            modifier = Modifier.widthIn(max = 200.dp),
        )
    }
}
