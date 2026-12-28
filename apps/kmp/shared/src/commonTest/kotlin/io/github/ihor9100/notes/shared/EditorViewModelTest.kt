package io.github.ihor9100.notes.shared

import io.github.ihor9100.notes.shared.data.Note
import io.github.ihor9100.notes.shared.editor.EditorState.Status
import io.github.ihor9100.notes.shared.editor.EditorViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EditorViewModelTest : MainDispatcherTest() {
    private val repository = FakeNotesRepository(note("1"))

    @Test
    fun `a new note needs a title or text`() {
        val viewModel = EditorViewModel(null, repository)
        assertFalse(viewModel.state.value.canSave)
        viewModel.onTitleChange("  ")
        assertFalse(viewModel.state.value.canSave)
        viewModel.onTextChange("Text")
        assertTrue(viewModel.state.value.canSave)
    }

    @Test
    fun `fields over their limit cannot be saved`() {
        val viewModel = EditorViewModel(null, repository)
        viewModel.onTitleChange("a".repeat(Note.MAX_TITLE_LENGTH))
        viewModel.onTextChange("a".repeat(Note.MAX_TEXT_LENGTH))
        assertTrue(viewModel.state.value.canSave)
        viewModel.onTitleChange("a".repeat(Note.MAX_TITLE_LENGTH + 1))
        assertFalse(viewModel.state.value.canSave)
        viewModel.onTitleChange("")
        viewModel.onTextChange("a".repeat(Note.MAX_TEXT_LENGTH + 1))
        assertFalse(viewModel.state.value.canSave)
    }

    @Test
    fun `saving a new note twice creates it once`() {
        val viewModel = EditorViewModel(null, repository)
        viewModel.onTitleChange("New")
        viewModel.onSave()
        viewModel.onSave()
        assertEquals(listOf("Title 1", "New"), repository.stored.value.map { it.title })
        assertEquals(Status.DONE, viewModel.state.value.status)
    }

    @Test
    fun `an existing note is loaded and updated`() {
        val viewModel = EditorViewModel("1", repository)
        assertEquals("Title 1", viewModel.state.value.title)
        assertFalse(viewModel.state.value.hasChanges)

        viewModel.onTextChange("Changed")
        assertTrue(viewModel.state.value.hasChanges)
        viewModel.onSave()
        assertEquals(listOf(note("1").copy(text = "Changed")), repository.stored.value)
        assertFalse(viewModel.state.value.hasChanges)
    }

    @Test
    fun `an existing note is deleted`() {
        val viewModel = EditorViewModel("1", repository)
        viewModel.onDelete()
        assertEquals(emptyList<Note>(), repository.stored.value)
        assertEquals(Status.DONE, viewModel.state.value.status)
    }

    @Test
    fun `a missing or unreadable note shows an error`() {
        assertEquals(Status.ERROR, EditorViewModel("missing", repository).state.value.status)
        repository.readError = Exception("Offline")
        assertEquals(Status.ERROR, EditorViewModel("1", repository).state.value.status)
    }
}
