package ru.fefu.spacex.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import ru.fefu.spacex.data.local.dao.FavoriteLaunchDao
import ru.fefu.spacex.data.local.entity.FavoriteLaunchEntity
import ru.fefu.spacex.data.remote.SpaceXApi
import ru.fefu.spacex.data.remote.dto.LaunchDto
import ru.fefu.spacex.data.remote.dto.LaunchQuery
import ru.fefu.spacex.data.remote.dto.QueryOptions
import ru.fefu.spacex.domain.model.Launch
import ru.fefu.spacex.domain.repository.LaunchRepository
import javax.inject.Inject

class LaunchRepositoryImpl @Inject constructor(
    private val api: SpaceXApi,
    private val favoriteDao: FavoriteLaunchDao
) : LaunchRepository {

    override fun observeLaunches(): Flow<Result<List<Launch>>> = flow {
        emit(runCatching { fetchLaunches() })
    }.catch { e ->
        emit(Result.failure(e))
    }

    override fun observeFavoriteIds(): Flow<Set<String>> {
        return favoriteDao.observeFavorites()
            .map { entities -> entities.map { it.launchId }.toSet() }
    }

    override fun observeFavoriteLaunches(): Flow<Result<List<Launch>>> {
        return combine(observeLaunches(), observeFavoriteIds()) { launchesResult, favoriteIds ->
            launchesResult.mapCatching { launches ->
                launches
                    .filter { it.id in favoriteIds }
                    .map { it.copy(isFavorite = true) }
            }
        }
    }

    override suspend fun getLaunches(): Result<List<Launch>> {
        return runCatching { fetchLaunches() }
    }

    override suspend fun getLaunchById(id: String): Result<Launch> {
        return runCatching { api.getLaunchById(id).toDomain() }
    }

    override suspend fun addFavorite(id: String) {
        favoriteDao.addFavorite(FavoriteLaunchEntity(id))
    }

    override suspend fun removeFavorite(id: String) {
        favoriteDao.removeFavorite(id)
    }

    override suspend fun isFavorite(id: String): Boolean {
        return favoriteDao.isFavorite(id)
    }

    override suspend fun getAllFavoriteIds(): Set<String> {
        return favoriteDao.getFavorites().map { it.launchId }.toSet()
    }

    override suspend fun getFavoriteLaunches(): Result<List<Launch>> {
        val favoriteIds = getAllFavoriteIds()
        if (favoriteIds.isEmpty()) return Result.success(emptyList())

        return getLaunches().mapCatching { launches ->
            launches
                .filter { it.id in favoriteIds }
                .map { it.copy(isFavorite = true) }
        }
    }

    private suspend fun fetchLaunches(): List<Launch> {
        val response = api.queryLaunches(
            LaunchQuery(options = QueryOptions(limit = 20))
        )
        return response.docs.map { it.toDomain() }
    }

    private fun LaunchDto.toDomain(): Launch = Launch(
        id = id,
        name = name,
        date = dateUtc,
        success = success
    )
}