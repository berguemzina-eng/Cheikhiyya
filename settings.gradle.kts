// Espejo de Google de Maven Central: evita los fallos "429 Too Many Requests"
// de repo.maven.apache.org en GitHub Actions. Si el espejo no tiene algo,
// Gradle sigue probando con mavenCentral() y el resto.
val mavenCentralMirror = "https://maven-central.storage-download.googleapis.com/maven2/"

pluginManagement {
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven(mavenCentralMirror)
        mavenCentral()
    }
}

rootProject.name = "TariqaCheikhiyya"
include(":app")
