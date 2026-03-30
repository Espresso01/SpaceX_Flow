package ru.fefu.spacex.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import ru.fefu.spacex.data.local.dao.FavoriteLaunchDao
import ru.fefu.spacex.data.local.entity.FavoriteLaunchEntity

@Database(
    entities = [FavoriteLaunchEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun favoriteLaunchDao(): FavoriteLaunchDao

}