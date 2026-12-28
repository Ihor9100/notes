package io.github.ihor9100.notes.compose.data

import android.util.Log
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(private val auth: FirebaseAuth) : AuthRepository {

    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override val userId: Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    override suspend fun signIn(email: String, password: String) = mapErrors {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    override suspend fun signUp(email: String, password: String) = mapErrors {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    override fun signOut() = auth.signOut()

    private inline fun mapErrors(block: () -> Unit) {
        try {
            block()
        } catch (e: FirebaseException) {
            val error = e.toAuthError()
            if (error == AuthError.UNKNOWN) Log.w("AuthRepository", "Unexpected sign-in error", e)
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

    /** The SDK reports some connection failures as an "internal error", told apart only by the message. */
    private fun FirebaseException.isConnectionFailure() = message.orEmpty().let {
        "Failed to connect" in it || "Unable to resolve host" in it
    }
}
