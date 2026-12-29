@file:OptIn(ExperimentalComposeLibrary::class)

import org.jetbrains.compose.ExperimentalComposeLibrary

plugins {
    alias(libs.plugins.multiplatform)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.ktlint)
}

kotlin {
    jvm()
    jvmToolchain(17)

    sourceSets {
        val jvmMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(compose.desktop.components.splitPane)
                implementation(compose.material)
                implementation(compose.material3)
                implementation(compose.materialIconsExtended)
                implementation(libs.lucide)
                implementation(libs.coil)
                implementation(libs.zoomable)
                implementation(libs.kotlinx.coroutines.swing)
                implementation(libs.koin)
                implementation(libs.pulse.mvi.desktop)
                implementation(libs.pulse.navigation.desktop)
                implementation(project(":core:domain"))
                implementation(project(":core:ui"))
                implementation(project(":core:util"))
            }
        }
        val jvmTest by getting {
            dependencies {
                implementation(libs.junit5)
                runtimeOnly(libs.junit.platform.launcher)
            }
        }
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
