package com.example.bugtobiz.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Destinos do app. São `@Serializable` para que o Navigation 3 consiga salvar
 * e restaurar a pilha de navegação (ex.: ao girar a tela ou recriar o processo).
 */
@Serializable
sealed interface Route : NavKey {

    @Serializable
    data object Board : Route

    @Serializable
    data class Detail(val opportunityId: String) : Route

    @Serializable
    data object Investigations : Route
}
