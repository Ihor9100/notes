package io.github.ihor9100.notes.shared

import io.github.ihor9100.notes.shared.notes.NotesState
import io.github.ihor9100.notes.shared.notes.NotesViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModelTest : MainDispatcherTest() {
    private val auth = FakeAuthRepository()
    private val notes = FakeNotesRepository(note("1"))
    private val viewModel by lazy { NotesViewModel(auth, notes) } // After the main dispatcher is set.

    private fun TestScope.observe() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
    }

    @Test
    fun `starts loading then follows the repository`() = runTest {
        assertEquals(NotesState.Loading, viewModel.state.value)
        observe()
        assertEquals(NotesState.Content(listOf(note("1"))), viewModel.state.value)

        notes.stored.value = emptyList()
        assertEquals(NotesState.Content(emptyList()), viewModel.state.value)
    }

    @Test
    fun `a failed load can be retried`() = runTest {
        notes.readError = Exception("Offline")
        observe()
        assertEquals(NotesState.Error, viewModel.state.value)

        notes.readError = null
        viewModel.onRetry()
        assertEquals(NotesState.Content(listOf(note("1"))), viewModel.state.value)
    }

    @Test
    fun `signs out`() {
        auth.userId.value = "user"
        viewModel.onSignOut()
        assertEquals(null, auth.currentUserId)
    }
}
