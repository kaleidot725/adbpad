package jp.kaleidot725.adbpad.feature.devicesetting.content.devicesetting.section

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ScreenShare
import com.composables.icons.lucide.Smartphone
import jp.kaleidot725.adbpad.feature.devicesetting.content.devicesetting.DeviceSettingCategory
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.LocalAdbPadPalette

@Composable
fun DeviceCategorySidebar(
    categories: List<DeviceSettingCategory>,
    selectedCategory: DeviceSettingCategory,
    onCategorySelected: (DeviceSettingCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdbPadPalette.current
    Column(
        modifier =
            modifier
                .width(216.dp)
                .fillMaxHeight()
                .background(palette.canvasSubtle)
                .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        categories.forEach { category ->
            CategoryItem(
                category = category,
                isSelected = category == selectedCategory,
                onClick = { onCategorySelected(category) },
            )
        }
    }
}

@Composable
private fun CategoryItem(
    category: DeviceSettingCategory,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAdbPadPalette.current
    val strings = LocalAppStrings.current
    val (catLabel, catSub) =
        when (category) {
            DeviceSettingCategory.DEVICE -> strings.categoryDevice to strings.settingSidebarDeviceSub
            DeviceSettingCategory.SCRCPY -> strings.categoryScrcpy to strings.settingSidebarScrcpySub
        }
    val catIcon =
        when (category) {
            DeviceSettingCategory.DEVICE -> Lucide.Smartphone
            DeviceSettingCategory.SCRCPY -> Lucide.ScreenShare
        }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(if (isSelected) palette.canvasInset else Color.Transparent)
                .clickable(onClick = onClick)
                .padding(vertical = 8.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .width(3.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isSelected) palette.accentFg else Color.Transparent),
        )
        Icon(
            imageVector = catIcon,
            contentDescription = null,
            tint = if (isSelected) palette.accentFg else palette.fgMuted,
            modifier = Modifier.size(16.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = catLabel,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isSelected) palette.fgDefault else palette.fgMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = catSub,
                fontSize = 10.sp,
                color = palette.fgSubtle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview
@Composable
private fun DeviceCategorySidebar_Preview() {
    AdbPadTheme {
        DeviceCategorySidebar(
            categories = DeviceSettingCategory.entries,
            selectedCategory = DeviceSettingCategory.DEVICE,
            onCategorySelected = {},
        )
    }
}
