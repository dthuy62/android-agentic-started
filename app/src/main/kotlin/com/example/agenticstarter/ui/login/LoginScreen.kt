package com.example.agenticstarter.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.agenticstarter.R
import com.example.agenticstarter.ui.error.message
import com.example.agenticstarter.ui.theme.Spacing
import com.example.agenticstarter.ui.theme.adaptiveContentWidth

@Composable
fun LoginScreen(viewModel: LoginViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LoginContent(state = state, onUsernameChange = viewModel::onUsernameChange, onSignIn = viewModel::signIn)
}

@Composable
fun LoginContent(
    state: LoginUiState,
    onUsernameChange: (String) -> Unit,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).adaptiveContentWidth().padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md, androidx.compose.ui.Alignment.CenterVertically),
        ) {
            Text(stringResource(R.string.login_title), style = MaterialTheme.typography.headlineMedium)
            if (state.sessionExpired) {
                Text(stringResource(R.string.login_session_expired), color = MaterialTheme.colorScheme.error)
            }
            OutlinedTextField(
                value = state.username,
                onValueChange = onUsernameChange,
                label = { Text(stringResource(R.string.login_username)) },
                singleLine = true,
                enabled = !state.signingIn,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { onSignIn() }),
                modifier = Modifier.fillMaxWidth(),
            )
            state.error?.let { Text(it.message(), color = MaterialTheme.colorScheme.error) }
            Button(onClick = onSignIn, enabled = state.canSignIn, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(if (state.signingIn) R.string.login_signing_in else R.string.login_sign_in))
            }
        }
    }
}
