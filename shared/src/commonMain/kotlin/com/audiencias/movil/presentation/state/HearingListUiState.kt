package com.audiencias.movil.presentation.state

import com.audiencias.movil.domain.model.Hearing

sealed interface HearingListUiState {
    data object Loading : HearingListUiState
    data class Success(val hearings: List<Hearing>) : HearingListUiState
    data object Empty : HearingListUiState
    data class Error(val message: String) : HearingListUiState
}
