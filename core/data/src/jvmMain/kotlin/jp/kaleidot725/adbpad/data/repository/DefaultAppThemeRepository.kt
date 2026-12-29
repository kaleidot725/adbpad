package jp.kaleidot725.adbpad.data.repository

import com.github.michaelbull.result.getOr
import com.jthemedetecor.OsThemeDetector
import jp.kaleidot725.adbpad.domain.model.setting.Appearance
import jp.kaleidot725.adbpad.domain.repository.AppThemeRepository
import jp.kaleidot725.adbpad.domain.repository.SettingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.util.function.Consumer

class DefaultAppThemeRepository(
    private val settingRepository: SettingRepository,
) : AppThemeRepository {
    override fun observeDarkMode(): Flow<Boolean> =
        flow {
            val appearance = settingRepository.getAppearance().getOr(Appearance.SYSTEM)
            val fixed = appearance.isDarkFixed
            if (fixed != null) {
                emit(fixed)
            } else {
                observeSystemDarkMode().collect { isDark -> emit(isDark) }
            }
        }.flowOn(Dispatchers.IO)

    private fun observeSystemDarkMode(): Flow<Boolean> =
        callbackFlow {
            val detector = OsThemeDetector.getDetector()
            trySend(detector.isDark)
            val listener =
                Consumer<Boolean> { isDark ->
                    trySend(isDark)
                }
            detector.registerListener(listener)
            awaitClose { detector.removeListener(listener) }
        }
}
