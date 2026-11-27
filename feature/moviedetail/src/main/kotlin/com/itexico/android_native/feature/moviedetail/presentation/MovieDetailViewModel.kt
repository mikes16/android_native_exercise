package com.itexico.android_native.feature.moviedetail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itexico.android_native.core.common.result.AppResult
import com.itexico.android_native.feature.moviedetail.domain.usecase.GetMovieDetailUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Loads the details of one movie. The id comes from the navigation key and is passed with
 * assisted injection, so it is a constructor argument instead of being read from a SavedStateHandle.
 */
@HiltViewModel(assistedFactory = MovieDetailViewModel.Factory::class)
internal class MovieDetailViewModel @AssistedInject constructor(
    @Assisted private val movieId: Int,
    private val getMovieDetail: GetMovieDetailUseCase,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(movieId: Int): MovieDetailViewModel
    }

    private val _uiState = MutableStateFlow<MovieDetailUiState>(MovieDetailUiState.Loading)
    val uiState: StateFlow<MovieDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun onRetry() = load()

    private fun load() {
        loadJob?.cancel()
        _uiState.value = MovieDetailUiState.Loading
        loadJob = viewModelScope.launch {
            _uiState.value = when (val result = getMovieDetail(movieId)) {
                is AppResult.Success -> MovieDetailUiState.Success(result.data)
                is AppResult.Failure -> MovieDetailUiState.Error(result.error)
            }
        }
    }
}
