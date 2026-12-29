package jp.kaleidot725.adbpad.domain.model.command

sealed interface NormalCommand {
    val isRunning: Boolean
    val isFavorite: Boolean
    val category: NormalCommandCategory
    val favoriteKey: String
        get() = this::class.qualifiedName.orEmpty()

    fun updateFavorite(isFavorite: Boolean): NormalCommand

    data class PointerLocationOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class PointerLocationOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class LayoutBorderOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class LayoutBorderOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class TapEffectOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class TapEffectOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class SleepModeOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DEVICE

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class SleepModeOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DEVICE

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class DarkThemeOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.THEME

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class DarkThemeOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.THEME

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class WifiOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.COM

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class WifiOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.COM

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class DataOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.COM

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class DataOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.COM

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class WifiAndDataOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.COM

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class WifiAndDataOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.COM

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class ScreenPinningOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class EnableGestureNavigation(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.NAVIGATION

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class EnableTwoButtonNavigation(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.NAVIGATION

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class EnableThreeButtonNavigation(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.NAVIGATION

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class AirplaneModeOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.COM

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class AirplaneModeOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.COM

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class BluetoothOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.COM

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class BluetoothOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.COM

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class LocationOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.COM

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class LocationOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.COM

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class AnimationsOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class AnimationsOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class AutoRotateOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class AutoRotateOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class FontScaleSmall(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class FontScaleNormal(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class FontScaleLarge(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class FontScaleHuge(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class FontScaleExtraLarge(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class FontScaleMaximum(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class RtlLayoutOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class RtlLayoutOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class BatterySaverOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DEVICE

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class BatterySaverOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DEVICE

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class DataSaverOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.COM

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class DataSaverOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.COM

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class DozeModeOn(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DEVICE

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class DozeModeOff(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DEVICE

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class ScreenRotation0(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class ScreenRotation90(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class ScreenRotation180(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class ScreenRotation270(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.DISPLAY

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class SetAutoTimeZone(
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val category: NormalCommandCategory = NormalCommandCategory.TIME

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }

    data class SetTimeZone(
        val country: String,
        val timeZoneId: String,
        val utcOffset: String,
        override val isRunning: Boolean = false,
        override val isFavorite: Boolean = false,
    ) : NormalCommand {
        override val favoriteKey: String = "${this::class.qualifiedName}:$timeZoneId"
        override val category: NormalCommandCategory = NormalCommandCategory.TIME

        override fun updateFavorite(isFavorite: Boolean): NormalCommand = copy(isFavorite = isFavorite)
    }
}
