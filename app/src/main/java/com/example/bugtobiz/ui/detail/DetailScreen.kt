package com.example.bugtobiz.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bugtobiz.R
import com.example.bugtobiz.ui.components.BugToBizTopBar
import com.example.bugtobiz.ui.components.EmptyState
import com.example.bugtobiz.ui.components.UiStateContent
import com.example.bugtobiz.ui.preview.PreviewData
import com.example.bugtobiz.ui.state.UiState
import com.example.bugtobiz.ui.theme.BugToBizTheme

@Composable
fun DetailRoute(
    opportunityId: String,
    onBack: () -> Unit,
    viewModel: DetailViewModel = viewModel(factory = DetailViewModel.factory(opportunityId)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DetailScreen(
        uiState = uiState,
        onBack = onBack,
        onToggleInvestigation = viewModel::onToggleInvestigation,
        onRetry = viewModel::onRetry,
    )
}

@Composable
fun DetailScreen(
    uiState: UiState<DetailContent>,
    onBack: () -> Unit,
    onToggleInvestigation: () -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(
        topBar = { BugToBizTopBar(title = stringResource(R.string.detail_title), onBack = onBack) },
    ) { innerPadding ->
        UiStateContent(
            state = uiState,
            onRetry = onRetry,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            empty = {
                EmptyState(
                    title = stringResource(R.string.detail_not_found_title),
                    message = stringResource(R.string.detail_not_found_message),
                    action = {
                        OutlinedButton(onClick = onBack) { Text(stringResource(R.string.action_back)) }
                    },
                )
            },
        ) { content ->
            DetailBody(content = content, onToggleInvestigation = onToggleInvestigation)
        }
    }
}

@Composable
private fun DetailBody(
    content: DetailContent,
    onToggleInvestigation: () -> Unit,
) {
    val opportunity = content.opportunity
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = opportunity.category,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = opportunity.title,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = opportunity.audience,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        InfoSection(title = stringResource(R.string.detail_problem), body = opportunity.problem)
        InfoSection(title = stringResource(R.string.detail_solution), body = opportunity.solution)
        InfoSection(title = stringResource(R.string.detail_first_version), body = opportunity.firstVersion)

        // Prazo opcional: mostra o valor quando existe e um texto explicativo quando não existe.
        InfoSection(
            title = stringResource(R.string.detail_estimate),
            body = opportunity.estimatedWeeks
                ?.let { weeks -> pluralStringResource(R.plurals.detail_estimate_weeks, weeks, weeks) }
                ?: stringResource(R.string.detail_estimate_unknown),
        )

        // Observação opcional: a seção inteira só aparece quando existe texto.
        opportunity.note?.let { note ->
            InfoSection(title = stringResource(R.string.detail_note), body = note)
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        InvestigationControls(
            isInvestigating = content.isInvestigating,
            onToggleInvestigation = onToggleInvestigation,
        )
    }
}

@Composable
private fun InfoSection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun InvestigationControls(
    isInvestigating: Boolean,
    onToggleInvestigation: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.detail_status),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(
                if (isInvestigating) R.string.card_status_investigating else R.string.detail_status_not_selected
            ),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }

    val buttonModifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
    if (isInvestigating) {
        OutlinedButton(onClick = onToggleInvestigation, modifier = buttonModifier) {
            Text(stringResource(R.string.detail_stop_investigation))
        }
    } else {
        Button(onClick = onToggleInvestigation, modifier = buttonModifier) {
            Text(stringResource(R.string.detail_start_investigation))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailScreenPreview() {
    BugToBizTheme {
        DetailScreen(
            uiState = UiState.Success(DetailContent(PreviewData.opportunities.first(), isInvestigating = false)),
            onBack = {},
            onToggleInvestigation = {},
            onRetry = {},
        )
    }
}
