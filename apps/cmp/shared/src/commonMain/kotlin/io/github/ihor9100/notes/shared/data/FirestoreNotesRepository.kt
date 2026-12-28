package io.github.ihor9100.notes.shared.data

import dev.gitlive.firebase.auth.FirebaseAuth
import dev.gitlive.firebase.firestore.CollectionReference
import dev.gitlive.firebase.firestore.Direction
import dev.gitlive.firebase.firestore.DocumentSnapshot
import dev.gitlive.firebase.firestore.FieldValue
import dev.gitlive.firebase.firestore.FirebaseFirestore
import dev.gitlive.firebase.firestore.FirebaseFirestoreException
import dev.gitlive.firebase.firestore.ServerTimestampBehavior.ESTIMATE
import dev.gitlive.firebase.firestore.Timestamp
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** [scope] must outlive the screens and start work at once, so that a write is stored before a screen closes. */
internal class FirestoreNotesRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val scope: CoroutineScope,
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

    override fun notes(): Flow<List<Note>> =
        collection.orderBy(UPDATED_AT, Direction.DESCENDING).snapshots.map { snapshot ->
            snapshot.documents.map { it.toNote() }
        }

    override fun note(id: String): Flow<Note?> =
        collection.document(id).snapshots.map { snapshot -> snapshot.takeIf { it.exists }?.toNote() }

    override fun create(title: String, text: String) = write {
        document.set(
            mapOf(
                TITLE to title,
                TEXT to text,
                CREATED_AT to FieldValue.serverTimestamp,
                UPDATED_AT to FieldValue.serverTimestamp,
            )
        )
    }

    override fun update(id: String, title: String, text: String) = write {
        document(id).updateFields {
            TITLE to title
            TEXT to text
            UPDATED_AT to FieldValue.serverTimestamp
        }
    }

    override fun delete(id: String) = write { document(id).delete() }

    /** [block] suspends until the server answers, which offline is only after the connection returns. */
    private fun write(block: suspend CollectionReference.() -> Unit) {
        val collection = collection
        scope.launch {
            try {
                collection.block()
            } catch (e: FirebaseFirestoreException) {
                println("The server rejected a change: $e")
                writeErrors.tryEmit(Unit)
            }
        }
    }

    private fun DocumentSnapshot.toNote() = Note(
        id = id,
        title = get<String?>(TITLE).orEmpty(),
        text = get<String?>(TEXT).orEmpty(),
        // The server's time is unknown until a write syncs, so use the local estimate.
        updatedAt = get<Timestamp?>(UPDATED_AT, ESTIMATE)
            ?.let { Instant.fromEpochSeconds(it.seconds, it.nanoseconds) }
            ?: Instant.fromEpochSeconds(0),
    )

    private companion object {
        const val TITLE = "title"
        const val TEXT = "text"
        const val CREATED_AT = "createdAt"
        const val UPDATED_AT = "updatedAt"
    }
}
