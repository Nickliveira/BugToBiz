package com.example.bugtobiz.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bugtobiz.R
import com.example.bugtobiz.model.LoadFailure
import com.example.bugtobiz.ui.state.UiState
import com.example.bugtobiz.ui.theme.BugToBizTheme

/**
 * Escolhe o que mostrar para cada [UiState]: carregamento, erro com nova
 * tentativa, estado vazio ou o conteúdo da tela.
 */
@Composable
fun <T> UiStateContent(
    state: UiState<T>,
    onRetry: () -> Unit,
    empty: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    AnimatedContent(
        targetState = state,
        contentKey = { it::class },
        modifier = modifier,
        label = "UiStateContent",
    ) { current ->
        when (current) {
            UiState.Loading -> LoadingState()
            is UiState.Error -> ErrorState(failure = current.failure, onRetry = onRetry)
            UiState.Empty -> empty()
            is UiState.Success -> content(current.data)
        }
    }
}

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Text(
            text = stringResource(R.string.state_loading),
            modifier = Modifier.padding(top = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun ErrorState(
    failure: LoadFailure,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val presentation = failure.presentation()
    MessageState(
        iconRes = presentation.iconRes,
        title = stringResource(presentation.titleRes),
        message = stringResource(presentation.messageRes),
        modifier = modifier,
    ) {
        Button(onClick = onRetry) {
            Text(stringResource(R.string.action_retry))
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    MessageState(
        iconRes = R.drawable.ic_inbox,
        title = title,
        message = message,
        modifier = modifier,
        action = action,
    )
}

@Composable
private fun MessageState(
    @DrawableRes iconRes: Int,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            Box(modifier = Modifier.padding(top = 8.dp)) { action() }
        }
    }
}

private data class FailurePresentation(
    @param:DrawableRes val iconRes: Int,
    @param:StringRes val titleRes: Int,
    @param:StringRes val messageRes: Int,
)

private fun LoadFailure.presentation(): FailurePresentation = when (this) {
    LoadFailure.NoConnection -> FailurePresentation(
        iconRes = R.drawable.ic_cloud_off,
        titleRes = R.string.error_no_connection_title,
        messageRes = R.string.error_no_connection_message,
    )
    LoadFailure.Server -> FailurePresentation(
        iconRes = R.drawable.ic_warning,
        titleRes = R.string.error_server_title,
        messageRes = R.string.error_server_message,
    )
    LoadFailure.InvalidData -> FailurePresentation(
        iconRes = R.drawable.ic_warning,
        titleRes = R.string.error_invalid_data_title,
        messageRes = R.string.error_invalid_data_message,
    )
}

@Preview(showBackground = true)
@Composable
private fun LoadingStatePreview() {
    BugToBizTheme { LoadingState() }
}

@Preview(showBackground = true)
@Composable
private fun ErrorStatePreview() {
    BugToBizTheme { ErrorState(failure = LoadFailure.NoConnection, onRetry = {}) }
}
