package io.github.ihor9100.notes.kmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.ihor9100.notes.kmp.ui.NotesTheme
import io.github.ihor9100.notes.kmp.ui.NotesRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val shared = (application as NotesApp).shared
        setContent {
            NotesTheme {
                NotesRoot(shared)
            }
        }
    }
}
