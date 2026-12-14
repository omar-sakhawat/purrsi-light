plugins {
    alias(libs.plugins.purrsi.android.library)
    // Kotlin warnings fail the build here (docs/audit/v1-readiness.md).
    alias(libs.plugins.purrsi.kotlin.warnings)
    alias(libs.plugins.purrsi.android.hilt)
    // TDLib AAR as an `api` dependency (fetched from the pinned GitHub release) and `./gradlew fetchTdlib`.
    alias(libs.plugins.purrsi.tdlib)
}

dependencies {
    api(projects.core.common)

    testImplementation(projects.core.testing)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
