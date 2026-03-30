package ru.fefu.spacex.di

import android.content.Context
import androidx.room.Room
import ru.fefu.spacex.data.local.dao.FavoriteLaunchDao
import ru.fefu.spacex.data.local.db.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {

        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "spacex_db"
        ).build()
    }

    @Provides
    fun provideFavoriteLaunchDao(
        db: AppDatabase
    ): FavoriteLaunchDao {
        return db.favoriteLaunchDao()
    }
}