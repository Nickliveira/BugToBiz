package com.example.bugtobiz.ui.investigations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bugtobiz.data.OpportunityRepository
import com.example.bugtobiz.di.appContainer
import com.example.bugtobiz.model.Opportunity
import com.example.bugtobiz.ui.state.OpportunityItem
import com.example.bugtobiz.ui.state.UiState
import com.example.bugtobiz.ui.state.toUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class InvestigationsContent(
    val items: List<OpportunityItem>,
    /** Soma dos prazos conhecidos; `null` quando nenhuma ideia tem prazo estimado. */
    val totalEstimatedWeeks: Int?,
    val missingEstimateCount: Int,
)

class InvestigationsViewModel(
    private val repository: OpportunityRepository,
) : ViewModel() {

    val uiState: StateFlow<UiState<InvestigationsContent>> = combine(
        repository.catalog,
        repository.investigatingIds,
    ) { catalog, investigatingIds ->
        catalog.toUiState { opportunities ->
            opportunities
                .filter { it.id in investigatingIds }
                .takeIf { it.isNotEmpty() }
                ?.toInvestigationsContent()
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
    )

    init {
        viewModelScope.launch { repository.loadCatalog() }
    }

    fun onRemove(opportunityId: String) {
        repository.toggleInvestigation(opportunityId)
    }

    fun onRetry() {
        viewModelScope.launch { repository.loadCatalog(forceRefresh = true) }
    }

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L

        val Factory = viewModelFactory {
            initializer { InvestigationsViewModel(appContainer().opportunityRepository) }
        }
    }
}

private fun List<Opportunity>.toInvestigationsContent(): InvestigationsContent {
    val knownEstimates = mapNotNull { it.estimatedWeeks }
    return InvestigationsContent(
        items = map { OpportunityItem(it, isInvestigating = true) },
        totalEstimatedWeeks = knownEstimates.takeIf { it.isNotEmpty() }?.sum(),
        missingEstimateCount = size - knownEstimates.size,
    )
}
