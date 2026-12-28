import FirebaseAuth
import FirebaseFirestore
import os

final class FirestoreNotesRepository: NotesRepository {
    private let auth: Auth
    private let firestore: Firestore
    private let logger = Logger(subsystem: "Notes", category: "Notes")
    private var writeErrorObservers: [UUID: AsyncStream<Void>.Continuation] = [:]

    init(auth: Auth, firestore: Firestore) {
        self.auth = auth
        self.firestore = firestore
    }

    func notes() -> any AsyncSequence<[Note], any Error> {
        guard let collection else { return AsyncThrowingStream { $0.finish() } }
        return collection
            .order(by: Field.updatedAt, descending: true)
            .snapshots
            .map { $0.documents.map(Note.init) }
    }

    func writeErrors() -> AsyncStream<Void> {
        AsyncStream { continuation in
            let id = UUID()
            writeErrorObservers[id] = continuation
            continuation.onTermination = { _ in
                Task { @MainActor in self.writeErrorObservers[id] = nil }
            }
        }
    }

    func create(title: String, text: String) {
        collection?.document().setData([
            Field.title: title,
            Field.text: text,
            Field.createdAt: FieldValue.serverTimestamp(),
            Field.updatedAt: FieldValue.serverTimestamp(),
        ], completion: reportFailure)
    }

    func update(id: String, title: String, text: String) {
        collection?.document(id).updateData([
            Field.title: title,
            Field.text: text,
            Field.updatedAt: FieldValue.serverTimestamp(),
        ], completion: reportFailure)
    }

    func delete(id: String) {
        collection?.document(id).delete(completion: reportFailure)
    }

    /// Nil when signed out.
    private var collection: CollectionReference? {
        guard let uid = auth.currentUser?.uid else { return nil }
        return firestore.collection("users").document(uid).collection("notes")
    }

    nonisolated private func reportFailure(_ error: Error?) {
        guard let error else { return }
        Task { @MainActor in
            logger.error("The server rejected a change: \(error)")
            writeErrorObservers.values.forEach { $0.yield() }
        }
    }
}

nonisolated private enum Field {
    static let title = "title"
    static let text = "text"
    static let createdAt = "createdAt"
    static let updatedAt = "updatedAt"
}

nonisolated private extension Note {
    init(document: QueryDocumentSnapshot) {
        // The server's time is unknown until a write syncs, so use the local estimate.
        let data = document.data(with: .estimate)
        self.init(
            id: document.documentID,
            title: data[Field.title] as? String ?? "",
            text: data[Field.text] as? String ?? "",
            updatedAt: (data[Field.updatedAt] as? Timestamp)?.dateValue() ?? .distantPast
        )
    }
}
