package ru.fefu.spacex.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import ru.fefu.spacex.data.local.entity.FavoriteLaunchEntity

@Dao
interface FavoriteLaunchDao {

    @Query("SELECT * FROM favorite_launches")
    fun observeFavorites(): Flow<List<FavoriteLaunchEntity>>

    @Query("SELECT * FROM favorite_launches")
    suspend fun getFavorites(): List<FavoriteLaunchEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(entity: FavoriteLaunchEntity)

    @Query("DELETE FROM favorite_launches WHERE launchId = :id")
    suspend fun removeFavorite(id: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_launches WHERE launchId = :id)")
    suspend fun isFavorite(id: String): Boolean
}