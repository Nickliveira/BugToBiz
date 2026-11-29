package com.example.bugtobiz.ui.board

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BoardContent(
    val totalCount: Int,
    val investigatingCount: Int,
    val categories: List<String>,
    /** Categoria filtrada; `null` significa "Todas". */
    val selectedCategory: String?,
    val opportunities: List<OpportunityItem>,
)

class BoardViewModel(
    private val repository: OpportunityRepository,
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<String?>(null)

    val uiState: StateFlow<UiState<BoardContent>> = combine(
        repository.catalog,
        repository.investigatingIds,
        selectedCategory,
    ) { catalog, investigatingIds, category ->
        catalog.toUiState { opportunities -> opportunities.toBoardContent(investigatingIds, category) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
    )

    init {
        viewModelScope.launch { repository.loadCatalog() }
    }

    fun onCategorySelected(category: String?) {
        selectedCategory.value = category
    }

    fun onRefresh() {
        viewModelScope.launch { repository.loadCatalog(forceRefresh = true) }
    }

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L

        val Factory = viewModelFactory {
            initializer { BoardViewModel(appContainer().opportunityRepository) }
        }
    }
}

/** Retorna `null` quando o catálogo está vazio, o que leva ao estado vazio da tela. */
private fun List<Opportunity>.toBoardContent(
    investigatingIds: Set<String>,
    requestedCategory: String?,
): BoardContent? {
    if (isEmpty()) return null

    val categories = map { it.category }.distinct()
    // Se a categoria escolhida deixou de existir após atualizar, volta para "Todas".
    val category = requestedCategory?.takeIf { it in categories }
    val visible = if (category == null) this else filter { it.category == category }

    return BoardContent(
        totalCount = size,
        investigatingCount = count { it.id in investigatingIds },
        categories = categories,
        selectedCategory = category,
        opportunities = visible.map { OpportunityItem(it, isInvestigating = it.id in investigatingIds) },
    )
}
