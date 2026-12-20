package dev.purrsi.gram.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

/** SDK levels from `REQUIREMENTS.md` §3. Ask the owner before changing any of them. */
object PurrsiAndroid {
    const val COMPILE_SDK = 37
    const val COMPILE_SDK_MINOR = 1
    const val TARGET_SDK = 36
    const val MIN_SDK = 26
    const val NAMESPACE_ROOT = "dev.purrsi.gram"

    /**
     * Default SDK of Robolectric unit tests. Robolectric's runtimes for API 35+ are Java 21 bytecode,
     * while the build and CI use JDK 17 (`REQUIREMENTS.md` §3), so tests run on the newest API that
     * Java 17 can load. Tests that need a newer API set `@Config(sdk = ...)` and require JDK 21.
     */
    const val ROBOLECTRIC_SDK = 34
    val JAVA_VERSION = JavaVersion.VERSION_17
    val JVM_TARGET = JvmTarget.JVM_17
}

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

/** `:core:ui` → `dev.purrsi.gram.core.ui`, matching the package naming rule in `docs/ARCHITECTURE.md`. */
internal val Project.purrsiNamespace: String
    get() = PurrsiAndroid.NAMESPACE_ROOT + path.replace(':', '.').replace('-', '_')

internal fun Project.configureKotlinAndroid(extension: CommonExtension) {
    configureAndroidCompilation(extension)
    extension.testOptions.unitTests.all { it.useJUnitPlatform() }
    configureJUnit()
}

/** SDK levels and JVM target without the unit test setup, for `com.android.test` modules (they have no unit tests). */
internal fun Project.configureAndroidCompilation(extension: CommonExtension) {
    extension.apply {
        compileSdk = PurrsiAndroid.COMPILE_SDK
        compileSdkMinor = PurrsiAndroid.COMPILE_SDK_MINOR
        defaultConfig.minSdk = PurrsiAndroid.MIN_SDK
        compileOptions.sourceCompatibility = PurrsiAndroid.JAVA_VERSION
        compileOptions.targetCompatibility = PurrsiAndroid.JAVA_VERSION
    }
    tasks.withType<KotlinJvmCompile>().configureEach {
        compilerOptions.jvmTarget.set(PurrsiAndroid.JVM_TARGET)
    }
}

internal fun Project.configureKotlinJvm() {
    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = PurrsiAndroid.JAVA_VERSION
        targetCompatibility = PurrsiAndroid.JAVA_VERSION
    }
    extensions.configure<KotlinJvmProjectExtension> {
        compilerOptions.jvmTarget.set(PurrsiAndroid.JVM_TARGET)
    }
    tasks.withType<Test>().configureEach { useJUnitPlatform() }
    configureJUnit()
}

private fun Project.configureJUnit() {
    dependencies {
        "testImplementation"(platform(libs.findLibrary("junit-bom").get()))
        "testImplementation"(libs.findLibrary("junit-jupiter").get())
        "testRuntimeOnly"(libs.findLibrary("junit-platform-launcher").get())
    }
}
