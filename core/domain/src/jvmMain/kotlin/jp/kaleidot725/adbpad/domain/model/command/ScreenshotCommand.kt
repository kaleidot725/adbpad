package jp.kaleidot725.adbpad.domain.model.command

sealed interface ScreenshotCommand {
    data object Dark : ScreenshotCommand

    data object Light : ScreenshotCommand

    data object Current : ScreenshotCommand

    data object Both : ScreenshotCommand
}
