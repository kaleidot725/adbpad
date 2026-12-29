package jp.kaleidot725.adbpad.data.repository

import jp.kaleidot725.adbpad.domain.repository.AppRefreshRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class DefaultAppRefreshRepository : AppRefreshRepository {
    private val _refreshEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 16)
    override val refreshEvents: Flow<Unit> = _refreshEvents.asSharedFlow()

    override fun triggerRefresh() {
        _refreshEvents.tryEmit(Unit)
    }
}
