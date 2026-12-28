import Foundation
import Observation

/// Edits `note`, or a new note when it is nil.
@Observable
final class EditorModel {
    var title: String
    var text: String
    private(set) var isDone = false

    private let note: Note?
    private let repository: NotesRepository

    init(note: Note?, repository: NotesRepository) {
        self.note = note
        self.repository = repository
        title = note?.title ?? ""
        text = note?.text ?? ""
    }

    var isNew: Bool { note == nil }
    var isTitleTooLong: Bool { title.storedLength > Note.maxTitleLength }
    var isTextTooLong: Bool { text.storedLength > Note.maxTextLength }

    var hasChanges: Bool {
        !isDone && (title != note?.title ?? "" || text != note?.text ?? "")
    }

    var canSave: Bool {
        !isDone && !(title.isBlank && text.isBlank) && !isTitleTooLong && !isTextTooLong
    }

    func save() {
        guard canSave else { return }
        if let note {
            repository.update(id: note.id, title: title, text: text)
        } else {
            repository.create(title: title, text: text)
        }
        isDone = true
    }

    func delete() {
        guard let note, !isDone else { return }
        repository.delete(id: note.id)
        isDone = true
    }
}

extension String {
    var isBlank: Bool { allSatisfy(\.isWhitespace) }

    /// Swift counts an emoji as one character, but the server may count several.
    var storedLength: Int { utf16.count }
}
