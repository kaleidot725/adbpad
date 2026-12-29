package jp.kaleidot725.adbpad.feature.main.content.top

import com.github.michaelbull.result.getOr
import jp.kaleidot725.adbpad.domain.model.command.DeviceControlCommand
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceControlCommandRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.domain.repository.ScrcpyProcessRepository
import jp.kaleidot725.adbpad.feature.main.MainBroadcast
import jp.kaleidot725.adbpad.feature.main.MainUnicast
import jp.kaleidot725.pulse.mvi.PulseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicReference

class TopViewModel(
    private val deviceRepository: DeviceRepository,
    private val deviceControlCommandRepository: DeviceControlCommandRepository,
    private val scrcpyProcessRepository: ScrcpyProcessRepository,
    private val appRefreshRepository: AppRefreshRepository,
) : PulseViewModel<TopState, TopAction, TopEvent, MainBroadcast, MainUnicast>(
        initialUiState = TopState(),
    ) {
    private val deviceJob = AtomicReference<Job?>(null)
    private val selectedDeviceJob = AtomicReference<Job?>(null)

    override fun onSetup() {
        collectDevices()
        coroutineScope.launch {
            appRefreshRepository.refreshEvents.collect {
                collectDevices()
            }
        }
    }

    override fun onAction(uiAction: TopAction) {
        coroutineScope.launch {
            when (uiAction) {
                is TopAction.ExecuteCommand -> executeCommand(uiAction.command)
                is TopAction.SelectDevice -> deviceRepository.selectDevice(uiAction.device)
                TopAction.LaunchScrcpy -> launchScrcpy()
                TopAction.Refresh -> unicast(MainUnicast.Refresh)
            }
        }
    }

    override fun onReceive(broadcast: MainBroadcast) {
        when (broadcast) {
            MainBroadcast.Refresh -> collectDevices()
        }
    }

    private suspend fun executeCommand(command: DeviceControlCommand) {
        val device = currentState.selectedDevice ?: return
        deviceControlCommandRepository.sendCommand(device = device, command = command)
    }

    private suspend fun launchScrcpy() {
        val device = currentState.selectedDevice ?: return
        scrcpyProcessRepository.launchScrcpy(device)
    }

    private fun collectDevices() {
        val newDeviceJob =
            coroutineScope.launch {
                while (isActive) {
                    val devices = deviceRepository.updateDevices().getOr(emptyList())
                    update { copy(devices = devices) }
                    delay(1000)
                }
            }
        deviceJob.getAndSet(newDeviceJob)?.cancel()

        val newSelectedJob =
            coroutineScope.launch {
                deviceRepository.selectedDevice.collect { device ->
                    update { copy(selectedDevice = device) }
                }
            }
        selectedDeviceJob.getAndSet(newSelectedJob)?.cancel()
    }
}
