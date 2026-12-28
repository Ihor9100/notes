package io.github.ihor9100.notes.kmp.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ihor9100.notes.kmp.R
import io.github.ihor9100.notes.shared.data.Note
import io.github.ihor9100.notes.shared.editor.EditorState
import io.github.ihor9100.notes.shared.editor.EditorViewModel
import kotlinx.coroutines.Dispatchers

private enum class Question { DELETE, DISCARD }

@Composable
fun EditorScreen(viewModel: EditorViewModel, onClose: () -> Unit) {
    // Without "immediate", fast typing could outrun the state and move the cursor.
    val state by viewModel.state.collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)
    var question by rememberSaveable { mutableStateOf<Question?>(null) }
    val onBack = { if (state.hasChanges) question = Question.DISCARD else onClose() }

    if (state.status == EditorState.Status.DONE) {
        LaunchedEffect(Unit) { onClose() }
    }
    BackHandler(enabled = state.hasChanges, onBack = onBack)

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
            question = R.string.delete_question,
            confirm = R.string.delete,
            onConfirm = {
                question = null
                viewModel.onDelete()
            },
            onDismiss = { question = null },
        )
        Question.DISCARD -> ConfirmDialog(
            question = R.string.discard_question,
            confirm = R.string.discard,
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
    @StringRes question: Int,
    @StringRes confirm: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(stringResource(question)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(confirm)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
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
                title = { Text(stringResource(if (state.isNew) R.string.new_note else R.string.edit_note)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
                    }
                },
                actions = {
                    if (!state.isNew) {
                        IconButton(onClick = onDelete, enabled = state.status == EditorState.Status.EDITING) {
                            Icon(painterResource(R.drawable.ic_delete), stringResource(R.string.delete))
                        }
                    }
                    TextButton(onClick = onSave, enabled = state.canSave) {
                        Text(stringResource(R.string.save))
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
                EditorState.Status.ERROR -> Text(stringResource(R.string.note_error))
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
            label = { Text(stringResource(R.string.title)) },
            singleLine = true,
            isError = state.isTitleTooLong,
            supportingText = lengthMessage(state.isTitleTooLong, state.title, Note.MAX_TITLE_LENGTH),
            keyboardOptions = keyboardOptions,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = state.text,
            onValueChange = onTextChange,
            label = { Text(stringResource(R.string.text)) },
            isError = state.isTextTooLong,
            supportingText = lengthMessage(state.isTextTooLong, state.text, Note.MAX_TEXT_LENGTH),
            keyboardOptions = keyboardOptions,
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
    }
}

private fun lengthMessage(isTooLong: Boolean, value: String, limit: Int): (@Composable () -> Unit)? =
    if (isTooLong) {
        { Text(stringResource(R.string.length_limit, value.length, limit)) }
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
