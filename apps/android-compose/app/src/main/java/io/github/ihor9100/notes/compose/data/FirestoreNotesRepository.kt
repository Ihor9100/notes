package io.github.ihor9100.notes.compose.data

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.time.Instant
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.callbackFlow

class FirestoreNotesRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : NotesRepository {

    override val writeErrors = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    private val collection: CollectionReference
        get() {
            val uid = checkNotNull(auth.currentUser) { "Not signed in" }.uid
            return firestore.collection("users").document(uid).collection("notes")
        }

    override fun notes(): Flow<List<Note>> = callbackFlow {
        val registration = collection
            .orderBy(UPDATED_AT, Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) close(error) else trySend(snapshot!!.documents.map { it.toNote() })
            }
        awaitClose { registration.remove() }
    }

    override fun note(id: String): Flow<Note?> = callbackFlow {
        val registration = collection.document(id).addSnapshotListener { snapshot, error ->
            if (error != null) close(error) else trySend(snapshot!!.takeIf { it.exists() }?.toNote())
        }
        awaitClose { registration.remove() }
    }

    override fun create(title: String, text: String) {
        collection.document().set(
            mapOf(
                TITLE to title,
                TEXT to text,
                CREATED_AT to FieldValue.serverTimestamp(),
                UPDATED_AT to FieldValue.serverTimestamp(),
            )
        ).reportFailure()
    }

    override fun update(id: String, title: String, text: String) {
        collection.document(id).update(
            mapOf(TITLE to title, TEXT to text, UPDATED_AT to FieldValue.serverTimestamp())
        ).reportFailure()
    }

    override fun delete(id: String) {
        collection.document(id).delete().reportFailure()
    }

    private fun Task<Void>.reportFailure() {
        addOnFailureListener {
            Log.w("NotesRepository", "The server rejected a change", it)
            writeErrors.tryEmit(Unit)
        }
    }

    private fun DocumentSnapshot.toNote() = Note(
        id = id,
        title = getString(TITLE).orEmpty(),
        text = getString(TEXT).orEmpty(),
        // The server's time is unknown until a write syncs, so use the local estimate.
        updatedAt = getTimestamp(UPDATED_AT, ESTIMATE)?.toInstant() ?: Instant.EPOCH,
    )

    private companion object {
        const val TITLE = "title"
        const val TEXT = "text"
        const val CREATED_AT = "createdAt"
        const val UPDATED_AT = "updatedAt"
    }
}
