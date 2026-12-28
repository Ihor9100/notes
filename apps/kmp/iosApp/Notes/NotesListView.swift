import Shared
import SwiftUI

struct NotesListView: View {
    @State private var viewModel: NotesViewModel
    @State private var state: NotesState
    @State private var editor: Editor?
    @State private var hasWriteError = false
    private let openEditor: (_ noteID: String?) -> EditorViewModel

    private struct Editor: Identifiable {
        let id = UUID()
        let viewModel: EditorViewModel
    }

    init(viewModel: NotesViewModel, openEditor: @escaping (_ noteID: String?) -> EditorViewModel) {
        _viewModel = State(initialValue: viewModel)
        _state = State(initialValue: viewModel.state.value)
        self.openEditor = openEditor
    }

    var body: some View {
        NavigationStack {
            content
                .navigationTitle("Notes")
                .toolbar {
                    ToolbarItem(placement: .topBarLeading) {
                        Button("Sign out", systemImage: "rectangle.portrait.and.arrow.right", action: viewModel.onSignOut)
                    }
                    ToolbarItem(placement: .primaryAction) {
                        Button("Add note", systemImage: "plus") { edit(nil) }
                    }
                }
        }
        .follow(viewModel.state, into: $state)
        .collect(flow: viewModel.writeErrors) { _ in hasWriteError = true }
        .sheet(item: $editor) { EditorView(viewModel: $0.viewModel) }
        .alert("A change could not be saved.", isPresented: $hasWriteError) {}
    }

    @ViewBuilder
    private var content: some View {
        switch onEnum(of: state) {
        case .loading:
            ProgressView()
        case .error:
            ContentUnavailableView {
                Label("Could not load your notes.", systemImage: "exclamationmark.triangle")
            } actions: {
                Button("Try again", action: viewModel.onRetry)
            }
        case .content(let content) where content.notes.isEmpty:
            ContentUnavailableView("No notes yet", systemImage: "note.text")
        case .content(let content):
            List(content.notes, id: \.id) { note in
                Button { edit(note) } label: { NoteRow(note: note) }
            }
            .listStyle(.plain)
            .animation(.default, value: content.notes)
        }
    }

    private func edit(_ note: Note?) {
        editor = Editor(viewModel: openEditor(note?.id))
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
            Text(note.updatedAt.date, format: .dateTime.day().month().year().hour().minute())
                .font(.caption)
                .foregroundStyle(Self.detailColor)
        }
    }
}

private extension KotlinInstant {
    var date: Date { Date(timeIntervalSince1970: Double(toEpochMilliseconds()) / 1000) }
}

private extension String {
    var isBlank: Bool { allSatisfy(\.isWhitespace) }
}
