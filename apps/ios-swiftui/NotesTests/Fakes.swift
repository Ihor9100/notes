import Foundation
@testable import Notes

final class FakeAuthRepository: AuthRepository {
    var currentUserID: String?
    var calls: [String] = []
    var error: AuthError?
    /// Runs while a request is in progress.
    var duringRequest: () async -> Void = {}

    func userIDs() -> any AsyncSequence<String?, Never> { AsyncStream { $0.yield(currentUserID) } }
    func signIn(email: String, password: String) async throws(AuthError) { try await request("signIn \(email)") }
    func signUp(email: String, password: String) async throws(AuthError) { try await request("signUp \(email)") }
    func signOut() { currentUserID = nil }

    private func request(_ call: String) async throws(AuthError) {
        calls.append(call)
        await duringRequest()
        if let error { throw error }
        currentUserID = "user"
    }
}

/// Emits its notes once, then ends or fails.
final class FakeNotesRepository: NotesRepository {
    var stored: [Note]
    var readError: Error?

    init(_ notes: Note...) { stored = notes }

    func notes() -> any AsyncSequence<[Note], any Error> {
        AsyncThrowingStream {
            if readError == nil { $0.yield(stored) }
            $0.finish(throwing: readError)
        }
    }

    func writeErrors() -> AsyncStream<Void> {
        AsyncStream {
            $0.yield()
            $0.finish()
        }
    }

    func create(title: String, text: String) {
        stored.append(Note(id: "new", title: title, text: text, updatedAt: .distantPast))
    }

    func update(id: String, title: String, text: String) {
        stored = stored.map { $0.id == id ? Note(id: id, title: title, text: text, updatedAt: $0.updatedAt) : $0 }
    }

    func delete(id: String) { stored.removeAll { $0.id == id } }
}

extension Note {
    static let sample = Note(id: "1", title: "Title", text: "Text", updatedAt: .distantPast)
}
