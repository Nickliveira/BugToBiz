package com.example.bugtobiz.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bugtobiz.data.OpportunityRepository
import com.example.bugtobiz.di.appContainer
import com.example.bugtobiz.model.Opportunity
import com.example.bugtobiz.ui.state.UiState
import com.example.bugtobiz.ui.state.toUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailContent(
    val opportunity: Opportunity,
    val isInvestigating: Boolean,
)

/**
 * Estado da tela de detalhes de uma oportunidade.
 *
 * Se o ID não existir no catálogo, o estado é [UiState.Empty] ("não encontrada").
 */
class DetailViewModel(
    private val opportunityId: String,
    private val repository: OpportunityRepository,
) : ViewModel() {

    val uiState: StateFlow<UiState<DetailContent>> = combine(
        repository.catalog,
        repository.investigatingIds,
    ) { catalog, investigatingIds ->
        catalog.toUiState { opportunities ->
            opportunities
                .firstOrNull { it.id == opportunityId }
                ?.let { DetailContent(it, isInvestigating = it.id in investigatingIds) }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
    )

    init {
        // Normalmente o catálogo já está em memória. Se o app foi recriado direto
        // nesta tela, ele é baixado novamente.
        viewModelScope.launch { repository.loadCatalog() }
    }

    fun onToggleInvestigation() {
        repository.toggleInvestigation(opportunityId)
    }

    fun onRetry() {
        viewModelScope.launch { repository.loadCatalog(forceRefresh = true) }
    }

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L

        fun factory(opportunityId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { DetailViewModel(opportunityId, appContainer().opportunityRepository) }
        }
    }
}
