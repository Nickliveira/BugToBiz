package com.example.bugtobiz.ui.state

import com.example.bugtobiz.model.CatalogState
import com.example.bugtobiz.model.LoadFailure
import com.example.bugtobiz.model.Opportunity

/** Estados que toda tela baseada no catálogo precisa representar. */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Error(val failure: LoadFailure) : UiState<Nothing>
    data object Empty : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
}

/**
 * Converte o estado do catálogo no estado de uma tela.
 *
 * [toContent] monta o conteúdo da tela a partir das oportunidades carregadas;
 * quando retorna `null`, não há nada para mostrar e o estado vira [UiState.Empty].
 */
inline fun <T : Any> CatalogState.toUiState(toContent: (List<Opportunity>) -> T?): UiState<T> =
    when (this) {
        CatalogState.Loading -> UiState.Loading
        is CatalogState.Failed -> UiState.Error(reason)
        is CatalogState.Loaded -> toContent(opportunities)?.let { UiState.Success(it) } ?: UiState.Empty
    }
