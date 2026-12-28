#if DEBUG
import Foundation

struct PreviewAuthRepository: AuthRepository {
    let currentUserID: String? = nil
    func userIDs() -> any AsyncSequence<String?, Never> { AsyncStream { $0.finish() } }
    func signIn(email: String, password: String) async throws(AuthError) { throw .wrongCredentials }
    func signUp(email: String, password: String) async throws(AuthError) { throw .emailInUse }
    func signOut() {}
}

struct PreviewNotesRepository: NotesRepository {
    static let sample = [
        Note(id: "1", title: "Shopping", text: "Milk and bread", updatedAt: .now),
        Note(id: "2", title: "", text: "A note without a title", updatedAt: .now),
    ]

    func notes() -> any AsyncSequence<[Note], any Error> { AsyncThrowingStream { $0.yield(Self.sample) } }
    func writeErrors() -> AsyncStream<Void> { AsyncStream { $0.finish() } }
    func create(title: String, text: String) {}
    func update(id: String, title: String, text: String) {}
    func delete(id: String) {}
}
#endif
