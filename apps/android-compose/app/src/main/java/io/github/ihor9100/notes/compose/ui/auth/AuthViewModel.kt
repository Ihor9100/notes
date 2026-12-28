package io.github.ihor9100.notes.compose.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.ihor9100.notes.compose.data.AuthError
import io.github.ihor9100.notes.compose.data.AuthException
import io.github.ihor9100.notes.compose.data.AuthRepository
import kotlinx.coroutines.launch

data class AuthState(
    val email: String = "",
    val password: String = "",
    val isSignUp: Boolean = false,
    val isLoading: Boolean = false,
    val error: AuthError? = null,
) {
    val canSubmit get() = email.isNotBlank() && password.isNotEmpty() && !isLoading
}

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    var state by mutableStateOf(AuthState())
        private set

    fun onEmailChange(email: String) {
        state = state.copy(email = email, error = null)
    }

    fun onPasswordChange(password: String) {
        state = state.copy(password = password, error = null)
    }

    fun onToggleMode() {
        state = state.copy(isSignUp = !state.isSignUp, error = null)
    }

    fun onSubmit() {
        if (!state.canSubmit) return
        state = state.copy(isLoading = true, error = null)
        viewModelScope.launch {
            state = try {
                val email = state.email.trim()
                if (state.isSignUp) {
                    repository.signUp(email, state.password)
                } else {
                    repository.signIn(email, state.password)
                }
                AuthState()
            } catch (e: AuthException) {
                state.copy(isLoading = false, error = e.error)
            }
        }
    }
}
