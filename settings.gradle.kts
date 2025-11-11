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
    // Evita que módulos definan sus propios repositorios
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()        // Repositorio oficial de Android y Firebase
        mavenCentral()  // Librerías de terceros
    }
}

rootProject.name = "AppGestorTareas" //Nombre más legible y profesional
include(":app")
