package io.github.ihor9100.notes.compose

import android.content.Context
import com.google.firebase.FirebaseApp

/** Release builds need a real Firebase project; see README.md. */
fun setUpFirebase(context: Context) {
    checkNotNull(FirebaseApp.initializeApp(context)) {
        "No Firebase project is configured for release builds"
    }
}
