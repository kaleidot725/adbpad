package jp.kaleidot725.adbpad.ui.strings

import androidx.compose.runtime.staticCompositionLocalOf
import jp.kaleidot725.adbpad.domain.model.language.LanguageType

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { EnglishStrings }

fun LanguageType.toAppStrings(): AppStrings =
    when (this) {
        LanguageType.ENGLISH -> EnglishStrings
        LanguageType.JAPANESE -> JapaneseStrings
        LanguageType.CHINESE -> ChineseStrings
        LanguageType.TURKISH -> TurkishStrings
    }
