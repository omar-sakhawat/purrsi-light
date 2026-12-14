package dev.purrsi.gram.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.common.ApplicationScope
import dev.purrsi.gram.core.common.Dispatcher
import dev.purrsi.gram.core.common.PurrsiDispatchers.Default
import dev.purrsi.gram.core.common.PurrsiDispatchers.IO
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * The `@Dispatcher` and `@ApplicationScope` bindings (`docs/ARCHITECTURE.md`, Threading). Here rather than next to
 * the qualifiers in `:core:common`, a plain JVM module without Hilt's Gradle plugin and KSP; `:app` assembles the DI
 * graph anyway.
 */
@Module
@InstallIn(SingletonComponent::class)
object DispatchersModule {
    // This is where dispatchers get injected from.
    @Suppress("InjectDispatcher")
    @Provides
    @Dispatcher(Default)
    fun defaultDispatcher(): CoroutineDispatcher = Dispatchers.Default

    // This is where dispatchers get injected from.
    @Suppress("InjectDispatcher")
    @Provides
    @Dispatcher(IO)
    fun ioDispatcher(): CoroutineDispatcher = Dispatchers.IO

    /** Lives as long as the process; one failing collector does not cancel the others. */
    @Provides
    @Singleton
    @ApplicationScope
    fun applicationScope(
        @Dispatcher(Default) dispatcher: CoroutineDispatcher,
    ): CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher)
}
