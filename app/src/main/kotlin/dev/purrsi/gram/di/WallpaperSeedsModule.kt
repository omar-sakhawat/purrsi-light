package dev.purrsi.gram.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.domain.repository.FillSeeds
import dev.purrsi.gram.core.ui.theme.WallpaperFillSeeds

/** A fill wallpaper's seed for the data layer, from `core:ui`'s port of Material Color Utilities. */
@Module
@InstallIn(SingletonComponent::class)
object WallpaperSeedsModule {
    @Provides
    fun fillSeeds(): FillSeeds = WallpaperFillSeeds
}
