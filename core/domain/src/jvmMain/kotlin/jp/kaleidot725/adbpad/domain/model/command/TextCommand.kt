package jp.kaleidot725.adbpad.domain.model.command

import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
@Serializable
data class TextCommand(
    val id: String = Uuid.random().toString(),
    val title: String,
    val text: String,
    val option: Option = Option.SendWithTab,
    val isRunning: Boolean = false,
    val lastModified: Long = 0L,
) {
    enum class Option {
        SendWithTab,
        SendWithNewLine,
    }

    companion object {
        fun createNew(
            title: String,
            text: String,
            lastModified: Long = 0L,
        ): TextCommand =
            TextCommand(
                title = title,
                text = text,
                isRunning = false,
                lastModified = lastModified,
            )
    }
}
