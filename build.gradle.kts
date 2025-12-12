plugins {
    // Firebase Google Services Plugin (Version consolidated here)
    id("com.google.gms.google-services") version "4.4.4" apply false

    // **CRITICAL FIX: ADDING HILT PLUGIN DECLARATION**
    id("com.google.dagger.hilt.android") version "2.50" apply false

    // Other existing plugins
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
}