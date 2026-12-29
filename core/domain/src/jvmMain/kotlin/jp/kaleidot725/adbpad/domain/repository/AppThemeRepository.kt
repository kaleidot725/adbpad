package jp.kaleidot725.adbpad.domain.repository

import kotlinx.coroutines.flow.Flow

interface AppThemeRepository {
    fun observeDarkMode(): Flow<Boolean>
}
