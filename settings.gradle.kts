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
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
rootProject.name = "WeatherApp"
include(":app")
include(":uicomponents")
include(":navigation")
include(":domain")
include(":data")
include(":features:home")
include(":features:weatherdetails:api",":features:weatherdetails:impl")
include(":features:city")
include(":commonutils")
