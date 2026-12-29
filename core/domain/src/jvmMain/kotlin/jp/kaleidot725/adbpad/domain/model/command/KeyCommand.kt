package jp.kaleidot725.adbpad.domain.model.command

data class KeyCommand(
    val keycode: Int,
    val isRunning: Boolean = false,
)
