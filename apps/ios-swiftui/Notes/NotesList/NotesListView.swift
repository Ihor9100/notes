import SwiftUI

struct NotesListView: View {
    @State private var model: NotesListModel
    @State private var editor: EditorTarget?
    private let notesRepository: NotesRepository

    private enum EditorTarget: Identifiable {
        case new
        case existing(Note)

        var id: String { note?.id ?? "" }

        var note: Note? {
            if case .existing(let note) = self { note } else { nil }
        }
    }

    init(authRepository: AuthRepository, notesRepository: NotesRepository) {
        self.notesRepository = notesRepository
        _model = State(
            initialValue: NotesListModel(authRepository: authRepository, notesRepository: notesRepository)
        )
    }

    var body: some View {
        NavigationStack {
            content
                .navigationTitle("Notes")
                .toolbar {
                    ToolbarItem(placement: .topBarLeading) {
                        Button("Sign out", systemImage: "rectangle.portrait.and.arrow.right", action: model.signOut)
                    }
                    ToolbarItem(placement: .primaryAction) {
                        Button("Add note", systemImage: "plus") { editor = .new }
                    }
                }
        }
        .task(id: model.attempt) { await model.observeNotes() }
        .task { await model.observeWriteErrors() }
        .sheet(item: $editor) { EditorView(note: $0.note, repository: notesRepository) }
        .alert("A change could not be saved.", isPresented: $model.hasWriteError) {}
    }

    @ViewBuilder
    private var content: some View {
        switch model.state {
        case .loading:
            ProgressView()
        case .failed:
            ContentUnavailableView {
                Label("Could not load your notes.", systemImage: "exclamationmark.triangle")
            } actions: {
                Button("Try again", action: model.retry)
            }
        case .loaded(let notes) where notes.isEmpty:
            ContentUnavailableView("No notes yet", systemImage: "note.text")
        case .loaded(let notes):
            List(notes) { note in
                Button { editor = .existing(note) } label: { NoteRow(note: note) }
            }
            .listStyle(.plain)
            .animation(.default, value: notes)
        }
    }
}

private struct NoteRow: View {
    /// The standard secondary colour is too faint for small text.
    private static let detailColor = Color.primary.opacity(0.7)

    let note: Note
    @Environment(\.dynamicTypeSize) private var textSize

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(note.title.isBlank ? String(localized: "Untitled") : note.title)
                .font(.headline)
                .foregroundStyle(Color.primary)
                .lineLimit(textSize.isAccessibilitySize ? 3 : 1)
            if !note.text.isBlank {
                Text(note.text.trimmingCharacters(in: .whitespacesAndNewlines))
                    .font(.subheadline)
                    .foregroundStyle(Self.detailColor)
                    .lineLimit(textSize.isAccessibilitySize ? 4 : 2)
            }
            Text(note.updatedAt, format: .dateTime.day().month().year().hour().minute())
                .font(.caption)
                .foregroundStyle(Self.detailColor)
        }
    }
}

#if DEBUG
#Preview {
    NotesListView(authRepository: PreviewAuthRepository(), notesRepository: PreviewNotesRepository())
}
#endif
