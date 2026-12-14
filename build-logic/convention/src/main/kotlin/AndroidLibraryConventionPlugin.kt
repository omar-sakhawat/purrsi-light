import com.android.build.api.dsl.LibraryExtension
import dev.purrsi.gram.buildlogic.PurrsiAndroid
import dev.purrsi.gram.buildlogic.configureKotlinAndroid
import dev.purrsi.gram.buildlogic.purrsiNamespace
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "com.android.library")
            apply(plugin = "purrsi.android.lint")
            apply(plugin = "purrsi.detekt")
            apply(plugin = "purrsi.ktlint")

            extensions.configure<LibraryExtension> {
                configureKotlinAndroid(this)
                namespace = purrsiNamespace
                testOptions.targetSdk = PurrsiAndroid.TARGET_SDK
                lint.targetSdk = PurrsiAndroid.TARGET_SDK
            }
        }
    }
}
