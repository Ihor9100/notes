package io.github.ihor9100.notes.shared.auth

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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ihor9100.notes.shared.data.AuthError
import io.github.ihor9100.notes.shared.resources.Res
import io.github.ihor9100.notes.shared.resources.email
import io.github.ihor9100.notes.shared.resources.error_email_in_use
import io.github.ihor9100.notes.shared.resources.error_invalid_email
import io.github.ihor9100.notes.shared.resources.error_no_connection
import io.github.ihor9100.notes.shared.resources.error_unknown
import io.github.ihor9100.notes.shared.resources.error_weak_password
import io.github.ihor9100.notes.shared.resources.error_wrong_credentials
import io.github.ihor9100.notes.shared.resources.notes
import io.github.ihor9100.notes.shared.resources.password
import io.github.ihor9100.notes.shared.resources.sign_in
import io.github.ihor9100.notes.shared.resources.sign_up
import io.github.ihor9100.notes.shared.resources.switch_to_sign_in
import io.github.ihor9100.notes.shared.resources.switch_to_sign_up
import io.github.ihor9100.notes.shared.ui.NotesTheme
import io.github.ihor9100.notes.shared.ui.hidePassword
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.drop
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuthScreen(viewModel: AuthViewModel) {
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
            Text(stringResource(Res.string.notes), style = MaterialTheme.typography.headlineLarge)
            OutlinedTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = { Text(stringResource(Res.string.email)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
                modifier = fieldModifier.semantics { contentType = ContentType.EmailAddress },
            )
            OutlinedSecureTextField(
                state = password,
                label = { Text(stringResource(Res.string.password)) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                onKeyboardAction = { onSubmit() },
                modifier = fieldModifier.semantics {
                    contentType = if (state.isSignUp) ContentType.NewPassword else ContentType.Password
                    hidePassword(state.password.length)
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
                Text(stringResource(if (state.isSignUp) Res.string.sign_up else Res.string.sign_in))
            }
            TextButton(onClick = onToggleMode, enabled = !state.isLoading) {
                Text(
                    stringResource(
                        if (state.isSignUp) Res.string.switch_to_sign_in else Res.string.switch_to_sign_up
                    )
                )
            }
        }
    }
}

private val AuthError.message
    get(): StringResource = when (this) {
        AuthError.INVALID_EMAIL -> Res.string.error_invalid_email
        AuthError.WRONG_CREDENTIALS -> Res.string.error_wrong_credentials
        AuthError.EMAIL_IN_USE -> Res.string.error_email_in_use
        AuthError.WEAK_PASSWORD -> Res.string.error_weak_password
        AuthError.NO_CONNECTION -> Res.string.error_no_connection
        AuthError.UNKNOWN -> Res.string.error_unknown
    }

@Preview
@Composable
private fun AuthPreview() = NotesTheme {
    AuthContent(AuthState(email = "a@b.c", error = AuthError.WRONG_CREDENTIALS), {}, {}, {}, {})
}
