package jp.kaleidot725.adbpad.data.repository

import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.data.local.AdbClient
import jp.kaleidot725.adbpad.data.local.NormalCommandShellMapper
import jp.kaleidot725.adbpad.domain.model.command.NormalCommand
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.repository.NormalCommandRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

class DefaultNormalCommandRepository(
    private val adbClient: AdbClient,
) : NormalCommandRepository {
    private val runningCommands: MutableSet<NormalCommand> = ConcurrentHashMap.newKeySet()

    override fun getCommands(): Result<List<NormalCommand>, AdbPadError> =
        Ok(
            listOf(
                NormalCommand.PointerLocationOn(runningCommands.any { it is NormalCommand.PointerLocationOn }),
                NormalCommand.PointerLocationOff(runningCommands.any { it is NormalCommand.PointerLocationOff }),
                NormalCommand.LayoutBorderOn(runningCommands.any { it is NormalCommand.LayoutBorderOn }),
                NormalCommand.LayoutBorderOff(runningCommands.any { it is NormalCommand.LayoutBorderOff }),
                NormalCommand.TapEffectOn(runningCommands.any { it is NormalCommand.TapEffectOn }),
                NormalCommand.TapEffectOff(runningCommands.any { it is NormalCommand.TapEffectOff }),
                NormalCommand.SleepModeOff(runningCommands.any { it is NormalCommand.SleepModeOff }),
                NormalCommand.SleepModeOn(runningCommands.any { it is NormalCommand.SleepModeOn }),
                NormalCommand.DarkThemeOn(runningCommands.any { it is NormalCommand.DarkThemeOn }),
                NormalCommand.DarkThemeOff(runningCommands.any { it is NormalCommand.DarkThemeOff }),
                NormalCommand.WifiOn(runningCommands.any { it is NormalCommand.WifiOn }),
                NormalCommand.WifiOff(runningCommands.any { it is NormalCommand.WifiOff }),
                NormalCommand.DataOn(runningCommands.any { it is NormalCommand.DataOn }),
                NormalCommand.DataOff(runningCommands.any { it is NormalCommand.DataOff }),
                NormalCommand.WifiAndDataOn(runningCommands.any { it is NormalCommand.WifiAndDataOn }),
                NormalCommand.WifiAndDataOff(runningCommands.any { it is NormalCommand.WifiAndDataOff }),
                NormalCommand.ScreenPinningOff(runningCommands.any { it is NormalCommand.ScreenPinningOff }),
                NormalCommand.EnableGestureNavigation(runningCommands.any { it is NormalCommand.EnableGestureNavigation }),
                NormalCommand.EnableTwoButtonNavigation(runningCommands.any { it is NormalCommand.EnableTwoButtonNavigation }),
                NormalCommand.EnableThreeButtonNavigation(runningCommands.any { it is NormalCommand.EnableThreeButtonNavigation }),
                NormalCommand.AirplaneModeOn(runningCommands.any { it is NormalCommand.AirplaneModeOn }),
                NormalCommand.AirplaneModeOff(runningCommands.any { it is NormalCommand.AirplaneModeOff }),
                NormalCommand.BluetoothOn(runningCommands.any { it is NormalCommand.BluetoothOn }),
                NormalCommand.BluetoothOff(runningCommands.any { it is NormalCommand.BluetoothOff }),
                NormalCommand.LocationOn(runningCommands.any { it is NormalCommand.LocationOn }),
                NormalCommand.LocationOff(runningCommands.any { it is NormalCommand.LocationOff }),
                NormalCommand.AnimationsOn(runningCommands.any { it is NormalCommand.AnimationsOn }),
                NormalCommand.AnimationsOff(runningCommands.any { it is NormalCommand.AnimationsOff }),
                NormalCommand.AutoRotateOn(runningCommands.any { it is NormalCommand.AutoRotateOn }),
                NormalCommand.AutoRotateOff(runningCommands.any { it is NormalCommand.AutoRotateOff }),
                NormalCommand.FontScaleSmall(runningCommands.any { it is NormalCommand.FontScaleSmall }),
                NormalCommand.FontScaleNormal(runningCommands.any { it is NormalCommand.FontScaleNormal }),
                NormalCommand.FontScaleLarge(runningCommands.any { it is NormalCommand.FontScaleLarge }),
                NormalCommand.FontScaleHuge(runningCommands.any { it is NormalCommand.FontScaleHuge }),
                NormalCommand.FontScaleExtraLarge(runningCommands.any { it is NormalCommand.FontScaleExtraLarge }),
                NormalCommand.FontScaleMaximum(runningCommands.any { it is NormalCommand.FontScaleMaximum }),
                NormalCommand.RtlLayoutOn(runningCommands.any { it is NormalCommand.RtlLayoutOn }),
                NormalCommand.RtlLayoutOff(runningCommands.any { it is NormalCommand.RtlLayoutOff }),
                NormalCommand.BatterySaverOn(runningCommands.any { it is NormalCommand.BatterySaverOn }),
                NormalCommand.BatterySaverOff(runningCommands.any { it is NormalCommand.BatterySaverOff }),
                NormalCommand.DataSaverOn(runningCommands.any { it is NormalCommand.DataSaverOn }),
                NormalCommand.DataSaverOff(runningCommands.any { it is NormalCommand.DataSaverOff }),
                NormalCommand.DozeModeOn(runningCommands.any { it is NormalCommand.DozeModeOn }),
                NormalCommand.DozeModeOff(runningCommands.any { it is NormalCommand.DozeModeOff }),
                NormalCommand.ScreenRotation0(runningCommands.any { it is NormalCommand.ScreenRotation0 }),
                NormalCommand.ScreenRotation90(runningCommands.any { it is NormalCommand.ScreenRotation90 }),
                NormalCommand.ScreenRotation180(runningCommands.any { it is NormalCommand.ScreenRotation180 }),
                NormalCommand.ScreenRotation270(runningCommands.any { it is NormalCommand.ScreenRotation270 }),
            ) + getTimeZoneCommands(),
        )

    private fun getTimeZoneCommands(): List<NormalCommand> =
        listOf(
            NormalCommand.SetAutoTimeZone(
                runningCommands.any { it is NormalCommand.SetAutoTimeZone },
            ),
        ) +
            timeZoneCommandSpecs.map { spec ->
                NormalCommand.SetTimeZone(
                    country = "${spec.flagEmoji} ${spec.country}",
                    timeZoneId = spec.timeZoneId,
                    utcOffset = spec.utcOffset,
                    isRunning =
                        runningCommands.any {
                            it is NormalCommand.SetTimeZone && it.timeZoneId == spec.timeZoneId
                        },
                )
            }

    override suspend fun sendCommand(
        device: Device,
        command: NormalCommand,
        onStart: suspend () -> Unit,
        onComplete: suspend (command: String, output: String) -> Unit,
        onFailed: suspend (command: String, output: String) -> Unit,
    ) {
        withContext(Dispatchers.IO) {
            val shellCommands = NormalCommandShellMapper.toShellCommands(command)
            val formattedCommand = shellCommands.joinToString("\n") { "$ adb shell $it" }
            try {
                runningCommands.add(command)
                onStart()
                delay(300)

                val outputs = mutableListOf<String>()
                shellCommands.forEach { shellCommand ->
                    val result = adbClient.shell(device.serial, shellCommand)
                    val output = result.output.trim()
                    if (output.isNotEmpty()) {
                        outputs.add(output)
                    }
                    if (result.exitCode != 0) {
                        runningCommands.remove(command)
                        onFailed(
                            formattedCommand,
                            result.errorMessage("Error: Command failed with exit code ${result.exitCode}"),
                        )
                        return@withContext
                    }
                }

                runningCommands.remove(command)
                onComplete(
                    formattedCommand,
                    outputs.joinToString("\n").ifEmpty { "Success" },
                )
            } catch (e: CancellationException) {
                runningCommands.remove(command)
                throw e
            } catch (e: Exception) {
                runningCommands.remove(command)
                onFailed(formattedCommand, "Exception: ${e.message}")
            }
        }
    }

    override fun clear() {
        runningCommands.clear()
    }

    private data class TimeZoneCommandSpec(
        val flagEmoji: String,
        val country: String,
        val timeZoneId: String,
        val utcOffset: String,
    )

    companion object {
        private val timeZoneCommandSpecs =
            listOf(
                TimeZoneCommandSpec("🇯🇵", "Japan", "Asia/Tokyo", "UTC+09:00"),
                TimeZoneCommandSpec("🇺🇸", "United States (Pacific)", "America/Los_Angeles", "UTC-08:00 / UTC-07:00"),
                TimeZoneCommandSpec("🇺🇸", "United States (Eastern)", "America/New_York", "UTC-05:00 / UTC-04:00"),
                TimeZoneCommandSpec("🇬🇧", "United Kingdom", "Europe/London", "UTC+00:00 / UTC+01:00"),
                TimeZoneCommandSpec("🇩🇪", "Germany", "Europe/Berlin", "UTC+01:00 / UTC+02:00"),
                TimeZoneCommandSpec("🇫🇷", "France", "Europe/Paris", "UTC+01:00 / UTC+02:00"),
                TimeZoneCommandSpec("🇨🇳", "China", "Asia/Shanghai", "UTC+08:00"),
                TimeZoneCommandSpec("🇰🇷", "South Korea", "Asia/Seoul", "UTC+09:00"),
                TimeZoneCommandSpec("🇮🇳", "India", "Asia/Kolkata", "UTC+05:30"),
                TimeZoneCommandSpec("🇸🇬", "Singapore", "Asia/Singapore", "UTC+08:00"),
                TimeZoneCommandSpec("🇦🇺", "Australia (Sydney)", "Australia/Sydney", "UTC+10:00 / UTC+11:00"),
                TimeZoneCommandSpec("🇧🇷", "Brazil", "America/Sao_Paulo", "UTC-03:00"),
                TimeZoneCommandSpec("🇹🇷", "Turkey", "Europe/Istanbul", "UTC+03:00"),
            )
    }
}
