package jp.kaleidot725.adbpad.di

import jp.kaleidot725.adbpad.domain.usecase.GetNormalCommandGroupUseCase
import jp.kaleidot725.adbpad.domain.usecase.RefreshAppUseCase
import jp.kaleidot725.adbpad.domain.usecase.ShutdownAppUseCase
import jp.kaleidot725.adbpad.domain.usecase.ToggleNormalCommandFavoriteUseCase
import org.koin.dsl.module

val domainModule =
    module {
        factory { GetNormalCommandGroupUseCase(get(), get()) }
        factory { ToggleNormalCommandFavoriteUseCase(get()) }
        factory { RefreshAppUseCase(get(), get(), get(), get()) }
        factory { ShutdownAppUseCase(get(), get(), get(), get()) }
    }
