package io.github.ihor9100.notes.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.github.ihor9100.notes.shared.auth.AuthScreen
import io.github.ihor9100.notes.shared.editor.EditorScreen
import io.github.ihor9100.notes.shared.notes.NotesScreen
import io.github.ihor9100.notes.shared.ui.NotesTheme
import kotlinx.serialization.Serializable

@Serializable
private data object NotesRoute

@Serializable
private data class EditorRoute(val noteId: String? = null)

/** The whole app: the sign-in screen or, for a signed-in user, the notes. */
@Composable
fun App(shared: SharedApp) = NotesTheme {
    val userId by shared.userId.collectAsStateWithLifecycle()

    when (val id = userId) {
        null -> AuthScreen(viewModel { shared.authViewModel() })
        // Another user must not inherit this user's navigation history.
        else -> key(id) { SignedIn(shared) }
    }
}

@Composable
private fun SignedIn(shared: SharedApp) {
    val navController = rememberNavController()
    NavHost(navController, startDestination = NotesRoute) {
        composable<NotesRoute> {
            NotesScreen(
                viewModel = viewModel { shared.notesViewModel() },
                onAddNote = dropUnlessResumed { navController.navigate(EditorRoute()) },
                onOpenNote = { navController.navigate(EditorRoute(it)) { launchSingleTop = true } },
            )
        }
        composable<EditorRoute> { entry ->
            val noteId = entry.toRoute<EditorRoute>().noteId
            EditorScreen(
                viewModel = viewModel { shared.editorViewModel(noteId) },
                onClose = dropUnlessResumed { navController.popBackStack() },
            )
        }
    }
}
