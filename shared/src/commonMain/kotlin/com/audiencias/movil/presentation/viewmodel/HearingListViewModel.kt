package com.audiencias.movil.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.audiencias.movil.domain.model.Hearing
import com.audiencias.movil.domain.model.HearingStatus
import com.audiencias.movil.domain.repository.HearingRepository
import com.audiencias.movil.presentation.state.HearingListUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class HearingListViewModel(
    private val repository: HearingRepository,
) : ViewModel() {

    // Texto y filtro como estado de Compose: se actualiza de forma sincrónica
    // y evita que el cursor del TextField "salte" al escribir.
    var query by mutableStateOf("")
        private set

    var statusFilter by mutableStateOf(HearingStatus.ALL)
        private set

    // Navegación Master-Detail sin dependencias externas:
    // si es null se muestra la lista; si tiene valor, el detalle.
    var selectedHearing by mutableStateOf<Hearing?>(null)
        private set

    // Cada incremento vuelve a ejecutar la consulta (botón "Reintentar").
    private val retryTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class) // flatMapLatest
    val uiState: StateFlow<HearingListUiState> = combine(
        snapshotFlow { query },
        snapshotFlow { statusFilter },
        retryTrigger,
    ) { query, status, _ -> query to status }
        .flatMapLatest { (query, status) ->
            // flatMapLatest cancela la búsqueda anterior cuando cambia
            // el texto o el filtro: evita resultados obsoletos.
            repository.searchHearings(query, status)
                .map { hearings ->
                    if (hearings.isEmpty()) {
                        HearingListUiState.Empty
                    } else {
                        HearingListUiState.Success(hearings)
                    }
                }
                .catch { error ->
                    emit(HearingListUiState.Error(error.message ?: "No se pudieron cargar las audiencias"))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HearingListUiState.Loading,
        )

    fun onQueryChange(newQuery: String) {
        query = newQuery
    }

    fun onStatusFilterChange(newStatus: String) {
        statusFilter = newStatus
    }

    fun clearFilters() {
        query = ""
        statusFilter = HearingStatus.ALL
    }

    fun retry() {
        retryTrigger.update { it + 1 }
    }

    fun onHearingSelected(hearing: Hearing) {
        selectedHearing = hearing
    }

    fun onBack() {
        selectedHearing = null
    }
}
