package jp.kaleidot725.adbpad.domain.usecase

import com.github.michaelbull.result.getOr
import jp.kaleidot725.adbpad.domain.model.command.NormalCommandCategory
import jp.kaleidot725.adbpad.domain.model.command.NormalCommandGroup
import jp.kaleidot725.adbpad.domain.repository.NormalCommandFavoriteRepository
import jp.kaleidot725.adbpad.domain.repository.NormalCommandRepository

class GetNormalCommandGroupUseCase(
    private val normalCommandRepository: NormalCommandRepository,
    private val normalCommandFavoriteRepository: NormalCommandFavoriteRepository,
) {
    suspend operator fun invoke(): NormalCommandGroup {
        val favorites = normalCommandFavoriteRepository.getAll().getOr(emptyList()).toSet()
        val allCommands =
            normalCommandRepository
                .getCommands()
                .getOr(emptyList())
                .map { command -> command.updateFavorite(command.favoriteKey in favorites) }

        return NormalCommandGroup(
            all = allCommands,
            communication = allCommands.filter { it.category == NormalCommandCategory.COM },
            navigation = allCommands.filter { it.category == NormalCommandCategory.NAVIGATION },
            theme = allCommands.filter { it.category == NormalCommandCategory.THEME },
            display = allCommands.filter { it.category == NormalCommandCategory.DISPLAY },
            device = allCommands.filter { it.category == NormalCommandCategory.DEVICE },
            time = allCommands.filter { it.category == NormalCommandCategory.TIME },
            favorite = allCommands.filter { it.isFavorite },
        )
    }
}
