import Testing
@testable import Notes

struct NotesListModelTests {
    private let auth = FakeAuthRepository()
    private let notes = FakeNotesRepository(.sample)
    private let model: NotesListModel

    init() {
        model = NotesListModel(authRepository: auth, notesRepository: notes)
    }

    @Test func startsLoadingThenShowsTheNotes() async {
        #expect(model.state == .loading)
        await model.observeNotes()
        #expect(model.state == .loaded([.sample]))
    }

    @Test func aFailedLoadCanBeRetried() async {
        notes.readError = AuthError.unknown
        await model.observeNotes()
        #expect(model.state == .failed)

        notes.readError = nil
        model.retry()
        #expect(model.state == .loading)
        #expect(model.attempt == 1)
        await model.observeNotes()
        #expect(model.state == .loaded([.sample]))
    }

    @Test func reportsRejectedWrites() async {
        await model.observeWriteErrors()
        #expect(model.hasWriteError)
    }

    @Test func signsOut() {
        auth.currentUserID = "user"
        model.signOut()
        #expect(auth.currentUserID == nil)
    }
}
