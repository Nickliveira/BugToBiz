package com.example.bugtobiz.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.bugtobiz.ui.board.BoardRoute
import com.example.bugtobiz.ui.detail.DetailRoute
import com.example.bugtobiz.ui.investigations.InvestigationsRoute

/**
 * Pilha de navegação do app com Navigation 3.
 *
 * A pilha é uma lista de [Route]: navegar é adicionar um item e voltar é
 * remover o último. Cada destino recebe seu próprio `ViewModelStore`, então o
 * ViewModel de uma tela é descartado quando ela sai da pilha.
 */
@Composable
fun BugToBizNavHost() {
    val backStack = rememberNavBackStack(Route.Board)
    val navigateBack: () -> Unit = { backStack.removeLastOrNull() }

    NavDisplay(
        backStack = backStack,
        onBack = navigateBack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<Route.Board> {
                BoardRoute(
                    onOpportunityClick = { id -> backStack.add(Route.Detail(id)) },
                    onInvestigationsClick = { backStack.add(Route.Investigations) },
                )
            }
            entry<Route.Detail> { route ->
                DetailRoute(
                    opportunityId = route.opportunityId,
                    onBack = navigateBack,
                )
            }
            entry<Route.Investigations> {
                InvestigationsRoute(
                    onOpportunityClick = { id -> backStack.add(Route.Detail(id)) },
                    onBack = navigateBack,
                )
            }
        },
    )
}
