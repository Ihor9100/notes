package io.github.ihor9100.notes.compose

import android.app.Application
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import io.github.ihor9100.notes.compose.data.AuthRepository
import io.github.ihor9100.notes.compose.data.FirebaseAuthRepository
import io.github.ihor9100.notes.compose.data.FirestoreNotesRepository
import io.github.ihor9100.notes.compose.data.NotesRepository

class NotesApp : Application() {

    lateinit var authRepository: AuthRepository
        private set
    lateinit var notesRepository: NotesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        setUpFirebase(this)
        val auth = FirebaseAuth.getInstance()
        authRepository = FirebaseAuthRepository(auth)
        notesRepository = FirestoreNotesRepository(auth, FirebaseFirestore.getInstance())
    }
}
