package jp.kaleidot725.adbpad.domain.usecase

import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import jp.kaleidot725.adbpad.domain.repository.NormalCommandOutputRepository
import jp.kaleidot725.adbpad.domain.repository.NormalCommandRepository
import jp.kaleidot725.adbpad.domain.repository.TextCommandRepository

class RefreshAppUseCase(
    private val normalCommandRepository: NormalCommandRepository,
    private val textCommandRepository: TextCommandRepository,
    private val normalCommandOutputRepository: NormalCommandOutputRepository,
    private val appRefreshRepository: AppRefreshRepository,
) {
    operator fun invoke() {
        normalCommandRepository.clear()
        textCommandRepository.clear()
        normalCommandOutputRepository.clear()
        appRefreshRepository.triggerRefresh()
    }
}
