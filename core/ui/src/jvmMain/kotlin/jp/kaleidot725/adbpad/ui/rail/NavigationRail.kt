package jp.kaleidot725.adbpad.ui.rail

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Camera
import com.composables.icons.lucide.ChevronsRight
import com.composables.icons.lucide.File
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.MonitorSmartphone
import com.composables.icons.lucide.Package
import com.composables.icons.lucide.Settings
import jp.kaleidot725.adbpad.domain.model.MainCategory
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme

@Composable
fun NavigationRail(
    category: MainCategory,
    isCollapsed: Boolean,
    onSelectCategory: (MainCategory) -> Unit,
    onOpenSetting: () -> Unit,
    expandedWidth: Dp = 208.dp,
    overrideWidth: Dp? = null,
) {
    val targetWidth = overrideWidth ?: if (isCollapsed) 44.dp else expandedWidth
    val animatedWidth by animateDpAsState(targetWidth)
    val width = if (overrideWidth != null) overrideWidth else animatedWidth

    Column(
        modifier =
            Modifier
                .fillMaxHeight()
                .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 10.dp)
                .width(width),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        NavigationRailItem(
            label = LocalAppStrings.current.tooltipCommand,
            icon = Lucide.ChevronsRight,
            contentDescription = null,
            isSelected = category == MainCategory.Command,
            isCollapsed = isCollapsed,
            onClick = { onSelectCategory(MainCategory.Command) },
        )

        NavigationRailItem(
            label = LocalAppStrings.current.tooltipText,
            icon = Lucide.File,
            contentDescription = null,
            isSelected = category == MainCategory.Text,
            isCollapsed = isCollapsed,
            onClick = { onSelectCategory(MainCategory.Text) },
        )

        NavigationRailItem(
            label = LocalAppStrings.current.tooltipScreenshot,
            icon = Lucide.Camera,
            contentDescription = null,
            isSelected = category == MainCategory.Screenshot,
            isCollapsed = isCollapsed,
            onClick = { onSelectCategory(MainCategory.Screenshot) },
        )

        NavigationRailItem(
            label = LocalAppStrings.current.tooltipNewDisplay,
            icon = Lucide.MonitorSmartphone,
            contentDescription = null,
            isSelected = category == MainCategory.ScrcpyNewDisplay,
            isCollapsed = isCollapsed,
            onClick = { onSelectCategory(MainCategory.ScrcpyNewDisplay) },
        )

        NavigationRailItem(
            label = LocalAppStrings.current.tooltipApp,
            icon = Lucide.Package,
            contentDescription = null,
            isSelected = category == MainCategory.App,
            isCollapsed = isCollapsed,
            onClick = { onSelectCategory(MainCategory.App) },
        )

        Spacer(modifier = Modifier.weight(1f, fill = true))

        NavigationRailItem(
            label = LocalAppStrings.current.tooltipSetting,
            icon = Lucide.Settings,
            contentDescription = null,
            isSelected = false,
            isCollapsed = isCollapsed,
            onClick = onOpenSetting,
        )
    }
}

@Preview
@Composable
private fun NavigationRail_Preview() {
    AdbPadTheme {
        NavigationRail(
            category = MainCategory.Text,
            isCollapsed = false,
            onSelectCategory = {},
            onOpenSetting = {},
        )
    }
}
