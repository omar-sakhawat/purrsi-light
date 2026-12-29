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
 * [AppIconRepository] on the launcher aliases declared by the app manifest. The enabled alias survives process and
 * launcher restarts. A switch enables the new alias before disabling the previous one, so the launcher is never left
 * without an entry, and uses [PackageManager.DONT_KILL_APP] so changing the icon does not close the app.
 */
@Singleton
class PackageAppIconRepository internal constructor(
    private val isEnabled: (AppIcon) -> Boolean,
    private val setEnabled: (AppIcon, Boolean) -> Unit,
) : AppIconRepository {
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) : this(
        isEnabled = { icon -> context.isLauncherAliasEnabled(icon) },
        setEnabled = { icon, enabled -> context.setLauncherAliasEnabled(icon, enabled) },
    )

    private val chosen = MutableStateFlow(readCurrent())

    override val current: Flow<AppIcon> = chosen.asStateFlow()

    override suspend fun choose(icon: AppIcon): Outcome<Unit> {
        if (icon == chosen.value) return Outcome.Success(Unit)

        return try {
            setEnabled(icon, true)
            AppIcon.entries.filterNot { it == icon }.forEach { setEnabled(it, false) }
            chosen.value = icon
            Outcome.Success(Unit)
        } catch (error: IllegalArgumentException) {
            iconChangeFailure(error)
        } catch (error: SecurityException) {
            iconChangeFailure(error)
        }
    }

    /** The enabled manifest alias, or [AppIcon.Default] when component state cannot be read. */
    private fun readCurrent(): AppIcon =
        try {
            AppIcon.entries.firstOrNull(isEnabled) ?: AppIcon.Default
        } catch (_: IllegalArgumentException) {
            AppIcon.Default
        } catch (_: SecurityException) {
            AppIcon.Default
        }

    private fun iconChangeFailure(error: RuntimeException): Outcome.Failure =
        Outcome.Failure(DomainError.Unknown(code = 0, message = "Launcher icon not changed: ${error.message}"))
}

/** Whether [icon]'s launcher alias is effectively enabled, including the manifest-default alias. */
private fun Context.isLauncherAliasEnabled(icon: AppIcon): Boolean =
    when (packageManager.getComponentEnabledSetting(launcherComponent(icon))) {
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
        PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> icon == AppIcon.Default
        else -> false
    }

/** Enables or disables [icon]'s launcher alias without killing this app. */
private fun Context.setLauncherAliasEnabled(
    icon: AppIcon,
    enabled: Boolean,
) {
    packageManager.setComponentEnabledSetting(
        launcherComponent(icon),
        if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        },
        PackageManager.DONT_KILL_APP,
    )
}

/**
 * The manifest alias for [icon]; relative alias names resolve against the app namespace, not an application-id suffix.
 */
private fun Context.launcherComponent(icon: AppIcon): ComponentName =
    ComponentName(packageName, "$MANIFEST_PACKAGE.launcher.Launcher${icon.name}")

private const val MANIFEST_PACKAGE = "dev.purrsi.gram"
