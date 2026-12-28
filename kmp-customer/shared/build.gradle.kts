plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    jvm()

    android {
        namespace = "com.meriibadat.shared"
        compileSdk { version = release(37) { minorApiLevel = 1 } }
        minSdk = 24
        withHostTest {
            isIncludeAndroidResources = false
        }
    }

    iosArm64 { binaries.framework { baseName = "QalboraShared" } }
    iosSimulatorArm64 { binaries.framework { baseName = "QalboraShared" } }
    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation("io.github.jan-tennert.supabase:auth-kt:3.9.0")
            implementation("io.github.jan-tennert.supabase:postgrest-kt:3.9.0")
            implementation("io.ktor:ktor-client-core:3.4.0")
            implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.6.2")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
            implementation("com.russhwolf:multiplatform-settings-no-arg:1.3.0")
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
        }
        val wasmJsMain by getting {
            dependencies {
                implementation("org.jetbrains.kotlinx:kotlinx-browser:0.5.0")
                implementation("io.ktor:ktor-client-js:3.4.0")
            }
        }
        val jvmMain by getting {
            dependencies { implementation("io.ktor:ktor-client-cio:3.4.0") }
        }
        val androidMain by getting {
            dependencies {
                implementation("io.ktor:ktor-client-okhttp:3.4.0")
                implementation("androidx.activity:activity-compose:1.10.1")
                implementation("androidx.core:core-ktx:1.16.0")
            }
        }
        val iosArm64Main by getting {
            dependencies { implementation("io.ktor:ktor-client-darwin:3.4.0") }
        }
        val iosSimulatorArm64Main by getting {
            dependencies { implementation("io.ktor:ktor-client-darwin:3.4.0") }
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation("com.russhwolf:multiplatform-settings-test:1.3.0")
        }
    }
}
