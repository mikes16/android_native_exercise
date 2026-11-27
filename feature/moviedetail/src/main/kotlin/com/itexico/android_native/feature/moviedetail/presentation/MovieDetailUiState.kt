package com.itexico.android_native.feature.moviedetail.presentation

import com.itexico.android_native.core.common.result.AppError
import com.itexico.android_native.feature.moviedetail.domain.model.MovieDetail

/** The detail screen is always in exactly one of these states. */
internal sealed interface MovieDetailUiState {
    data object Loading : MovieDetailUiState
    data class Error(val error: AppError) : MovieDetailUiState
    data class Success(val movie: MovieDetail) : MovieDetailUiState
}
