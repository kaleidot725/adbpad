package jp.kaleidot725.adbpad.data.model

import jp.kaleidot725.adbpad.domain.model.command.TextCommand
import kotlinx.serialization.Serializable

@Serializable
data class TextCommandSettingData(
    val values: List<TextCommand> = emptyList(),
)
