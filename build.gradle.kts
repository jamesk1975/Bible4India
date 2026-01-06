// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    //alias(androidx.navigation.safeargs.kotlin)
    //classpath(libs.navigation.safe.args.gradle.plugin)
}
buildscript { // Add this block if it doesn't exist
    repositories {
        google()
    }
    dependencies {
        // Make sure you have your navigation version defined,
        // either directly or through libs.versions.toml
        // For example, if using libs.versions.toml and you have 'navigationFragment' version:
        // val nav_version = libs.versions.navigationFragment.get()

        // Or define it directly:
        val nav_version = "2.9.0" // Use the same version as your other navigation dependencies
        classpath("androidx.navigation:navigation-safe-args-gradle-plugin:$nav_version")
    }
}