package io.github.ihor9100.notes.shared.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.ihor9100.notes.shared.data.Note
import io.github.ihor9100.notes.shared.resources.Res
import io.github.ihor9100.notes.shared.resources.back
import io.github.ihor9100.notes.shared.resources.cancel
import io.github.ihor9100.notes.shared.resources.delete
import io.github.ihor9100.notes.shared.resources.delete_question
import io.github.ihor9100.notes.shared.resources.discard
import io.github.ihor9100.notes.shared.resources.discard_question
import io.github.ihor9100.notes.shared.resources.edit_note
import io.github.ihor9100.notes.shared.resources.ic_back
import io.github.ihor9100.notes.shared.resources.ic_delete
import io.github.ihor9100.notes.shared.resources.length_limit
import io.github.ihor9100.notes.shared.resources.new_note
import io.github.ihor9100.notes.shared.resources.note_error
import io.github.ihor9100.notes.shared.resources.save
import io.github.ihor9100.notes.shared.resources.text
import io.github.ihor9100.notes.shared.resources.title
import io.github.ihor9100.notes.shared.ui.NotesTheme
import kotlinx.coroutines.Dispatchers
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private enum class Question { DELETE, DISCARD }

@Composable
internal fun EditorScreen(viewModel: EditorViewModel, onClose: () -> Unit) {
    // Without "immediate", fast typing could outrun the state and move the cursor.
    val state by viewModel.state.collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)
    var question by rememberSaveable { mutableStateOf<Question?>(null) }
    val onBack = { if (state.hasChanges) question = Question.DISCARD else onClose() }

    if (state.status == EditorState.Status.DONE) {
        LaunchedEffect(Unit) { onClose() }
    }
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = state.hasChanges,
        onBackCompleted = onBack,
    )

    EditorContent(
        state = state,
        onTitleChange = viewModel::onTitleChange,
        onTextChange = viewModel::onTextChange,
        onSave = viewModel::onSave,
        onDelete = { question = Question.DELETE },
        onBack = onBack,
    )

    when (question) {
        Question.DELETE -> ConfirmDialog(
            question = Res.string.delete_question,
            confirm = Res.string.delete,
            onConfirm = {
                question = null
                viewModel.onDelete()
            },
            onDismiss = { question = null },
        )
        Question.DISCARD -> ConfirmDialog(
            question = Res.string.discard_question,
            confirm = Res.string.discard,
            onConfirm = {
                question = null
                onClose()
            },
            onDismiss = { question = null },
        )
        null -> Unit
    }
}

@Composable
private fun ConfirmDialog(
    question: StringResource,
    confirm: StringResource,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(stringResource(question)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(confirm)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditorContent(
    state: EditorState,
    onTitleChange: (String) -> Unit,
    onTextChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (state.isNew) Res.string.new_note else Res.string.edit_note)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(Res.drawable.ic_back), stringResource(Res.string.back))
                    }
                },
                actions = {
                    if (!state.isNew) {
                        IconButton(onClick = onDelete, enabled = state.status == EditorState.Status.EDITING) {
                            Icon(painterResource(Res.drawable.ic_delete), stringResource(Res.string.delete))
                        }
                    }
                    TextButton(onClick = onSave, enabled = state.canSave) {
                        Text(stringResource(Res.string.save))
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding).imePadding(),
            contentAlignment = Alignment.Center,
        ) {
            when (state.status) {
                EditorState.Status.LOADING -> CircularProgressIndicator()
                EditorState.Status.ERROR -> Text(stringResource(Res.string.note_error))
                EditorState.Status.EDITING, EditorState.Status.DONE ->
                    Fields(state, onTitleChange, onTextChange)
            }
        }
    }
}

@Composable
private fun Fields(
    state: EditorState,
    onTitleChange: (String) -> Unit,
    onTextChange: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
        OutlinedTextField(
            value = state.title,
            onValueChange = onTitleChange,
            label = { Text(stringResource(Res.string.title)) },
            singleLine = true,
            isError = state.isTitleTooLong,
            supportingText = lengthMessage(state.isTitleTooLong, state.title, Note.MAX_TITLE_LENGTH),
            keyboardOptions = keyboardOptions,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = state.text,
            onValueChange = onTextChange,
            label = { Text(stringResource(Res.string.text)) },
            isError = state.isTextTooLong,
            supportingText = lengthMessage(state.isTextTooLong, state.text, Note.MAX_TEXT_LENGTH),
            keyboardOptions = keyboardOptions,
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
    }
}

private fun lengthMessage(isTooLong: Boolean, value: String, limit: Int): (@Composable () -> Unit)? =
    if (isTooLong) {
        { Text(stringResource(Res.string.length_limit, value.length, limit)) }
    } else {
        null
    }

@Preview
@Composable
private fun EditorPreview() = NotesTheme {
    EditorContent(
        state = EditorState(
            isNew = false,
            status = EditorState.Status.EDITING,
            title = "Shopping",
            text = "Milk and bread",
        ),
        onTitleChange = {},
        onTextChange = {},
        onSave = {},
        onDelete = {},
        onBack = {},
    )
}
