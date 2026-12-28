package io.github.ihor9100.notes.compose.ui.editor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.ihor9100.notes.compose.data.Note
import io.github.ihor9100.notes.compose.data.NotesRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class EditorState(
    val isNew: Boolean,
    val status: Status,
    val title: String = "",
    val text: String = "",
    val savedTitle: String = "",
    val savedText: String = "",
) {
    enum class Status { LOADING, EDITING, ERROR, DONE }

    val isTitleTooLong get() = title.length > Note.MAX_TITLE_LENGTH
    val isTextTooLong get() = text.length > Note.MAX_TEXT_LENGTH
    val hasChanges get() = status == Status.EDITING && (title != savedTitle || text != savedText)
    val canSave
        get() = status == Status.EDITING && (title.isNotBlank() || text.isNotBlank()) &&
            !isTitleTooLong && !isTextTooLong
}

/** Edits the note with [noteId], or a new note when it is null. */
class EditorViewModel(
    private val noteId: String?,
    private val repository: NotesRepository,
) : ViewModel() {

    var state by mutableStateOf(
        EditorState(
            isNew = noteId == null,
            status = if (noteId == null) EditorState.Status.EDITING else EditorState.Status.LOADING,
        )
    )
        private set

    init {
        if (noteId != null) load(noteId)
    }

    private fun load(id: String) {
        viewModelScope.launch {
            val note = repository.note(id).catch { emit(null) }.first()
            state = if (note == null) {
                state.copy(status = EditorState.Status.ERROR)
            } else {
                state.copy(
                    status = EditorState.Status.EDITING,
                    title = note.title,
                    text = note.text,
                    savedTitle = note.title,
                    savedText = note.text,
                )
            }
        }
    }

    fun onTitleChange(title: String) {
        state = state.copy(title = title)
    }

    fun onTextChange(text: String) {
        state = state.copy(text = text)
    }

    fun onSave() {
        if (!state.canSave) return
        if (noteId == null) {
            repository.create(state.title, state.text)
        } else {
            repository.update(noteId, state.title, state.text)
        }
        state = state.copy(status = EditorState.Status.DONE)
    }

    fun onDelete() {
        if (noteId == null || state.status != EditorState.Status.EDITING) return
        repository.delete(noteId)
        state = state.copy(status = EditorState.Status.DONE)
    }
}
