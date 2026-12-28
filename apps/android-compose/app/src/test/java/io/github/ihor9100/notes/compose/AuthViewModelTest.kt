package io.github.ihor9100.notes.compose

import io.github.ihor9100.notes.compose.data.AuthError
import io.github.ihor9100.notes.compose.data.AuthException
import io.github.ihor9100.notes.compose.ui.auth.AuthState
import io.github.ihor9100.notes.compose.ui.auth.AuthViewModel
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val repository = FakeAuthRepository()
    private val viewModel = AuthViewModel(repository)

    private fun fillIn() {
        viewModel.onEmailChange(" a@b.c ")
        viewModel.onPasswordChange("secret")
    }

    @Test
    fun `cannot submit until both fields are filled in`() {
        assertFalse(viewModel.state.canSubmit)
        viewModel.onEmailChange("a@b.c")
        assertFalse(viewModel.state.canSubmit)
        viewModel.onPasswordChange("secret")
        assertTrue(viewModel.state.canSubmit)
    }

    @Test
    fun `a running request blocks a second one, and success clears the password`() {
        repository.result = CompletableDeferred()
        fillIn()
        viewModel.onSubmit()
        viewModel.onSubmit()
        assertFalse(viewModel.state.canSubmit)
        assertEquals(listOf("signIn a@b.c"), repository.calls)

        repository.result.complete(Unit)
        assertEquals(AuthState(), viewModel.state)
    }

    @Test
    fun `sign-up mode creates an account`() {
        fillIn()
        viewModel.onToggleMode()
        viewModel.onSubmit()
        assertEquals(listOf("signUp a@b.c"), repository.calls)
    }

    @Test
    fun `an error is shown until the user edits`() {
        repository.result = CompletableDeferred<Unit>().apply {
            completeExceptionally(AuthException(AuthError.WRONG_CREDENTIALS))
        }
        fillIn()
        viewModel.onSubmit()
        assertEquals(AuthError.WRONG_CREDENTIALS, viewModel.state.error)
        assertTrue(viewModel.state.canSubmit)

        viewModel.onPasswordChange("secret2")
        assertEquals(null, viewModel.state.error)
    }
}
