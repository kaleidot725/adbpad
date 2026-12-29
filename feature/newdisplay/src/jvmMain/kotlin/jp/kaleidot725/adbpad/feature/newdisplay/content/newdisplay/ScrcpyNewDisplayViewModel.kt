package jp.kaleidot725.adbpad.feature.newdisplay.content.newdisplay

import com.github.michaelbull.result.getOr
import jp.kaleidot725.adbpad.domain.model.device.ScrcpyOptions
import jp.kaleidot725.adbpad.domain.model.scrcpy.ScrcpyNewDisplayProfile
import jp.kaleidot725.adbpad.domain.model.sort.SortType
import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceMirrorRepository
import jp.kaleidot725.adbpad.domain.repository.DeviceRepository
import jp.kaleidot725.adbpad.domain.repository.ScrcpyNewDisplayProfileRepository
import jp.kaleidot725.adbpad.domain.repository.ScrcpyProcessRepository
import jp.kaleidot725.adbpad.feature.newdisplay.ScrcpyNewDisplayBroadcast
import jp.kaleidot725.adbpad.feature.newdisplay.ScrcpyNewDisplayUnicast
import jp.kaleidot725.pulse.mvi.PulseViewModel
import kotlinx.coroutines.launch
import java.util.UUID

class ScrcpyNewDisplayViewModel(
    private val deviceRepository: DeviceRepository,
    private val profileRepository: ScrcpyNewDisplayProfileRepository,
    private val scrcpyProcessRepository: ScrcpyProcessRepository,
    private val deviceMirrorRepository: DeviceMirrorRepository,
    private val appRefreshRepository: AppRefreshRepository,
) : PulseViewModel<
        ScrcpyNewDisplayState,
        ScrcpyNewDisplayAction,
        ScrcpyNewDisplayEvent,
        ScrcpyNewDisplayBroadcast,
        ScrcpyNewDisplayUnicast,
    >(
        initialUiState = ScrcpyNewDisplayState(),
    ) {
    override fun onSetup() {
        coroutineScope.launch {
            deviceRepository.selectedDevice.collect { device ->
                update { copy(selectedDevice = device) }
            }
        }
        coroutineScope.launch {
            refreshProfiles()
        }
        coroutineScope.launch {
            appRefreshRepository.refreshEvents.collect {
                refreshProfiles()
            }
        }
    }

    override fun onAction(uiAction: ScrcpyNewDisplayAction) {
        when (uiAction) {
            is ScrcpyNewDisplayAction.SelectProfile -> selectProfile(uiAction.profileId)
            ScrcpyNewDisplayAction.LaunchSelectedProfile -> launchSelectedProfile()
            is ScrcpyNewDisplayAction.UpdateSearchText -> updateSearchText(uiAction.text)
            is ScrcpyNewDisplayAction.UpdateSortType -> updateSortType(uiAction.sortType)
            is ScrcpyNewDisplayAction.UpdateScrcpyOptions -> updateScrcpyOptions(uiAction.options)
            ScrcpyNewDisplayAction.AddNewProfile -> addNewProfile()
            ScrcpyNewDisplayAction.SaveProfile -> saveProfile()
            is ScrcpyNewDisplayAction.DeleteProfile -> deleteProfile(uiAction.profile)
            is ScrcpyNewDisplayAction.UpdateInputName -> {
                update { copy(inputName = uiAction.text) }
                saveProfile(inputName = uiAction.text)
            }
            is ScrcpyNewDisplayAction.UpdateInputWidth -> {
                update { copy(inputWidth = uiAction.text) }
                saveProfile(inputWidth = uiAction.text)
            }
            is ScrcpyNewDisplayAction.UpdateInputHeight -> {
                update { copy(inputHeight = uiAction.text) }
                saveProfile(inputHeight = uiAction.text)
            }
            is ScrcpyNewDisplayAction.UpdateInputDpi -> {
                update { copy(inputDpi = uiAction.text) }
                saveProfile(inputDpi = uiAction.text)
            }
            ScrcpyNewDisplayAction.SelectNextProfile -> selectNextProfile()
            ScrcpyNewDisplayAction.SelectPreviousProfile -> selectPreviousProfile()
        }
    }

    override fun onReceive(broadcast: ScrcpyNewDisplayBroadcast) {
        coroutineScope.launch {
            refreshProfiles()
        }
    }

    private suspend fun refreshProfiles() {
        val profiles = profileRepository.getUserProfiles().getOr(emptyList())
        updateProfiles(profiles)
    }

    private fun updateScrcpyOptions(options: ScrcpyOptions) {
        val currentProfile = currentState.selectedProfile ?: return
        val updatedProfile = currentProfile.copy(options = options)
        coroutineScope.launch {
            profileRepository.addUserProfile(updatedProfile)
            refreshProfiles()
        }
    }

    private fun selectProfile(profileId: String) {
        update {
            val selected = profiles.firstOrNull { it.id == profileId }
            copy(
                selectedProfileId = profileId,
                inputName = selected?.displayName ?: "",
                inputWidth = selected?.width?.toString() ?: "",
                inputHeight = selected?.height?.toString() ?: "",
                inputDpi = selected?.densityDpi?.toString() ?: "",
                feedback = ScrcpyNewDisplayFeedback.None,
            )
        }
    }

    private fun addNewProfile() {
        val newProfileId = UUID.randomUUID().toString()
        val newProfile =
            ScrcpyNewDisplayProfile(
                id = newProfileId,
                displayName = "New Profile",
                width = 1080,
                height = 1920,
                densityDpi = 440,
                refreshRateHz = 60,
                options = ScrcpyOptions(noAudio = true),
                lastModified = System.currentTimeMillis(),
            )
        coroutineScope.launch {
            profileRepository.addUserProfile(newProfile)
            refreshProfiles()
            selectProfile(newProfileId)
        }
    }

    private fun saveProfile(
        inputName: String? = null,
        inputWidth: String? = null,
        inputHeight: String? = null,
        inputDpi: String? = null,
    ) {
        val currentProfile = currentState.selectedProfile ?: return
        val name = inputName ?: currentState.inputName
        val width = inputWidth?.toIntOrNull() ?: currentState.inputWidth.toIntOrNull() ?: currentProfile.width
        val height = inputHeight?.toIntOrNull() ?: currentState.inputHeight.toIntOrNull() ?: currentProfile.height
        val dpi = if (inputDpi != null) inputDpi.toIntOrNull() else currentState.inputDpi.toIntOrNull()
        val updatedProfile =
            currentProfile.copy(
                displayName = name,
                width = width,
                height = height,
                densityDpi = dpi,
            )
        coroutineScope.launch {
            profileRepository.addUserProfile(updatedProfile)
            refreshProfiles()
        }
    }

    private fun deleteProfile(profile: ScrcpyNewDisplayProfile) {
        coroutineScope.launch {
            profileRepository.removeUserProfile(profile.id)
            val profiles = profileRepository.getUserProfiles().getOr(emptyList())
            updateProfiles(profiles)
        }
    }

    private fun updateSearchText(text: String) {
        update {
            val filtered = filterScrcpyNewDisplayProfiles(profiles, text, sortType)
            val nextSelection = if (filtered.any { it.id == selectedProfileId }) selectedProfileId else filtered.firstOrNull()?.id
            val nextProfile = profiles.firstOrNull { it.id == nextSelection }
            copy(
                searchText = text,
                selectedProfileId = nextSelection,
                inputName = nextProfile?.displayName ?: "",
                inputWidth = nextProfile?.width?.toString() ?: "",
                inputHeight = nextProfile?.height?.toString() ?: "",
                inputDpi = nextProfile?.densityDpi?.toString() ?: "",
                feedback = ScrcpyNewDisplayFeedback.None,
            )
        }
    }

    private fun updateProfiles(profiles: List<ScrcpyNewDisplayProfile>) {
        update {
            val filtered = filterScrcpyNewDisplayProfiles(profiles, searchText, sortType)
            val nextSelection = if (filtered.any { it.id == selectedProfileId }) selectedProfileId else filtered.firstOrNull()?.id
            val nextProfile = profiles.firstOrNull { it.id == nextSelection }
            val isSelectionChanged = selectedProfileId != nextSelection
            copy(
                profiles = profiles,
                selectedProfileId = nextSelection,
                inputName = if (isSelectionChanged) nextProfile?.displayName ?: "" else inputName,
                inputWidth = if (isSelectionChanged) nextProfile?.width?.toString() ?: "" else inputWidth,
                inputHeight = if (isSelectionChanged) nextProfile?.height?.toString() ?: "" else inputHeight,
                inputDpi = if (isSelectionChanged) nextProfile?.densityDpi?.toString() ?: "" else inputDpi,
            )
        }
    }

    private fun updateSortType(sortType: SortType) {
        update {
            val filtered = filterScrcpyNewDisplayProfiles(profiles, searchText, sortType)
            val nextSelection = if (filtered.any { it.id == selectedProfileId }) selectedProfileId else filtered.firstOrNull()?.id
            val nextProfile = profiles.firstOrNull { it.id == nextSelection }
            copy(
                sortType = sortType,
                selectedProfileId = nextSelection,
                inputName = nextProfile?.displayName ?: "",
                inputWidth = nextProfile?.width?.toString() ?: "",
                inputHeight = nextProfile?.height?.toString() ?: "",
                inputDpi = nextProfile?.densityDpi?.toString() ?: "",
                feedback = ScrcpyNewDisplayFeedback.None,
            )
        }
    }

    private fun launchSelectedProfile() {
        val selectedProfile = state.value.selectedProfile
        if (selectedProfile == null) {
            update { copy(feedback = ScrcpyNewDisplayFeedback.Failure(ScrcpyNewDisplayFailureReason.ProcessError)) }
            return
        }
        val device = state.value.selectedDevice
        if (device == null) {
            update { copy(feedback = ScrcpyNewDisplayFeedback.Failure(ScrcpyNewDisplayFailureReason.NoDevice)) }
            return
        }
        if (state.value.isLaunching) return

        update { copy(isLaunching = true, feedback = ScrcpyNewDisplayFeedback.None) }
        coroutineScope.launch {
            val result =
                if (deviceMirrorRepository.isEmbeddedSupported.value) {
                    deviceMirrorRepository.startVirtualDisplay(device, selectedProfile)
                } else {
                    scrcpyProcessRepository.launchScrcpyNewDisplay(device, selectedProfile)
                }
            update {
                copy(
                    isLaunching = false,
                    feedback =
                        if (result.isOk) {
                            ScrcpyNewDisplayFeedback.Success
                        } else {
                            ScrcpyNewDisplayFeedback.Failure(ScrcpyNewDisplayFailureReason.ProcessError)
                        },
                )
            }
        }
    }

    private fun selectNextProfile() {
        val filtered = state.value.filteredProfiles
        if (filtered.isEmpty()) return
        val currentIndex = filtered.indexOfFirst { it.id == state.value.selectedProfile?.id }
        val nextIndex =
            when {
                currentIndex == -1 -> 0
                currentIndex < filtered.lastIndex -> currentIndex + 1
                else -> null
            }
        nextIndex?.let { index ->
            selectProfile(filtered[index].id)
        }
    }

    private fun selectPreviousProfile() {
        val filtered = state.value.filteredProfiles
        if (filtered.isEmpty()) return
        val currentProfile = state.value.selectedProfile ?: return
        val currentIndex = filtered.indexOfFirst { it.id == currentProfile.id }
        if (currentIndex <= 0) return
        selectProfile(filtered[currentIndex - 1].id)
    }
}
