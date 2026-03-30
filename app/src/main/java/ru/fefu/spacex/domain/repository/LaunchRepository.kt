package ru.fefu.spacex.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.fefu.spacex.domain.model.Launch

interface LaunchRepository {
    fun observeLaunches(): Flow<Result<List<Launch>>>
    fun observeFavoriteIds(): Flow<Set<String>>
    fun observeFavoriteLaunches(): Flow<Result<List<Launch>>>

    suspend fun getLaunches(): Result<List<Launch>>
    suspend fun getLaunchById(id: String): Result<Launch>
    suspend fun addFavorite(id: String)
    suspend fun removeFavorite(id: String)
    suspend fun isFavorite(id: String): Boolean
    suspend fun getAllFavoriteIds(): Set<String>
    suspend fun getFavoriteLaunches(): Result<List<Launch>>
}
