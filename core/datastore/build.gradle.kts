// The app's settings on the device, in one Preferences DataStore file (docs/ARCHITECTURE.md, Settings).
plugins {
    alias(libs.plugins.purrsi.android.library)
    alias(libs.plugins.purrsi.android.hilt)
    // Kotlin warnings fail the build here (docs/audit/v1-readiness.md).
    alias(libs.plugins.purrsi.kotlin.warnings)
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.domain)
    implementation(libs.androidx.datastore.preferences)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
