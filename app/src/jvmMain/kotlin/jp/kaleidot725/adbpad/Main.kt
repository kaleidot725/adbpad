package jp.kaleidot725.adbpad

import androidx.compose.ui.window.application
import jp.kaleidot725.adbpad.di.domainModule
import jp.kaleidot725.adbpad.di.repositoryModule
import jp.kaleidot725.adbpad.di.stateHolderModule
import org.koin.core.context.startKoin

fun main() {
    startKoin { modules(repositoryModule, domainModule, stateHolderModule) }
    application {
        AdbPadApp(onExitApplication = ::exitApplication)
    }
}
