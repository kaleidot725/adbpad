package jp.kaleidot725.adbpad.feature.setting.content.setting.section

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.kaleidot725.adbpad.feature.setting.content.setting.SettingAction
import jp.kaleidot725.adbpad.feature.setting.content.setting.SettingCategory
import jp.kaleidot725.adbpad.feature.setting.content.setting.SettingState
import jp.kaleidot725.adbpad.ui.strings.LocalAppStrings
import jp.kaleidot725.adbpad.ui.theme.AdbPadTheme
import jp.kaleidot725.adbpad.ui.theme.LocalAdbPadPalette

@Composable
fun SettingSection(
    state: SettingState,
    onAction: (SettingAction) -> Unit,
) {
    val strings = LocalAppStrings.current
    val palette = LocalAdbPadPalette.current
    val buttonShape = RoundedCornerShape(6.dp)

    if (!state.initialized) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(palette.canvasDefault),
        ) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
        return
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(palette.canvasDefault),
    ) {
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            CategorySidebar(
                categories = SettingCategory.entries,
                selectedCategory = state.selectedCategory,
                onCategorySelected = { onAction(SettingAction.SelectCategory(it)) },
            )

            VerticalDivider(
                thickness = 1.dp,
                color = palette.borderDefault,
                modifier = Modifier.fillMaxHeight(),
            )

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                when (state.selectedCategory) {
                    SettingCategory.APPEARANCE -> {
                        AppearanceSettingsPane(
                            languages = state.languages,
                            selectedLanguage = state.selectedLanguage,
                            onUpdateLanguage = { onAction(SettingAction.UpdateLanguage(it)) },
                            appearance = state.appearance,
                            onUpdateAppearance = { onAction(SettingAction.UpdateAppearance(it)) },
                            fontScale = state.fontScale,
                            onUpdateFontScale = { onAction(SettingAction.UpdateFontScale(it)) },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    SettingCategory.SDK -> {
                        SdkPathSettingsPane(
                            initialized = state.initialized,
                            adbDirectoryPath = state.adbDirectoryPath,
                            onChangeAdbDirectoryPath = { onAction(SettingAction.UpdateAdbDirectoryPath(it)) },
                            isValidAdbDirectoryPath = state.isValidAdbDirectoryPath,
                            adbPortNumber = state.adbPortNumber,
                            onChangeAdbPortNumber = { onAction(SettingAction.UpdateAdbPortNumberPath(it)) },
                            isValidAdbPortNumber = state.isValidAdbPortNumber,
                            scrcpyBinaryPath = state.scrcpyBinaryPath,
                            onChangeScrcpyBinaryPath = { onAction(SettingAction.UpdateScrcpyBinaryPath(it)) },
                            isValidScrcpyBinaryPath = state.isValidScrcpyBinaryPath,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = palette.borderDefault)

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(palette.canvasSubtle)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Spacer(Modifier.weight(1f))
            OutlinedButton(
                onClick = { onAction(SettingAction.Cancel) },
                enabled = state.canCancel,
                shape = buttonShape,
                border = BorderStroke(1.dp, palette.borderDefault),
            ) {
                Text(
                    text = strings.cancel,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.width(84.dp),
                    textAlign = TextAlign.Center,
                )
            }
            Button(
                onClick = { onAction(SettingAction.Save) },
                enabled = state.canSave,
                shape = buttonShape,
            ) {
                if (state.isSaving) {
                    Box(modifier = Modifier.width(84.dp)) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp).align(Alignment.Center),
                            strokeWidth = 2.dp,
                        )
                    }
                } else {
                    Text(
                        text = strings.save,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.width(84.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun SettingSection_Preview() {
    AdbPadTheme {
        SettingSection(
            state = SettingState(initialized = true),
            onAction = {},
        )
    }
}
