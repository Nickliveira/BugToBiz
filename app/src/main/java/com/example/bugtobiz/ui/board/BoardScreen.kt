package com.example.bugtobiz.ui.board

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bugtobiz.R
import com.example.bugtobiz.ui.components.BugToBizTopBar
import com.example.bugtobiz.ui.components.EmptyState
import com.example.bugtobiz.ui.components.OpportunityCard
import com.example.bugtobiz.ui.components.UiStateContent
import com.example.bugtobiz.ui.preview.PreviewData
import com.example.bugtobiz.ui.state.OpportunityItem
import com.example.bugtobiz.ui.state.UiState
import com.example.bugtobiz.ui.theme.BugToBizTheme

@Composable
fun BoardRoute(
    onOpportunityClick: (opportunityId: String) -> Unit,
    onInvestigationsClick: () -> Unit,
    viewModel: BoardViewModel = viewModel(factory = BoardViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BoardScreen(
        uiState = uiState,
        onCategorySelected = viewModel::onCategorySelected,
        onOpportunityClick = onOpportunityClick,
        onInvestigationsClick = onInvestigationsClick,
        onRefresh = viewModel::onRefresh,
    )
}

@Composable
fun BoardScreen(
    uiState: UiState<BoardContent>,
    onCategorySelected: (String?) -> Unit,
    onOpportunityClick: (String) -> Unit,
    onInvestigationsClick: () -> Unit,
    onRefresh: () -> Unit,
) {
    // O contador só existe quando o catálogo foi carregado; nos outros estados vale 0.
    val investigatingCount = (uiState as? UiState.Success)?.data?.investigatingCount ?: 0

    Scaffold(
        topBar = {
            BugToBizTopBar(
                title = stringResource(R.string.app_name),
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            painter = painterResource(R.drawable.ic_refresh),
                            contentDescription = stringResource(R.string.action_refresh),
                        )
                    }
                    IconButton(onClick = onInvestigationsClick) {
                        InvestigationsIcon(count = investigatingCount)
                    }
                },
            )
        },
    ) { innerPadding ->
        UiStateContent(
            state = uiState,
            onRetry = onRefresh,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            empty = {
                EmptyState(
                    title = stringResource(R.string.board_empty_title),
                    message = stringResource(R.string.board_empty_message),
                )
            },
        ) { content ->
            BoardList(
                content = content,
                onCategorySelected = onCategorySelected,
                onOpportunityClick = onOpportunityClick,
            )
        }
    }
}

@Composable
private fun InvestigationsIcon(count: Int) {
    BadgedBox(
        badge = {
            if (count > 0) Badge { Text(count.toString()) }
        },
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_bookmark_border),
            contentDescription = stringResource(R.string.board_open_investigations),
        )
    }
}

@Composable
private fun BoardList(
    content: BoardContent,
    onCategorySelected: (String?) -> Unit,
    onOpportunityClick: (String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            BoardHeader(totalCount = content.totalCount, investigatingCount = content.investigatingCount)
        }
        item {
            CategoryFilterRow(
                categories = content.categories,
                selectedCategory = content.selectedCategory,
                onCategorySelected = onCategorySelected,
            )
        }
        items(items = content.opportunities, key = { it.opportunity.id }) { item ->
            OpportunityCard(
                item = item,
                onClick = { onOpportunityClick(item.opportunity.id) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@Composable
private fun BoardHeader(totalCount: Int, investigatingCount: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.board_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(R.string.board_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = pluralStringResource(R.plurals.board_opportunity_count, totalCount, totalCount) +
                " · " +
                pluralStringResource(R.plurals.board_investigating_count, investigatingCount, investigatingCount),
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

/** Filtro horizontal de categorias; a primeira opção ("Todas") equivale a `null`. */
@Composable
private fun CategoryFilterRow(
    categories: List<String>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onCategorySelected(null) },
                label = { Text(stringResource(R.string.board_filter_all)) },
            )
        }
        items(items = categories, key = { it }) { category ->
            FilterChip(
                selected = category == selectedCategory,
                onClick = { onCategorySelected(category) },
                label = { Text(category) },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BoardScreenPreview() {
    val opportunities = PreviewData.opportunities
    BugToBizTheme {
        BoardScreen(
            uiState = UiState.Success(
                BoardContent(
                    totalCount = opportunities.size,
                    investigatingCount = 1,
                    categories = opportunities.map { it.category },
                    selectedCategory = null,
                    opportunities = opportunities.mapIndexed { index, opportunity ->
                        OpportunityItem(opportunity, isInvestigating = index == 0)
                    },
                ),
            ),
            onCategorySelected = {},
            onOpportunityClick = {},
            onInvestigationsClick = {},
            onRefresh = {},
        )
    }
}
