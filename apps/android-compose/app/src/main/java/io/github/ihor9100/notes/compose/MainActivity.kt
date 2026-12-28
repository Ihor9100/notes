package io.github.ihor9100.notes.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.ihor9100.notes.compose.ui.NotesTheme
import io.github.ihor9100.notes.compose.ui.NotesRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as NotesApp
        setContent {
            NotesTheme {
                NotesRoot(app.authRepository, app.notesRepository)
            }
        }
    }
}
