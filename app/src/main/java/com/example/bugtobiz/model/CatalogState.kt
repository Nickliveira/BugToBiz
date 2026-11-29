package com.example.bugtobiz.model

/** Situação do carregamento do catálogo de oportunidades. */
sealed interface CatalogState {
    data object Loading : CatalogState
    data class Loaded(val opportunities: List<Opportunity>) : CatalogState
    data class Failed(val reason: LoadFailure) : CatalogState
}

/** Motivos de falha que a interface sabe explicar ao usuário. */
enum class LoadFailure {
    /** Sem internet, servidor inalcançável ou tempo esgotado. */
    NoConnection,

    /** O servidor respondeu com um código de erro HTTP. */
    Server,

    /** A resposta chegou, mas o JSON não tem o formato esperado. */
    InvalidData,
}
