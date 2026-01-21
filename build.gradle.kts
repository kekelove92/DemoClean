/*
 * build.gradle.kts (Project-level)
 * 
 * Purpose: Root build configuration for the entire project
 * Layer: Build Configuration
 * 
 * This file declares plugins used across all modules:
 * - Android Application plugin for app module
 * - Kotlin Android plugin for Kotlin support
 * - Compose Compiler plugin for Jetpack Compose
 * 
 * Design Rationale:
 * - Centralized plugin version management
 * - Using latest stable versions for Android development
 * - Kotlin 1.9.0+ required for Compose compiler plugin
 */

plugins {
    id("com.android.application") version "8.2.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.0" apply false
}