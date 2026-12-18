package ru.mks14.devlook.ui.screen.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import ru.mks14.devlook.R
import ru.mks14.devlook.ui.component.toUserMessage
import ru.mks14.devlook.ui.theme.DevlookTheme


@Composable
fun LoginScreen(modifier: Modifier = Modifier) {
    val viewModel: LoginViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    LoginScreenContent(
        modifier = modifier,
        state = state,
        textFieldState = viewModel.textFieldState,
        onClear = viewModel::clear,
        onLogin = viewModel::login
    )
}

@Composable
private fun LoginScreenContent(
    state: UIState,
    textFieldState: TextFieldState,
    modifier: Modifier = Modifier,
    onClear: () -> Unit = {},
    onLogin: () -> Unit = {}
) {
    val density = LocalDensity.current
    val keyboardHeightDp = with(density) {
        WindowInsets.ime.getBottom(density).toDp()
    }

    Scaffold(modifier = modifier) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding).padding(bottom = keyboardHeightDp)
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 32.dp)
                    .padding(top = 92.dp, bottom = 64.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        stringResource(R.string.slogan),
                        style = MaterialTheme.typography.displaySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        stringResource(R.string.lead),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(
                    modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val errorMessage = (state as? UIState.Error)?.error?.toUserMessage()

                    if (state is UIState.Loading) CircularProgressIndicator()
                    OutlinedTextField(
                        state = textFieldState,
                        trailingIcon = {
                            IconButton(onClick = onClear) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = stringResource(R.string.clear)
                                )
                            }
                        },
                        lineLimits = TextFieldLineLimits.SingleLine,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(stringResource(R.string.tf_token_placeholder)) })
                    Button(
                        onClick = onLogin,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(0.dp),
                        enabled = state !is UIState.Loading
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(stringResource(R.string.bt_login))
                        }
                    }
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Text(
                        stringResource(R.string.github_permissions_required),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}



@PreviewLightDark
@Composable
private fun LoginScreenPreview() {
    DevlookTheme {
        LoginScreenContent(
            state = UIState.Idle,
            textFieldState = rememberTextFieldState()
        )
    }
}
