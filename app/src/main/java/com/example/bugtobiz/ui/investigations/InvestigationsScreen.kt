package com.example.bugtobiz.ui.investigations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bugtobiz.R
import com.example.bugtobiz.ui.components.BugToBizTopBar
import com.example.bugtobiz.ui.components.EmptyState
import com.example.bugtobiz.ui.components.OpportunityCard
import com.example.bugtobiz.ui.components.UiStateContent
import com.example.bugtobiz.ui.state.UiState
import com.example.bugtobiz.ui.theme.BugToBizTheme

@Composable
fun InvestigationsRoute(
    onOpportunityClick: (opportunityId: String) -> Unit,
    onBack: () -> Unit,
    viewModel: InvestigationsViewModel = viewModel(factory = InvestigationsViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    InvestigationsScreen(
        uiState = uiState,
        onOpportunityClick = onOpportunityClick,
        onRemove = viewModel::onRemove,
        onBack = onBack,
        onRetry = viewModel::onRetry,
    )
}

@Composable
fun InvestigationsScreen(
    uiState: UiState<InvestigationsContent>,
    onOpportunityClick: (String) -> Unit,
    onRemove: (String) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(
        topBar = { BugToBizTopBar(title = stringResource(R.string.investigations_title), onBack = onBack) },
    ) { innerPadding ->
        UiStateContent(
            state = uiState,
            onRetry = onRetry,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            empty = {
                EmptyState(
                    title = stringResource(R.string.investigations_empty_title),
                    message = stringResource(R.string.investigations_empty_message),
                    action = {
                        OutlinedButton(onClick = onBack) { Text(stringResource(R.string.investigations_explore)) }
                    },
                )
            },
        ) { content ->
            InvestigationsList(
                content = content,
                onOpportunityClick = onOpportunityClick,
                onRemove = onRemove,
            )
        }
    }
}

@Composable
private fun InvestigationsList(
    content: InvestigationsContent,
    onOpportunityClick: (String) -> Unit,
    onRemove: (String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            EstimateSummary(
                totalEstimatedWeeks = content.totalEstimatedWeeks,
                missingEstimateCount = content.missingEstimateCount,
            )
        }
        items(items = content.items, key = { it.opportunity.id }) { item ->
            val removeDescription = stringResource(R.string.investigations_remove_description, item.opportunity.title)
            OpportunityCard(
                item = item,
                onClick = { onOpportunityClick(item.opportunity.id) },
                modifier = Modifier.animateItem(),
                action = {
                    TextButton(
                        onClick = { onRemove(item.opportunity.id) },
                        modifier = Modifier.semantics { contentDescription = removeDescription },
                    ) {
                        Text(stringResource(R.string.investigations_remove))
                    }
                },
            )
        }
    }
}

/** Resumo dos prazos: trata separadamente as ideias com e sem prazo estimado. */
@Composable
private fun EstimateSummary(totalEstimatedWeeks: Int?, missingEstimateCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = totalEstimatedWeeks
                    ?.let { weeks -> pluralStringResource(R.plurals.investigations_total_weeks, weeks, weeks) }
                    ?: stringResource(R.string.investigations_no_estimates),
                style = MaterialTheme.typography.bodyLarge,
            )
            if (totalEstimatedWeeks != null && missingEstimateCount > 0) {
                Text(
                    text = pluralStringResource(
                        R.plurals.investigations_missing_estimates,
                        missingEstimateCount,
                        missingEstimateCount,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun InvestigationsEmptyPreview() {
    BugToBizTheme {
        InvestigationsScreen(
            uiState = UiState.Empty,
            onOpportunityClick = {},
            onRemove = {},
            onBack = {},
            onRetry = {},
        )
    }
}
