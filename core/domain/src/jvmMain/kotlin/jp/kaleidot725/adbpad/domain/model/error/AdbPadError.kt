package jp.kaleidot725.adbpad.domain.model.error

sealed interface AdbPadError {
    val message: String

    data class Adb(
        override val message: String,
    ) : AdbPadError

    data class Io(
        override val message: String,
    ) : AdbPadError

    data class NotFound(
        override val message: String,
    ) : AdbPadError

    data class Unknown(
        override val message: String,
    ) : AdbPadError
}
