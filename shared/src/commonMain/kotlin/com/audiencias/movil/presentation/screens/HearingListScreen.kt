package com.audiencias.movil.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.audiencias.movil.domain.model.Hearing
import com.audiencias.movil.domain.model.HearingStatus
import com.audiencias.movil.presentation.components.HearingCard
import com.audiencias.movil.presentation.components.WeatherCard
import com.audiencias.movil.presentation.state.HearingListUiState
import com.audiencias.movil.presentation.viewmodel.HearingListViewModel
import com.audiencias.movil.resources.Res
import com.audiencias.movil.resources.ic_close
import com.audiencias.movil.resources.ic_search
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Pantalla con estado: obtiene el ViewModel de Koin y decide entre
 * la lista (Master) y el detalle (Detail).
 */
@Composable
fun HearingListScreen(viewModel: HearingListViewModel = koinViewModel()) {
    val selected = viewModel.selectedHearing

    if (selected != null) {
        HearingDetailScreen(hearing = selected, onBack = viewModel::onBack)
        return
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HearingListContent(
        uiState = uiState,
        query = viewModel.query,
        statusFilter = viewModel.statusFilter,
        onQueryChange = viewModel::onQueryChange,
        onStatusFilterChange = viewModel::onStatusFilterChange,
        onClearFilters = viewModel::clearFilters,
        onRetry = viewModel::retry,
        onHearingClick = viewModel::onHearingSelected,
    )
}

/**
 * UI sin estado: solo dibuja lo que recibe y reporta eventos.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HearingListContent(
    uiState: HearingListUiState,
    query: String,
    statusFilter: String,
    onQueryChange: (String) -> Unit,
    onStatusFilterChange: (String) -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    onHearingClick: (Hearing) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "Audiencias Móvil",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Agenda judicial · Cochabamba",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            WeatherCard()
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar por código, juzgado o sala") },
                leadingIcon = {
                    Icon(
                        painter = painterResource(Res.drawable.ic_search),
                        contentDescription = "Buscar",
                    )
                },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_close),
                                contentDescription = "Limpiar búsqueda",
                            )
                        }
                    }
                } else {
                    null
                },
                singleLine = true,
            )

            Spacer(Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                HearingStatus.filters.forEach { status ->
                    FilterChip(
                        selected = statusFilter == status,
                        onClick = { onStatusFilterChange(status) },
                        label = { Text(status) },
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        when (val state = uiState) {
            HearingListUiState.Loading -> CenteredContent {
                CircularProgressIndicator()
            }

            HearingListUiState.Empty -> CenteredContent {
                Text(
                    text = "No se encontraron audiencias con esos filtros.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onClearFilters) {
                    Text("Restablecer filtros")
                }
            }

            is HearingListUiState.Error -> CenteredContent {
                Text(
                    text = "No se pudieron cargar las audiencias",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onRetry) {
                    Text("Reintentar")
                }
            }

            is HearingListUiState.Success -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.hearings, key = { it.id }) { hearing ->
                    HearingCard(
                        hearing = hearing,
                        onClick = { onHearingClick(hearing) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CenteredContent(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        content()
    }
}
