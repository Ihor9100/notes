package io.github.ihor9100.notes.shared.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.ihor9100.notes.shared.data.Note
import io.github.ihor9100.notes.shared.data.NotesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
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
class EditorViewModel internal constructor(
    private val noteId: String?,
    private val repository: NotesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(
        EditorState(
            isNew = noteId == null,
            status = if (noteId == null) EditorState.Status.EDITING else EditorState.Status.LOADING,
        )
    )
    val state: StateFlow<EditorState> = _state.asStateFlow()

    init {
        if (noteId != null) load(noteId)
    }

    private fun load(id: String) {
        viewModelScope.launch {
            val note = repository.note(id).catch { emit(null) }.first()
            _state.update {
                if (note == null) {
                    it.copy(status = EditorState.Status.ERROR)
                } else {
                    it.copy(
                        status = EditorState.Status.EDITING,
                        title = note.title,
                        text = note.text,
                        savedTitle = note.title,
                        savedText = note.text,
                    )
                }
            }
        }
    }

    fun onTitleChange(title: String) {
        _state.update { it.copy(title = title) }
    }

    fun onTextChange(text: String) {
        _state.update { it.copy(text = text) }
    }

    fun onSave() {
        val note = state.value
        if (!note.canSave) return
        if (noteId == null) {
            repository.create(note.title, note.text)
        } else {
            repository.update(noteId, note.title, note.text)
        }
        _state.update { it.copy(status = EditorState.Status.DONE) }
    }

    fun onDelete() {
        if (noteId == null || state.value.status != EditorState.Status.EDITING) return
        repository.delete(noteId)
        _state.update { it.copy(status = EditorState.Status.DONE) }
    }
}
