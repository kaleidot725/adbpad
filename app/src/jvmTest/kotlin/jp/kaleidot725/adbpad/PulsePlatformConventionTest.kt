package jp.kaleidot725.adbpad

import com.lemonappdev.konsist.api.Konsist
import jp.kaleidot725.pulse.architecture.assertPulseDomainConventions
import jp.kaleidot725.pulse.architecture.assertPulseKoinConventions
import jp.kaleidot725.pulse.architecture.assertPulseModuleConventions
import jp.kaleidot725.pulse.architecture.assertPulseMviConventions
import jp.kaleidot725.pulse.architecture.assertPulseResourceConventions
import org.junit.jupiter.api.Test

class PulsePlatformConventionTest {
    private val scope = Konsist.scopeFromProduction()

    @Test
    fun `follows the PulsePlatform MVI conventions`() {
        scope.assertPulseMviConventions()
    }

    @Test
    fun `follows the PulsePlatform domain conventions`() {
        scope.assertPulseDomainConventions()
    }

    @Test
    fun `follows the PulsePlatform module conventions`() {
        scope.assertPulseModuleConventions()
    }

    @Test
    fun `follows the PulsePlatform Koin conventions`() {
        scope.assertPulseKoinConventions()
    }

    @Test
    fun `follows the PulsePlatform resource conventions`() {
        scope.assertPulseResourceConventions()
    }
}
