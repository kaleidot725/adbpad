plugins {
    alias(libs.plugins.multiplatform)
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.ktlint)
}

kotlin {
    jvm()
    jvmToolchain(17)

    sourceSets {
        val jvmMain by getting {
            dependencies {
                implementation(libs.kotlin.coroutines)
                api(libs.kotlin.result)
                api(libs.scrcpy.kt)
                implementation(libs.kotlin.serialization)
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
