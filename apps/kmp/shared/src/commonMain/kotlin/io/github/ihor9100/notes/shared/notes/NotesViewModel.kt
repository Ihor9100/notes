package io.github.ihor9100.notes.shared.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.ihor9100.notes.shared.data.AuthRepository
import io.github.ihor9100.notes.shared.data.Note
import io.github.ihor9100.notes.shared.data.NotesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

sealed interface NotesState {
    data object Loading : NotesState
    data object Error : NotesState
    data class Content(val notes: List<Note>) : NotesState
}

class NotesViewModel internal constructor(
    private val authRepository: AuthRepository,
    private val notesRepository: NotesRepository,
) : ViewModel() {

    private val attempt = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<NotesState> = attempt
        .flatMapLatest {
            notesRepository.notes()
                .map<List<Note>, NotesState> { NotesState.Content(it) }
                .catch { emit(NotesState.Error) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NotesState.Loading)

    val writeErrors: Flow<Unit> = notesRepository.writeErrors

    fun onRetry() = attempt.update { it + 1 }

    fun onSignOut() = authRepository.signOut()
}
