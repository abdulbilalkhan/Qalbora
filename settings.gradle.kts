pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

// Kotlin/Wasm may add its Node distribution repository during configuration.
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "QALBORA"

include(":shared", ":app")
project(":shared").projectDir = file("kmp-customer/shared")
project(":app").projectDir = file("kmp-customer/app")
