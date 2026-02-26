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
@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven { url = uri("https://jitpack.io") }

        // NetCDF Maven repository
        maven {
            url = uri("https://artifacts.unidata.ucar.edu/repository/unidata-all/")
            content {
                // Only use this repository for edu.ucar artifacts
                includeGroup("edu.ucar")
            }
        }

        google()
        mavenCentral()
    }
}

rootProject.name = "Kystklar"
include(":app")
 