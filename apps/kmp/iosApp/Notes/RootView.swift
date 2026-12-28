import Shared
import SwiftUI

/// Shows the sign-in screen or, for a signed-in user, the notes.
struct RootView: View {
    let shared: SharedApp
    @State private var userID: String?

    init(shared: SharedApp) {
        self.shared = shared
        _userID = State(initialValue: shared.userId.value)
    }

    var body: some View {
        Group {
            if let userID {
                NotesListView(viewModel: shared.notesViewModel(), openEditor: shared.editorViewModel)
                    // Another user must not inherit this user's screens.
                    .id(userID)
            } else {
                AuthView(viewModel: shared.authViewModel())
            }
        }
        .collect(flow: shared.userId, into: $userID)
    }
}
