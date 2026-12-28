import SwiftUI

/// Shows the sign-in screen or, for a signed-in user, the notes.
struct RootView: View {
    let authRepository: AuthRepository
    let notesRepository: NotesRepository
    @State private var userID: String?

    init(authRepository: AuthRepository, notesRepository: NotesRepository) {
        self.authRepository = authRepository
        self.notesRepository = notesRepository
        _userID = State(initialValue: authRepository.currentUserID)
    }

    var body: some View {
        Group {
            if let userID {
                NotesListView(authRepository: authRepository, notesRepository: notesRepository)
                    // Another user must not inherit this user's screens.
                    .id(userID)
            } else {
                AuthView(repository: authRepository)
            }
        }
        .task {
            for await id in authRepository.userIDs() { userID = id }
        }
    }
}
