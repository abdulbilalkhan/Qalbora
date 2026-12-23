pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "QALBORA"

include(":shared", ":app")
project(":shared").projectDir = file("kmp-customer/shared")
project(":app").projectDir = file("kmp-customer/app")
