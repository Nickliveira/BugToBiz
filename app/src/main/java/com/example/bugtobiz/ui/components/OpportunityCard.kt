package com.example.bugtobiz.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bugtobiz.R
import com.example.bugtobiz.ui.preview.PreviewData
import com.example.bugtobiz.ui.state.OpportunityItem
import com.example.bugtobiz.ui.theme.BugToBizTheme

/**
 * Cartão de uma oportunidade, usado no mural e na lista de investigações.
 *
 * [action] permite adicionar um botão extra na linha inferior (ex.: "Remover").
 */
@Composable
fun OpportunityCard(
    item: OpportunityItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    action: (@Composable RowScope.() -> Unit)? = null,
) {
    val opportunity = item.opportunity
    OutlinedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = opportunity.category,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = opportunity.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = opportunity.audience,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = opportunity.summary,
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                InvestigationStatus(isInvestigating = item.isInvestigating)
                Spacer(modifier = Modifier.weight(1f))
                if (action != null) {
                    action()
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_forward),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun InvestigationStatus(isInvestigating: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (isInvestigating) {
            Icon(
                painter = painterResource(R.drawable.ic_bookmark),
                contentDescription = null,
                modifier = Modifier
                    .padding(end = 4.dp)
                    .size(18.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = stringResource(
                if (isInvestigating) R.string.card_status_investigating else R.string.card_status_explore
            ),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OpportunityCardPreview() {
    BugToBizTheme {
        OpportunityCard(
            item = OpportunityItem(PreviewData.opportunities.first(), isInvestigating = true),
            onClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
