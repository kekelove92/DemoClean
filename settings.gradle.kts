/*
 * settings.gradle.kts
 * 
 * Purpose: Project-level settings configuration
 * Layer: Build Configuration
 * 
 * This file defines the project structure and configuration for Gradle:
 * - Declares plugin repositories (Google, Maven Central)
 * - Sets the root project name
 * - Includes the app module
 * 
 * Design Rationale:
 * - Uses Kotlin DSL for type-safe build configuration
 * - Google repository required for Android and Jetpack libraries
 * - Maven Central for third-party dependencies
 */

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

rootProject.name = "DemoClean"
include(":app")