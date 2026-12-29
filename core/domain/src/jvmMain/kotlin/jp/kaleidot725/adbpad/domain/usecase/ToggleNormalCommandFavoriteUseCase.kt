package jp.kaleidot725.adbpad.domain.usecase

import com.github.michaelbull.result.Result
import jp.kaleidot725.adbpad.domain.model.command.NormalCommand
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.repository.NormalCommandFavoriteRepository

class ToggleNormalCommandFavoriteUseCase(
    private val normalCommandFavoriteRepository: NormalCommandFavoriteRepository,
) {
    suspend operator fun invoke(command: NormalCommand): Result<Unit, AdbPadError> =
        if (command.isFavorite) {
            normalCommandFavoriteRepository.delete(command)
        } else {
            normalCommandFavoriteRepository.save(command)
        }
}
