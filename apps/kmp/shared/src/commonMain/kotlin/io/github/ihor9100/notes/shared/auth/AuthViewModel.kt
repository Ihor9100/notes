package io.github.ihor9100.notes.shared.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.ihor9100.notes.shared.data.AuthError
import io.github.ihor9100.notes.shared.data.AuthException
import io.github.ihor9100.notes.shared.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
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

class AuthViewModel internal constructor(private val repository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun onEmailChange(email: String) {
        _state.update { it.copy(email = email, error = null) }
    }

    fun onPasswordChange(password: String) {
        _state.update { it.copy(password = password, error = null) }
    }

    fun onToggleMode() {
        _state.update { it.copy(isSignUp = !it.isSignUp, error = null) }
    }

    fun onSubmit() {
        val request = state.value
        if (!request.canSubmit) return
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val email = request.email.trim()
                if (request.isSignUp) {
                    repository.signUp(email, request.password)
                } else {
                    repository.signIn(email, request.password)
                }
                _state.value = AuthState()
            } catch (e: AuthException) {
                _state.update { it.copy(isLoading = false, error = e.error) }
            }
        }
    }
}
