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

// On-demand packs: offline speech per language (tools/fetch-speech.sh), text recognition (tools/fetch-ocr.sh)
listOf("speech-packs", "ocr-packs").forEach { folder ->
    rootDir.resolve(folder).listFiles().orEmpty().filter { it.isDirectory }.forEach {
        include(":${it.name}")
        project(":${it.name}").projectDir = it
    }
}
