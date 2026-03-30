package ru.fefu.spacex.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import ru.fefu.spacex.domain.model.Launch
import ru.fefu.spacex.domain.repository.LaunchRepository
import ru.fefu.spacex.ui.common.ErrorMapper
import ru.fefu.spacex.ui.state.UiState
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class LaunchListViewModel @Inject constructor(
    private val repository: LaunchRepository
) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")
    val searchQuery: StateFlow<String> = searchQueryFlow

    private val refreshRequests = MutableSharedFlow<Unit>(
        replay = 1,
        extraBufferCapacity = 1
    )

    private val launchesResultFlow = refreshRequests
        .onStart { emit(Unit) }
        .flatMapLatest { repository.observeLaunches() }

    private val favoriteIdsFlow = repository.observeFavoriteIds()

    val state: StateFlow<UiState<List<Launch>>> = combine(
        launchesResultFlow,
        searchQueryFlow.debounce(300).distinctUntilChanged(),
        favoriteIdsFlow
    ) { launchesResult, query, favoriteIds ->
        launchesResult.fold(
            onSuccess = { launches ->
                val filtered = launches
                    .filter { launch ->
                        query.isBlank() || launch.name.contains(query, ignoreCase = true)
                    }
                    .map { launch ->
                        launch.copy(isFavorite = launch.id in favoriteIds)
                    }

                if (launches.isEmpty()) {
                    UiState.Empty
                } else {
                    UiState.Content(filtered)
                }
            },
            onFailure = { e ->
                UiState.Error(ErrorMapper.mapErrorToString(e))
            }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(3000),
        initialValue = UiState.Loading
    )

    fun onSearchQueryChanged(query: String) {
        searchQueryFlow.value = query
    }

    fun refresh() {
        viewModelScope.launch {
            refreshRequests.emit(Unit)
        }
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch {
            if (repository.isFavorite(id)) {
                repository.removeFavorite(id)
            } else {
                repository.addFavorite(id)
            }
        }
    }
}