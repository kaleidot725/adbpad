package jp.kaleidot725.adbpad.ui.rail

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.TooltipArea
import androidx.compose.foundation.TooltipPlacement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Power
import jp.kaleidot725.adbpad.ui.modifier.clickableBackground
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.UserColor

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NavigationRailItem(
    label: String,
    icon: ImageVector,
    contentDescription: String?,
    isSelected: Boolean,
    isCollapsed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val itemShape = RoundedCornerShape(10.dp)
    val contentColor by animateColorAsState(
        if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
    )

    val content =
        @Composable {
            Box(
                modifier
                    .fillMaxWidth()
                    .heightIn(min = 40.dp)
                    .clip(itemShape)
                    .clickableBackground(isSelected = isSelected, shape = itemShape)
                    .clickable(onClick = onClick)
                    .padding(horizontal = if (isCollapsed) 8.dp else 12.dp, vertical = 9.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (isCollapsed) Arrangement.Center else Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = contentDescription,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp),
                    )
                    if (!isCollapsed) {
                        Text(
                            text = label,
                            style =
                                if (isSelected) {
                                    MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                                } else {
                                    MaterialTheme.typography.bodySmall
                                },
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

    if (isCollapsed) {
        TooltipArea(
            delayMillis = 300,
            tooltip = {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = UserColor.getDropdownBackgroundColor(),
                    border = BorderStroke(1.dp, UserColor.getGlassBorderColor()),
                    shadowElevation = 6.dp,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 5.dp, horizontal = 10.dp),
                    )
                }
            },
            tooltipPlacement =
                TooltipPlacement.ComponentRect(
                    anchor = Alignment.CenterEnd,
                    alignment = Alignment.CenterEnd,
                    offset = DpOffset(6.dp, 0.dp),
                ),
        ) {
            content()
        }
    } else {
        content()
    }
}

@Preview
@Composable
private fun NavigationRailItem_Preview() {
    AdbPadTheme {
        NavigationRailItem(
            label = "Power",
            icon = Lucide.Power,
            contentDescription = null,
            isSelected = true,
            isCollapsed = false,
            onClick = {},
        )
    }
}
