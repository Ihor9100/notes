package io.github.ihor9100.notes.shared.notes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ihor9100.notes.shared.data.Note
import io.github.ihor9100.notes.shared.resources.Res
import io.github.ihor9100.notes.shared.resources.add_note
import io.github.ihor9100.notes.shared.resources.ic_add
import io.github.ihor9100.notes.shared.resources.ic_sign_out
import io.github.ihor9100.notes.shared.resources.no_notes
import io.github.ihor9100.notes.shared.resources.notes
import io.github.ihor9100.notes.shared.resources.notes_error
import io.github.ihor9100.notes.shared.resources.retry
import io.github.ihor9100.notes.shared.resources.sign_out
import io.github.ihor9100.notes.shared.resources.untitled
import io.github.ihor9100.notes.shared.resources.write_error
import io.github.ihor9100.notes.shared.ui.NotesTheme
import io.github.ihor9100.notes.shared.ui.toLocalText
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NotesScreen(
    viewModel: NotesViewModel,
    onAddNote: () -> Unit,
    onOpenNote: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val writeError = stringResource(Res.string.write_error)
    LaunchedEffect(viewModel, writeError) {
        viewModel.writeErrors.collect { snackbar.showSnackbar(writeError) }
    }
    NotesContent(state, snackbar, onAddNote, onOpenNote, viewModel::onRetry, viewModel::onSignOut)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotesContent(
    state: NotesState,
    snackbar: SnackbarHostState,
    onAddNote: () -> Unit,
    onOpenNote: (String) -> Unit,
    onRetry: () -> Unit,
    onSignOut: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.notes)) },
                actions = {
                    IconButton(onClick = onSignOut) {
                        Icon(painterResource(Res.drawable.ic_sign_out), stringResource(Res.string.sign_out))
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddNote) {
                Icon(painterResource(Res.drawable.ic_add), stringResource(Res.string.add_note))
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        when (state) {
            NotesState.Loading -> Centered(padding) { CircularProgressIndicator() }
            NotesState.Error -> Centered(padding) {
                Text(stringResource(Res.string.notes_error))
                TextButton(onClick = onRetry) { Text(stringResource(Res.string.retry)) }
            }
            is NotesState.Content ->
                if (state.notes.isEmpty()) {
                    Centered(padding) { Text(stringResource(Res.string.no_notes)) }
                } else {
                    NotesList(state.notes, padding, onOpenNote)
                }
        }
    }
}

@Composable
private fun Centered(padding: PaddingValues, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(padding),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) { content() }
}

@Composable
private fun NotesList(notes: List<Note>, padding: PaddingValues, onOpenNote: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding()),
        // Leaves room to scroll the last note above the add button.
        contentPadding = PaddingValues(bottom = padding.calculateBottomPadding() + 88.dp),
    ) {
        items(notes, key = { it.id }) { note ->
            Column(Modifier.animateItem()) {
                NoteRow(note, onClick = { onOpenNote(note.id) })
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun NoteRow(note: Note, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        supportingContent = {
            Column {
                if (note.text.isNotBlank()) {
                    Text(note.text.trim(), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Text(note.updatedAt.toLocalText())
            }
        },
    ) {
        Text(
            text = note.title.ifBlank { stringResource(Res.string.untitled) },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview
@Composable
private fun NotesPreview() = NotesTheme {
    NotesContent(
        state = NotesState.Content(
            listOf(
                Note("1", "Shopping", "Milk and bread", Instant.fromEpochSeconds(0)),
                Note("2", "", "A note without a title", Instant.fromEpochSeconds(0)),
            )
        ),
        snackbar = SnackbarHostState(),
        onAddNote = {},
        onOpenNote = {},
        onRetry = {},
        onSignOut = {},
    )
}
