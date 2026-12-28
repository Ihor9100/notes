import FirebaseAuth
import FirebaseCore
import FirebaseFirestore
import SwiftUI

@main
struct NotesApp: App {
    private let authRepository: AuthRepository
    private let notesRepository: NotesRepository

    init() {
        setUpFirebase()
        let auth = Auth.auth()
        authRepository = FirebaseAuthRepository(auth: auth)
        notesRepository = FirestoreNotesRepository(auth: auth, firestore: Firestore.firestore())
    }

    var body: some Scene {
        WindowGroup {
            RootView(authRepository: authRepository, notesRepository: notesRepository)
        }
    }
}

private func setUpFirebase() {
    #if DEBUG
    // Debug builds always use the local Firebase emulators, so these values are placeholders.
    let options = FirebaseOptions(
        googleAppID: "1:000000000000:ios:0000000000000000",
        gcmSenderID: "000000000000"
    )
    options.projectID = "demo-notes"
    options.apiKey = "demo-key"
    FirebaseApp.configure(options: options)
    Auth.auth().useEmulator(withHost: "localhost", port: 9099)
    // Firestore's useEmulator keeps encryption on, which the emulator doesn't support.
    let settings = Firestore.firestore().settings
    settings.host = "localhost:8080"
    settings.isSSLEnabled = false
    Firestore.firestore().settings = settings
    #else
    // Release builds need a real Firebase project; see README.md.
    FirebaseApp.configure()
    #endif
}
