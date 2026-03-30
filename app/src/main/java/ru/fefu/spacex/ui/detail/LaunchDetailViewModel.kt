package ru.fefu.spacex.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import ru.fefu.spacex.domain.model.Launch
import ru.fefu.spacex.domain.repository.LaunchRepository
import ru.fefu.spacex.ui.common.ErrorMapper
import ru.fefu.spacex.ui.state.UiState
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class LaunchDetailViewModel @Inject constructor(
    private val repository: LaunchRepository
) : ViewModel() {

    private val launchIdFlow = MutableStateFlow<String?>(null)

    val state: StateFlow<UiState<Launch>> = launchIdFlow
        .filterNotNull()
        .distinctUntilChanged()
        .flatMapLatest { id ->
            flow {
                emit(UiState.Loading)
                emit(
                    repository.getLaunchById(id).fold(
                        onSuccess = { launch -> UiState.Content(launch) },
                        onFailure = { e -> UiState.Error(ErrorMapper.mapErrorToString(e)) }
                    )
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(3000),
            initialValue = UiState.Loading
        )

    val isFavorite: StateFlow<Boolean> = combine(
        launchIdFlow.filterNotNull().distinctUntilChanged(),
        repository.observeFavoriteIds()
    ) { id, favoriteIds ->
        id in favoriteIds
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(3000),
        initialValue = false
    )

    fun load(id: String) {
        launchIdFlow.value = id
    }

    fun toggleFavorite() {
        val id = launchIdFlow.value ?: return
        viewModelScope.launch {
            if (repository.isFavorite(id)) {
                repository.removeFavorite(id)
            } else {
                repository.addFavorite(id)
            }
        }
    }
}