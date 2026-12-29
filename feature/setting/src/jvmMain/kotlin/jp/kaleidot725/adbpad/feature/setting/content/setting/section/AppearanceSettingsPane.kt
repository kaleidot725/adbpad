package jp.kaleidot725.adbpad.feature.setting.content.setting.section

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.kaleidot725.adbpad.domain.model.language.LanguageType
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.model.setting.FontScale
import jp.kaleidot725.adbpad.ui.dropdown.CompactDropDown
import jp.kaleidot725.adbpad.ui.strings.AppStrings
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.strings.title
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.LocalAdbPadPalette
import jp.kaleidot725.adbpad.ui.theme.paletteFor
import jp.kaleidot725.adbpad.ui.theme.resolveThemeVariant
import jp.kaleidot725.adbpad.ui.topbar.AdbTopBarBackdrop

private const val THEME_PREVIEW_GLYPH = "Aa"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceSettingsPane(
    languages: List<LanguageType>,
    selectedLanguage: LanguageType,
    onUpdateLanguage: (LanguageType) -> Unit,
    appearance: Appearance,
    onUpdateAppearance: (Appearance) -> Unit,
    fontScale: FontScale,
    onUpdateFontScale: (FontScale) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val palette = LocalAdbPadPalette.current

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = strings.categoryAppearance,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = palette.fgDefault,
            )
            Text(
                text = strings.settingSidebarAppearanceSub,
                fontSize = 12.sp,
                color = palette.fgMuted,
            )
            Spacer(Modifier.height(4.dp))
            HorizontalDivider(color = palette.borderMuted)
        }

        // Language
        SettingFlatRow(
            title = strings.settingLanguageHeader,
            description = strings.settingLanguageDesc,
        ) {
            CompactDropDown(
                items = languages,
                selected = selectedLanguage,
                labelOf = { it.label(strings) },
                onSelect = onUpdateLanguage,
                modifier = Modifier.width(200.dp),
            )
        }

        // UI Scale (%)
        SettingFlatRow(
            title = strings.settingFontSizeHeader,
            description = strings.settingUiScaleDesc,
        ) {
            CompactDropDown(
                items = FontScale.entries,
                selected = fontScale,
                labelOf = { "${it.percent}%" },
                onSelect = onUpdateFontScale,
                modifier = Modifier.width(200.dp),
            )
        }

        HorizontalDivider(color = palette.borderMuted)

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = strings.settingThemeHeader,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.fgDefault,
            )
            Text(
                text = strings.settingThemeDesc,
                fontSize = 11.sp,
                color = palette.fgMuted,
            )
        }

        // Theme Visual Cards with TopBar Backdrop Preview
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Appearance.entries.forEach { mode ->
                val selected = appearance == mode
                val previewVariant = resolveThemeVariant(mode, systemDark = false)
                val previewPalette = if (mode == Appearance.SYSTEM) null else paletteFor(previewVariant)
                val previewBg = previewPalette?.canvasDefault ?: palette.canvasSubtle
                val previewHeader = previewPalette?.canvasSubtle ?: palette.canvasInset
                val previewFg = previewPalette?.fgDefault ?: palette.fgDefault
                val previewAccent = previewPalette?.accentFg ?: palette.accentFg

                Column(
                    modifier =
                        Modifier
                            .width(126.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) palette.accentFg else palette.borderDefault,
                                shape = RoundedCornerShape(8.dp),
                            ).background(palette.canvasDefault)
                            .clickable { onUpdateAppearance(mode) }
                            .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(62.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(previewBg)
                                .border(1.dp, palette.borderDefault, RoundedCornerShape(6.dp)),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().height(20.dp).background(previewHeader)) {
                            AdbTopBarBackdrop(
                                variant = previewVariant,
                                rightIllustrationInsetDp = 24f,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(text = THEME_PREVIEW_GLYPH, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = previewFg)
                            Box(
                                modifier =
                                    Modifier
                                        .width(14.dp)
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(previewAccent),
                            )
                        }
                    }
                    Text(
                        text = mode.title(strings),
                        fontSize = 11.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) palette.accentFg else palette.fgDefault,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingFlatRow(
    title: String,
    description: String,
    control: @Composable () -> Unit,
) {
    val palette = LocalAdbPadPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.fgDefault,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = description,
                fontSize = 11.sp,
                color = palette.fgMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        control()
    }
}

private fun LanguageType.label(strings: AppStrings): String =
    when (this) {
        LanguageType.ENGLISH -> strings.settingLanguageEnglish
        LanguageType.JAPANESE -> strings.settingLanguageJapanese
        LanguageType.CHINESE -> strings.settingLanguageChinese
        LanguageType.TURKISH -> strings.settingLanguageTurkish
    }

@Preview
@Composable
private fun AppearanceSettingsPane_Preview() {
    AdbPadTheme {
        AppearanceSettingsPane(
            languages = LanguageType.entries,
            selectedLanguage = LanguageType.ENGLISH,
            onUpdateLanguage = {},
            appearance = Appearance.FOREST,
            onUpdateAppearance = {},
            fontScale = FontScale.SCALE_100,
            onUpdateFontScale = {},
        )
    }
}
