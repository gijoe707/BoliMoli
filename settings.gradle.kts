pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Only for the text recognition library
        maven("https://jitpack.io") { content { includeGroup("cz.adaptech.tesseract4android") } }
    }
}

rootProject.name = "BoliMoli"
include(":app")

// Offline speech packs, one folder per language (tools/fetch-speech.sh)
rootDir.resolve("speech-packs").listFiles().orEmpty().filter { it.isDirectory }.forEach {
    include(":${it.name}")
    project(":${it.name}").projectDir = it
}
