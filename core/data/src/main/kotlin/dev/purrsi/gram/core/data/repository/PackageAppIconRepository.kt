package dev.purrsi.gram.core.data.repository

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.AppIcon
import dev.purrsi.gram.core.domain.repository.AppIconRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [AppIconRepository] on the launcher aliases of the manifest (`LauncherDefault`, `LauncherGold`, …; the owner's
 * 2026-12-24 order): the enabled alias is the icon in use, read from [PackageManager] so the choice survives
 * restarts and reinstalls of the launcher. Choosing enables the new alias before disabling the one before, so the
 * launcher is never left with none; the app itself stays alive (`DONT_KILL_APP`).
 */
@Singleton
class PackageAppIconRepository
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : AppIconRepository {
        private val chosen = MutableStateFlow(readCurrent())

        override val current: Flow<AppIcon> = chosen.asStateFlow()

        override suspend fun choose(icon: AppIcon): Outcome<Unit> {
            val packageManager = context.packageManager
            return try {
                packageManager.setComponentEnabledSetting(
                    componentOf(icon),
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP,
                )
                AppIcon.entries
                    .filterNot { it == icon }
                    .forEach { other ->
                        packageManager.setComponentEnabledSetting(
                            componentOf(other),
                            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                            PackageManager.DONT_KILL_APP,
                        )
                    }
                chosen.value = icon
                Outcome.Success(Unit)
            } catch (error: IllegalArgumentException) {
                Outcome.Failure(DomainError.Unknown(code = 0, message = "Launcher icon not changed: ${error.message}"))
            } catch (error: SecurityException) {
                Outcome.Failure(DomainError.Unknown(code = 0, message = "Launcher icon not changed: ${error.message}"))
            }
        }

        /**
         * The alias of [icon] in the manifest: the class name is the manifest's, resolved against the namespace
         * ([MANIFEST_PACKAGE], never the applicationId, which debug builds suffix), in the installed package.
         */
        private fun componentOf(icon: AppIcon): ComponentName =
            ComponentName(context.packageName, "$MANIFEST_PACKAGE.launcher.Launcher${icon.name}")

        /** The icon whose alias is enabled now; [AppIcon.Default] when none reads as enabled. */
        private fun readCurrent(): AppIcon =
            AppIcon.entries.firstOrNull { icon ->
                val state = context.packageManager.getComponentEnabledSetting(componentOf(icon))
                when (icon) {
                    AppIcon.Default -> {
                        state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT ||
                            state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    }

                    else -> {
                        state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    }
                }
            } ?: AppIcon.Default

        private companion object {
            /** The manifest's namespace, against which its relative class names resolve. */
            const val MANIFEST_PACKAGE = "dev.purrsi.gram"
        }
    }
