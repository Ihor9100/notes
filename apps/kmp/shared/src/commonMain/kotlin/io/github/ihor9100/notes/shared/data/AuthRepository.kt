package io.github.ihor9100.notes.shared.data

import kotlinx.coroutines.flow.Flow

internal interface AuthRepository {
    val currentUserId: String?

    /** The signed-in user's ID, or null when signed out. */
    val userId: Flow<String?>

    /** @throws AuthException */
    suspend fun signIn(email: String, password: String)

    /** @throws AuthException */
    suspend fun signUp(email: String, password: String)

    fun signOut()
}

enum class AuthError { INVALID_EMAIL, WRONG_CREDENTIALS, EMAIL_IN_USE, WEAK_PASSWORD, NO_CONNECTION, UNKNOWN }

internal class AuthException(val error: AuthError, cause: Throwable? = null) : Exception(cause)
