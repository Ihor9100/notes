package io.github.ihor9100.notes.shared.data

import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

data class Note(
    val id: String,
    val title: String,
    val text: String,
    val updatedAt: Instant,
) {
    companion object {
        const val MAX_TITLE_LENGTH = 200
        const val MAX_TEXT_LENGTH = 20_000
    }
}

/**
 * The signed-in user's notes.
 *
 * Writes return at once and sync in the background, so they also work offline.
 * If the server later rejects one, [writeErrors] emits.
 */
internal interface NotesRepository {
    val writeErrors: Flow<Unit>

    /** All notes, most recently updated first. */
    fun notes(): Flow<List<Note>>

    /** One note, or null if it does not exist. */
    fun note(id: String): Flow<Note?>

    fun create(title: String, text: String)
    fun update(id: String, title: String, text: String)
    fun delete(id: String)
}
