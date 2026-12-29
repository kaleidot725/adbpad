@file:OptIn(ExperimentalComposeLibrary::class)

import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.jvm.toolchain.JvmVendorSpec
import org.jetbrains.compose.ExperimentalComposeLibrary
import org.jetbrains.compose.reload.gradle.ComposeHotRun
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeFeatureFlag

plugins {
    alias(libs.plugins.multiplatform)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.hot.reload)
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.ktlint)
}

kotlin {
    jvm()
    jvmToolchain(17)

    composeCompiler {
        featureFlags.add(ComposeFeatureFlag.OptimizeNonSkippingGroups)
    }

    sourceSets {
        val jvmMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs) {
                    exclude(group = "org.jetbrains.compose.material")
                }
                implementation(compose.desktop.components.splitPane)
                implementation(compose.material3)
                implementation(libs.jewel.int.ui.standalone)
                implementation(libs.jewel.int.ui.decorated.window)
                implementation(libs.lucide)
                implementation(libs.kotlinx.coroutines.swing)
                implementation(libs.koin)
                implementation(libs.ktor.core)
                implementation(libs.ktor.client.okhttp)
                implementation(libs.pulse.mvi.desktop)
                implementation(libs.pulse.navigation.desktop)
                implementation(libs.navigation3.ui)
                implementation(project(":core:util"))
                implementation(project(":core:domain"))
                implementation(project(":core:data"))
                implementation(project(":core:ui"))
                implementation(project(":feature:main"))
                implementation(project(":feature:command"))
                implementation(project(":feature:text"))
                implementation(project(":feature:screenshot"))
                implementation(project(":feature:newdisplay"))
                implementation(project(":feature:appmanager"))
                implementation(project(":feature:setting"))
                implementation(project(":feature:devicesetting"))
                implementation(project(":feature:mirror"))
            }
        }
        val jvmTest by getting {
            dependencies {
                implementation(libs.junit5)
                runtimeOnly(libs.junit.platform.launcher)
                implementation(libs.pulse.architecture)
                implementation(libs.konsist)
            }
        }
    }
}

compose.desktop {
    application {
        javaHome =
            javaToolchains
                .launcherFor {
                    languageVersion.set(JavaLanguageVersion.of(21))
                    vendor.set(JvmVendorSpec.JETBRAINS)
                }.get()
                .metadata
                .installationPath
                .asFile
                .absolutePath
        mainClass = "jp.kaleidot725.adbpad.MainKt"
        buildTypes.release {
            proguard.isEnabled = false
        }

        nativeDistributions {
            packageName = "AdbPad"
            packageVersion = "4.0.0"
            description = "Android Debug Bridge GUI Application for easier device management"
            copyright = "© 2026 kaleidot725. All rights reserved."
            vendor = "kaleidot725"

            modules("jdk.management")
            modules("jdk.unsupported")

            targetFormats(
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Dmg,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Msi,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Deb,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Exe,
            )

            jvmArgs(
                "-Dapple.awt.application.appearance=NSAppearanceNameDarkAqua",
            )

            macOS {
                bundleID = "jp.kaleidot725.adbpad"
                iconFile.set(rootProject.file("icon.icns"))
                entitlementsFile.set(rootProject.file("default.entitlements"))
            }

            windows {
                iconFile.set(rootProject.file("icon.ico"))
                shortcut = true
                menu = true
                dirChooser = true
                upgradeUuid = "C7C2E2ED-0A7D-4E8F-B2FC-9F5A1E2D3C4B"
            }

            linux {
                iconFile.set(rootProject.file("icon.ico"))
            }
        }
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.register<ComposeHotRun>("runHot") {
    mainClass = "jp.kaleidot725.adbpad.MainKt"
}
