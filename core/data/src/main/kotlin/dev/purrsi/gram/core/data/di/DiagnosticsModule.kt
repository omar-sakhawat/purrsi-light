package dev.purrsi.gram.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.data.diagnostics.AndroidDiagnosticsRepository
import dev.purrsi.gram.core.domain.repository.DiagnosticsRepository

/** The feedback report's data (`docs/TESTING_GUIDE.md`); the crash recorder injects itself. */
@Module
@InstallIn(SingletonComponent::class)
interface DiagnosticsModule {
    @Binds
    fun diagnosticsRepository(repository: AndroidDiagnosticsRepository): DiagnosticsRepository
}
