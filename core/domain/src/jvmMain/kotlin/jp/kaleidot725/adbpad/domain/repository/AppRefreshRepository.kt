package jp.kaleidot725.adbpad.domain.repository

import kotlinx.coroutines.flow.Flow

interface AppRefreshRepository {
    val refreshEvents: Flow<Unit>

    fun triggerRefresh()
}
