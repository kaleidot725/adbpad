package jp.kaleidot725.adbpad.domain.usecase

import jp.kaleidot725.adbpad.domain.repository.NormalCommandOutputRepository
import jp.kaleidot725.adbpad.domain.repository.NormalCommandRepository
import jp.kaleidot725.adbpad.domain.repository.ScrcpyProcessRepository
import jp.kaleidot725.adbpad.domain.repository.TextCommandRepository

class ShutdownAppUseCase(
    private val scrcpyProcessRepository: ScrcpyProcessRepository,
    private val normalCommandRepository: NormalCommandRepository,
    private val textCommandRepository: TextCommandRepository,
    private val normalCommandOutputRepository: NormalCommandOutputRepository,
) {
    operator fun invoke() {
        scrcpyProcessRepository.terminateAllProcesses()
        normalCommandRepository.clear()
        textCommandRepository.clear()
        normalCommandOutputRepository.clear()
    }
}
