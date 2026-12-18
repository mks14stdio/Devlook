package ru.mks14.devlook.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import ru.mks14.devlook.R
import ru.mks14.devlook.domain.model.ApiException
import ru.mks14.devlook.ui.theme.DevlookTheme

@Composable
fun ErrorState(
    error: ApiException,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    ErrorState(
        onRetry = onRetry,
        modifier = modifier,
        message = error.toUserMessage()
    )
}

@Composable
fun ErrorState(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    message: String = stringResource(R.string.error_load)
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Button(onClick = onRetry) {
            Text(stringResource(R.string.bt_retry))
        }
    }
}

@PreviewLightDark
@Composable
private fun ErrorStatePreview(
    @PreviewParameter(ErrorStatePreviewParameterProvider::class)
    error: ApiException
) {
    DevlookTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            ErrorState(
                error = error,
                onRetry = {}
            )
        }
    }
}
