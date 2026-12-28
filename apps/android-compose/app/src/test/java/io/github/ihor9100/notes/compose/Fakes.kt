package io.github.ihor9100.notes.compose

import io.github.ihor9100.notes.compose.data.AuthRepository
import io.github.ihor9100.notes.compose.data.Note
import io.github.ihor9100.notes.compose.data.NotesRepository
import java.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

class FakeAuthRepository : AuthRepository {
    override val userId = MutableStateFlow<String?>(null)
    override val currentUserId get() = userId.value
    val calls = mutableListOf<String>()

    /** Complete it, normally or with an exception, to finish the request. */
    var result = CompletableDeferred(Unit)

    override suspend fun signIn(email: String, password: String) = request("signIn $email")
    override suspend fun signUp(email: String, password: String) = request("signUp $email")
    override fun signOut() {
        userId.value = null
    }

    private suspend fun request(call: String) {
        calls += call
        result.await()
        userId.value = "user"
    }
}

class FakeNotesRepository(vararg notes: Note) : NotesRepository {
    override val writeErrors = MutableSharedFlow<Unit>()
    val stored = MutableStateFlow(notes.toList())
    var readError: Exception? = null

    override fun notes(): Flow<List<Note>> = stored.map { notes ->
        readError?.let { throw it }
        notes
    }

    override fun note(id: String): Flow<Note?> = notes().map { notes -> notes.find { it.id == id } }

    override fun create(title: String, text: String) =
        stored.update { it + Note("new${it.size}", title, text, Instant.EPOCH) }

    override fun update(id: String, title: String, text: String) =
        stored.update { notes -> notes.map { if (it.id == id) it.copy(title = title, text = text) else it } }

    override fun delete(id: String) = stored.update { notes -> notes.filter { it.id != id } }
}

fun note(id: String) = Note(id, "Title $id", "Text $id", Instant.EPOCH)

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(UnconfinedTestDispatcher())
    override fun finished(description: Description) = Dispatchers.resetMain()
}
