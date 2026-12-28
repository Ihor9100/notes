package io.github.ihor9100.notes.shared

import io.github.ihor9100.notes.shared.auth.AuthState
import io.github.ihor9100.notes.shared.auth.AuthViewModel
import io.github.ihor9100.notes.shared.data.AuthError
import io.github.ihor9100.notes.shared.data.AuthException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred

class AuthViewModelTest : MainDispatcherTest() {
    private val repository = FakeAuthRepository()
    private val viewModel = AuthViewModel(repository)

    private fun fillIn() {
        viewModel.onEmailChange(" a@b.c ")
        viewModel.onPasswordChange("secret")
    }

    @Test
    fun `cannot submit until both fields are filled in`() {
        assertFalse(viewModel.state.value.canSubmit)
        viewModel.onEmailChange("a@b.c")
        assertFalse(viewModel.state.value.canSubmit)
        viewModel.onPasswordChange("secret")
        assertTrue(viewModel.state.value.canSubmit)
    }

    @Test
    fun `a running request blocks a second one and success clears the password`() {
        repository.result = CompletableDeferred()
        fillIn()
        viewModel.onSubmit()
        viewModel.onSubmit()
        assertFalse(viewModel.state.value.canSubmit)
        assertEquals(listOf("signIn a@b.c"), repository.calls)

        repository.result.complete(Unit)
        assertEquals(AuthState(), viewModel.state.value)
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
        assertEquals(AuthError.WRONG_CREDENTIALS, viewModel.state.value.error)
        assertTrue(viewModel.state.value.canSubmit)

        viewModel.onPasswordChange("secret2")
        assertEquals(null, viewModel.state.value.error)
    }
}
