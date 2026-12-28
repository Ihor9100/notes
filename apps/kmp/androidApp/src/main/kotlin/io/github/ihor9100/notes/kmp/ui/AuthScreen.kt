package io.github.ihor9100.notes.kmp.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ihor9100.notes.kmp.R
import io.github.ihor9100.notes.shared.auth.AuthState
import io.github.ihor9100.notes.shared.auth.AuthViewModel
import io.github.ihor9100.notes.shared.data.AuthError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.drop

@Composable
fun AuthScreen(viewModel: AuthViewModel) {
    // Without "immediate", fast typing could outrun the state and move the cursor.
    val state by viewModel.state.collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)
    AuthContent(
        state = state,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSubmit = viewModel::onSubmit,
        onToggleMode = viewModel::onToggleMode,
    )
}

@Composable
private fun AuthContent(
    state: AuthState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onToggleMode: () -> Unit,
) {
    // Secure text fields own their text, so pass each change on to the view model.
    val password = remember { TextFieldState(state.password) }
    LaunchedEffect(password) {
        snapshotFlow { password.text.toString() }.drop(1).collect(onPasswordChange)
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val fieldModifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()
            Text(stringResource(R.string.notes), style = MaterialTheme.typography.headlineLarge)
            OutlinedTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = { Text(stringResource(R.string.email)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
                modifier = fieldModifier.semantics { contentType = ContentType.EmailAddress },
            )
            OutlinedSecureTextField(
                state = password,
                label = { Text(stringResource(R.string.password)) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                onKeyboardAction = { onSubmit() },
                modifier = fieldModifier.semantics {
                    contentType = if (state.isSignUp) ContentType.NewPassword else ContentType.Password
                },
            )
            state.error?.let { error ->
                Text(
                    text = stringResource(error.message),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            Button(onClick = onSubmit, enabled = state.canSubmit, modifier = fieldModifier) {
                Text(stringResource(if (state.isSignUp) R.string.sign_up else R.string.sign_in))
            }
            TextButton(onClick = onToggleMode, enabled = !state.isLoading) {
                Text(
                    stringResource(
                        if (state.isSignUp) R.string.switch_to_sign_in else R.string.switch_to_sign_up
                    )
                )
            }
        }
    }
}

@get:StringRes
private val AuthError.message
    get() = when (this) {
        AuthError.INVALID_EMAIL -> R.string.error_invalid_email
        AuthError.WRONG_CREDENTIALS -> R.string.error_wrong_credentials
        AuthError.EMAIL_IN_USE -> R.string.error_email_in_use
        AuthError.WEAK_PASSWORD -> R.string.error_weak_password
        AuthError.NO_CONNECTION -> R.string.error_no_connection
        AuthError.UNKNOWN -> R.string.error_unknown
    }

@Preview
@Composable
private fun AuthPreview() = NotesTheme {
    AuthContent(AuthState(email = "a@b.c", error = AuthError.WRONG_CREDENTIALS), {}, {}, {}, {})
}
