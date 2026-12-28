package io.github.ihor9100.notes.compose.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.github.ihor9100.notes.compose.data.AuthRepository
import io.github.ihor9100.notes.compose.data.NotesRepository
import io.github.ihor9100.notes.compose.ui.auth.AuthScreen
import io.github.ihor9100.notes.compose.ui.auth.AuthViewModel
import io.github.ihor9100.notes.compose.ui.editor.EditorScreen
import io.github.ihor9100.notes.compose.ui.editor.EditorViewModel
import io.github.ihor9100.notes.compose.ui.notes.NotesScreen
import io.github.ihor9100.notes.compose.ui.notes.NotesViewModel
import kotlinx.serialization.Serializable

@Serializable
private data object NotesRoute

@Serializable
private data class EditorRoute(val noteId: String? = null)

/** Shows the sign-in screen or, for a signed-in user, the notes. */
@Composable
fun NotesRoot(authRepository: AuthRepository, notesRepository: NotesRepository) {
    val initialUserId = remember { authRepository.currentUserId }
    val userId by authRepository.userId.collectAsStateWithLifecycle(initialUserId)

    when (val id = userId) {
        null -> AuthScreen(viewModel { AuthViewModel(authRepository) })
        // Another user must not inherit this user's navigation history.
        else -> key(id) { SignedIn(authRepository, notesRepository) }
    }
}

@Composable
private fun SignedIn(authRepository: AuthRepository, notesRepository: NotesRepository) {
    val navController = rememberNavController()
    NavHost(navController, startDestination = NotesRoute) {
        composable<NotesRoute> {
            NotesScreen(
                viewModel = viewModel { NotesViewModel(authRepository, notesRepository) },
                onAddNote = dropUnlessResumed { navController.navigate(EditorRoute()) },
                onOpenNote = { navController.navigate(EditorRoute(it)) { launchSingleTop = true } },
            )
        }
        composable<EditorRoute> { entry ->
            val noteId = entry.toRoute<EditorRoute>().noteId
            EditorScreen(
                viewModel = viewModel { EditorViewModel(noteId, notesRepository) },
                onClose = dropUnlessResumed { navController.popBackStack() },
            )
        }
    }
}
