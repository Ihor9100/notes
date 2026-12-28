package io.github.ihor9100.notes.shared

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.FirebaseOptions
import dev.gitlive.firebase.auth.auth
import dev.gitlive.firebase.firestore.firestore
import dev.gitlive.firebase.initialize
import io.github.ihor9100.notes.shared.auth.AuthViewModel
import io.github.ihor9100.notes.shared.data.AuthRepository
import io.github.ihor9100.notes.shared.data.FirebaseAuthRepository
import io.github.ihor9100.notes.shared.data.FirestoreNotesRepository
import io.github.ihor9100.notes.shared.data.NotesRepository
import io.github.ihor9100.notes.shared.editor.EditorViewModel
import io.github.ihor9100.notes.shared.notes.NotesViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** The state behind [App]. The Android and iOS apps create one with `startSharedApp`. */
class SharedApp internal constructor(
    private val authRepository: AuthRepository,
    private val notesRepository: NotesRepository,
    scope: CoroutineScope,
) {
    /** The signed-in user's ID, or null when signed out. */
    internal val userId: StateFlow<String?> =
        authRepository.userId.stateIn(scope, SharingStarted.Eagerly, authRepository.currentUserId)

    internal fun authViewModel() = AuthViewModel(authRepository)

    internal fun notesViewModel() = NotesViewModel(authRepository, notesRepository)

    /** Edits the note with [noteId], or a new note when it is null. */
    internal fun editorViewModel(noteId: String?) = EditorViewModel(noteId, notesRepository)
}

/** Uses the local Firebase emulators on [emulatorHost] or, when it is null, the app's own Firebase config file. */
internal fun startSharedApp(context: Any?, platform: String, emulatorHost: String?): SharedApp {
    if (emulatorHost == null) {
        checkNotNull(Firebase.initialize(context)) { "No Firebase project is configured for release builds" }
    } else {
        // The emulators accept any values here.
        val options = FirebaseOptions(
            applicationId = "1:000000000000:$platform:0000000000000000",
            apiKey = "demo-key",
            projectId = "demo-notes",
            gcmSenderId = "000000000000",
        )
        Firebase.initialize(context, options)
        Firebase.auth.useEmulator(emulatorHost, 9099)
        Firebase.firestore.useEmulator(emulatorHost, 8080)
    }
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    return SharedApp(
        authRepository = FirebaseAuthRepository(Firebase.auth, scope),
        notesRepository = FirestoreNotesRepository(Firebase.auth, Firebase.firestore, scope),
        scope = scope,
    )
}
