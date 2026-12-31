package plugin.library

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import util.ProjectConstants.KSP
import util.alias
import util.implementation
import util.libs

class HiltPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                alias(libs.plugins.hilt)
                alias(libs.plugins.ksp)
            }

            // TODO: Remove kotlin-metadata-jvm override once Hilt natively supports the current Kotlin metadata version.
            val currentHiltVersion = libs.versions.hilt.asProvider().get()
            if (currentHiltVersion != WORKAROUND_HILT_VERSION &&
                !rootProject.extensions.extraProperties.has(WORKAROUND_WARNED_KEY)
            ) {
                rootProject.extensions.extraProperties.set(WORKAROUND_WARNED_KEY, true)
                logger.warn(
                    "Hilt was updated to $currentHiltVersion. Check if the temporary " +
                        "kotlin-metadata-jvm workaround in HiltPlugin and libs.versions.toml " +
                        "can now be removed."
                )
            }

            dependencies {
                implementation(libs.hilt.android.get())
                implementation(libs.hilt.navigation.get())
                implementation(libs.hilt.work.get())
                add(KSP, libs.hilt.compiler.google.get())
                add(KSP, libs.hilt.compiler.ext.get())
                add(KSP, libs.kotlin.metadata.jvm.get())
            }
        }
    }

    private companion object {
        const val WORKAROUND_HILT_VERSION = "2.61"
        const val WORKAROUND_WARNED_KEY = "hiltKotlinMetadataWorkaroundWarned"
    }
}