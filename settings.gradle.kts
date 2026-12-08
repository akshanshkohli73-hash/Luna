@file:Suppress("UnstableApiUsage")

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
        maven { setUrl("https://jitpack.io") }
    }
}

rootProject.name = "Luna"

// App
include(":app")

// Core modules
include(":core:common")
include(":core:model")
include(":core:dsp")
include(":core:lyrics")
include(":core:playback")
include(":core:database")
include(":core:preferences")
include(":core:ui")

// Providers
include(":providers:api")
include(":providers:innertube")
include(":providers:lrclib")

// NOTE: UI screens currently live in the :app module. Feature modules
// (feature:home, feature:search, feature:player, feature:library) are planned
// as extraction targets in a later milestone (see docs/IMPLEMENTATION_ROADMAP.md).
