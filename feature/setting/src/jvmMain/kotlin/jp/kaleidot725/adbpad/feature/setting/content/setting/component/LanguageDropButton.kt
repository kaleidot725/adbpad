package jp.kaleidot725.adbpad.feature.setting.content.setting.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.Lucide
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.ui.modifier.clickableBackground
import jp.kaleidot725.adbpad.ui.modifier.defaultBorder
import jp.kaleidot725.adbpad.ui.strings.AppStrings
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.theme.UserColor

@Composable
fun LanguageDropButton(
    languages: List<LanguageType>,
    selectedLanguage: LanguageType,
    onSelect: (LanguageType) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val strings = LocalAppStrings.current
    Box(modifier) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .defaultBorder()
                    .clip(RoundedCornerShape(4.dp))
                    .clickableBackground()
                    .clickable { expanded = true }
                    .padding(vertical = 8.dp, horizontal = 12.dp),
        ) {
            Text(
                text = selectedLanguage.title(strings),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.align(Alignment.CenterVertically).weight(1.0f),
            )

            Icon(
                imageVector = Lucide.ChevronDown,
                contentDescription = null,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier =
                Modifier
                    .width(200.dp)
                    .background(
                        color = UserColor.getDropdownBackgroundColor(),
                        shape = RoundedCornerShape(4.dp),
                    ).border(
                        width = 1.dp,
                        color = UserColor.getSplitterColor(),
                        shape = RoundedCornerShape(4.dp),
                    ),
        ) {
            languages.forEach { language ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = language.title(strings),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(language)
                    },
                )
            }
        }
    }
}

private fun LanguageType.title(strings: AppStrings): String =
    when (this) {
        LanguageType.ENGLISH -> strings.settingLanguageEnglish
        LanguageType.JAPANESE -> strings.settingLanguageJapanese
        LanguageType.CHINESE -> strings.settingLanguageChinese
        LanguageType.TURKISH -> strings.settingLanguageTurkish
    }

@Preview
@Composable
private fun LanguageDropButton_Preview() {
    LanguageDropButton(LanguageType.values().toList(), LanguageType.ENGLISH, {})
}
