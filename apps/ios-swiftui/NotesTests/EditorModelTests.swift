import Testing
@testable import Notes

struct EditorModelTests {
    private let repository = FakeNotesRepository(.sample)

    @Test func aNewNoteNeedsATitleOrText() {
        let model = EditorModel(note: nil, repository: repository)
        #expect(!model.canSave)
        model.title = "  "
        #expect(!model.canSave)
        model.text = "Text"
        #expect(model.canSave)
    }

    @Test func fieldsOverTheirLimitCannotBeSaved() {
        let model = EditorModel(note: nil, repository: repository)
        model.title = String(repeating: "a", count: Note.maxTitleLength)
        model.text = String(repeating: "a", count: Note.maxTextLength)
        #expect(model.canSave)
        model.title += "a"
        #expect(!model.canSave)
        model.title = ""
        model.text += "a"
        #expect(!model.canSave)
    }

    @Test func emojiCountTheWayTheServerCountsThem() {
        let model = EditorModel(note: nil, repository: repository)
        model.title = String(repeating: "👨‍👩‍👧‍👦", count: 100)
        #expect(model.isTitleTooLong)
    }

    @Test func savingANewNoteTwiceCreatesItOnce() {
        let model = EditorModel(note: nil, repository: repository)
        model.title = "New"
        model.save()
        model.save()
        #expect(repository.stored.map(\.title) == ["Title", "New"])
        #expect(model.isDone)
    }

    @Test func anExistingNoteIsUpdated() {
        let model = EditorModel(note: .sample, repository: repository)
        #expect(!model.hasChanges)
        model.text = "Changed"
        #expect(model.hasChanges)
        model.save()
        #expect(repository.stored.map(\.text) == ["Changed"])
        #expect(!model.hasChanges)
    }

    @Test func anExistingNoteIsDeleted() {
        let model = EditorModel(note: .sample, repository: repository)
        model.delete()
        #expect(repository.stored.isEmpty)
        #expect(model.isDone)
    }
}
