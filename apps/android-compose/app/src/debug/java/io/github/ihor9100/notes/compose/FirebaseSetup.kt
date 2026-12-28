package io.github.ihor9100.notes.compose

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/** The host computer, as seen from an Android emulator. */
private const val EMULATOR_HOST = "10.0.2.2"

/** Debug builds always use the local Firebase emulators, so these values are placeholders. */
fun setUpFirebase(context: Context) {
    FirebaseApp.initializeApp(
        context,
        FirebaseOptions.Builder()
            .setProjectId("demo-notes")
            .setApplicationId("1:000000000000:android:0000000000000000")
            .setApiKey("demo-key")
            .build(),
    )
    FirebaseAuth.getInstance().useEmulator(EMULATOR_HOST, 9099)
    FirebaseFirestore.getInstance().useEmulator(EMULATOR_HOST, 8080)
}
