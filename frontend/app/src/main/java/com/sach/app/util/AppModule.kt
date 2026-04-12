package com.sach.app.util

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Hilt DI Module.
 *
 * Currently, all dependencies use constructor injection via @Inject:
 * - PreferencesManager
 * - AuthRepository, CaseRepository, EarningsRepository
 *
 * This module is a placeholder for future bindings (e.g., Retrofit, Room DAOs).
 *
 * TODO: Add API service bindings when backend is ready:
 *   @Provides @Singleton
 *   fun provideApiService(): SachApiService { ... }
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    // Constructor-injected classes don't need explicit providers.
    // Add bindings here when you introduce interfaces or external dependencies.
}
