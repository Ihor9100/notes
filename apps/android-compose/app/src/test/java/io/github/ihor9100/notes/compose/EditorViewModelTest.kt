package io.github.ihor9100.notes.compose

import io.github.ihor9100.notes.compose.data.Note
import io.github.ihor9100.notes.compose.ui.editor.EditorState.Status
import io.github.ihor9100.notes.compose.ui.editor.EditorViewModel
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EditorViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val repository = FakeNotesRepository(note("1"))

    @Test
    fun `a new note needs a title or text`() {
        val viewModel = EditorViewModel(null, repository)
        assertFalse(viewModel.state.canSave)
        viewModel.onTitleChange("  ")
        assertFalse(viewModel.state.canSave)
        viewModel.onTextChange("Text")
        assertTrue(viewModel.state.canSave)
    }

    @Test
    fun `fields over their limit cannot be saved`() {
        val viewModel = EditorViewModel(null, repository)
        viewModel.onTitleChange("a".repeat(Note.MAX_TITLE_LENGTH))
        viewModel.onTextChange("a".repeat(Note.MAX_TEXT_LENGTH))
        assertTrue(viewModel.state.canSave)
        viewModel.onTitleChange("a".repeat(Note.MAX_TITLE_LENGTH + 1))
        assertFalse(viewModel.state.canSave)
        viewModel.onTitleChange("")
        viewModel.onTextChange("a".repeat(Note.MAX_TEXT_LENGTH + 1))
        assertFalse(viewModel.state.canSave)
    }

    @Test
    fun `saving a new note twice creates it once`() {
        val viewModel = EditorViewModel(null, repository)
        viewModel.onTitleChange("New")
        viewModel.onSave()
        viewModel.onSave()
        assertEquals(listOf("Title 1", "New"), repository.stored.value.map { it.title })
        assertEquals(Status.DONE, viewModel.state.status)
    }

    @Test
    fun `an existing note is loaded and updated`() {
        val viewModel = EditorViewModel("1", repository)
        assertEquals("Title 1", viewModel.state.title)
        assertFalse(viewModel.state.hasChanges)

        viewModel.onTextChange("Changed")
        assertTrue(viewModel.state.hasChanges)
        viewModel.onSave()
        assertEquals(listOf(note("1").copy(text = "Changed")), repository.stored.value)
        assertFalse(viewModel.state.hasChanges)
    }

    @Test
    fun `an existing note is deleted`() {
        val viewModel = EditorViewModel("1", repository)
        viewModel.onDelete()
        assertEquals(emptyList<Note>(), repository.stored.value)
        assertEquals(Status.DONE, viewModel.state.status)
    }

    @Test
    fun `a missing or unreadable note shows an error`() {
        assertEquals(Status.ERROR, EditorViewModel("missing", repository).state.status)
        repository.readError = IOException()
        assertEquals(Status.ERROR, EditorViewModel("1", repository).state.status)
    }
}
