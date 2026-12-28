package io.github.ihor9100.notes.shared.data

import dev.gitlive.firebase.FirebaseException
import dev.gitlive.firebase.FirebaseNetworkException
import dev.gitlive.firebase.auth.FirebaseAuth
import dev.gitlive.firebase.auth.FirebaseAuthInvalidCredentialsException
import dev.gitlive.firebase.auth.FirebaseAuthInvalidUserException
import dev.gitlive.firebase.auth.FirebaseAuthUserCollisionException
import dev.gitlive.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

internal class FirebaseAuthRepository(
    private val auth: FirebaseAuth,
    private val scope: CoroutineScope,
) : AuthRepository {

    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override val userId: Flow<String?> = auth.authStateChanged.map { it?.uid }.distinctUntilChanged()

    override suspend fun signIn(email: String, password: String) = mapErrors {
        auth.signInWithEmailAndPassword(email, password)
    }

    override suspend fun signUp(email: String, password: String) = mapErrors {
        auth.createUserWithEmailAndPassword(email, password)
    }

    override fun signOut() {
        scope.launch {
            try {
                auth.signOut()
            } catch (e: FirebaseException) {
                println("Sign-out failed: $e")
            }
        }
    }

    private inline fun mapErrors(block: () -> Unit) {
        try {
            block()
        } catch (e: FirebaseException) {
            val error = e.toAuthError()
            if (error == AuthError.UNKNOWN) println("Unexpected sign-in error: $e")
            throw AuthException(error, e)
        }
    }

    private fun FirebaseException.toAuthError() = when (this) {
        is FirebaseNetworkException -> AuthError.NO_CONNECTION
        is FirebaseAuthUserCollisionException -> AuthError.EMAIL_IN_USE
        // Must come before its parent, FirebaseAuthInvalidCredentialsException.
        is FirebaseAuthWeakPasswordException -> AuthError.WEAK_PASSWORD
        is FirebaseAuthInvalidUserException -> AuthError.WRONG_CREDENTIALS
        is FirebaseAuthInvalidCredentialsException ->
            if (errorCode == "ERROR_INVALID_EMAIL") AuthError.INVALID_EMAIL else AuthError.WRONG_CREDENTIALS
        else -> if (isConnectionFailure()) AuthError.NO_CONNECTION else AuthError.UNKNOWN
    }

    /** Android reports some connection failures as an "internal error", told apart only by the message. */
    private fun FirebaseException.isConnectionFailure() = message.orEmpty().let {
        "Failed to connect" in it || "Unable to resolve host" in it
    }
}
