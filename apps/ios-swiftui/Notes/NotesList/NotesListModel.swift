import Observation

@Observable
final class NotesListModel {
    enum State: Equatable {
        case loading, failed
        case loaded([Note])
    }

    private(set) var state = State.loading
    /// Changes on every retry, to restart loading.
    private(set) var attempt = 0
    var hasWriteError = false

    private let authRepository: AuthRepository
    private let notesRepository: NotesRepository

    init(authRepository: AuthRepository, notesRepository: NotesRepository) {
        self.authRepository = authRepository
        self.notesRepository = notesRepository
    }

    /// Follows the notes until cancelled.
    func observeNotes() async {
        do {
            for try await notes in notesRepository.notes() { state = .loaded(notes) }
        } catch {
            state = .failed
        }
    }

    /// Follows rejected writes until cancelled.
    func observeWriteErrors() async {
        for await _ in notesRepository.writeErrors() { hasWriteError = true }
    }

    func retry() {
        state = .loading
        attempt += 1
    }

    func signOut() {
        authRepository.signOut()
    }
}
