import Foundation

nonisolated struct Note: Identifiable, Hashable {
    static let maxTitleLength = 200
    static let maxTextLength = 20_000

    let id: String
    var title: String
    var text: String
    var updatedAt: Date
}

/// The signed-in user's notes.
///
/// Writes return at once and sync in the background, so they also work offline.
/// If the server later rejects one, `writeErrors()` emits.
protocol NotesRepository {
    /// All notes, most recently updated first, followed by every change.
    func notes() -> any AsyncSequence<[Note], any Error>
    func writeErrors() -> AsyncStream<Void>

    func create(title: String, text: String)
    func update(id: String, title: String, text: String)
    func delete(id: String)
}
