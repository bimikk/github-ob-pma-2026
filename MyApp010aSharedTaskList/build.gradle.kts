// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    // Firebase – plugin načte app/google-services.json (zde jen deklarace, apply false)
    alias(libs.plugins.google.services) apply false
}