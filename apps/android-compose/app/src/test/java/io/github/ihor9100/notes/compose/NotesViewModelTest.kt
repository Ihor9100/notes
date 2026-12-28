package io.github.ihor9100.notes.compose

import io.github.ihor9100.notes.compose.ui.notes.NotesState
import io.github.ihor9100.notes.compose.ui.notes.NotesViewModel
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val auth = FakeAuthRepository()
    private val notes = FakeNotesRepository(note("1"))
    private val viewModel by lazy { NotesViewModel(auth, notes) } // After the rule sets the main dispatcher.

    private fun TestScope.observe() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
    }

    @Test
    fun `starts loading, then follows the repository`() = runTest {
        assertEquals(NotesState.Loading, viewModel.state.value)
        observe()
        assertEquals(NotesState.Content(listOf(note("1"))), viewModel.state.value)

        notes.stored.value = emptyList()
        assertEquals(NotesState.Content(emptyList()), viewModel.state.value)
    }

    @Test
    fun `a failed load can be retried`() = runTest {
        notes.readError = IOException()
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
