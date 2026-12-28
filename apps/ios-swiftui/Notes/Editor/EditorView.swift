import SwiftUI

struct EditorView: View {
    @State private var model: EditorModel
    @State private var isConfirmingDelete = false
    @State private var isConfirmingDiscard = false
    @Environment(\.dismiss) private var dismiss

    init(note: Note?, repository: NotesRepository) {
        _model = State(initialValue: EditorModel(note: note, repository: repository))
    }

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    TextField("Title", text: $model.title)
                        .accessibilityLabel("Title")
                } footer: {
                    if model.isTitleTooLong {
                        ErrorMessage(value: model.title, limit: Note.maxTitleLength)
                    }
                }
                Section {
                    TextField("Text", text: $model.text, axis: .vertical)
                        .accessibilityLabel("Text")
                        .lineLimit(8...)
                } footer: {
                    if model.isTextTooLong {
                        ErrorMessage(value: model.text, limit: Note.maxTextLength)
                    }
                }
                if !model.isNew {
                    Section {
                        Button("Delete note", role: .destructive) { isConfirmingDelete = true }
                            .confirmationDialog("Delete this note?", isPresented: $isConfirmingDelete, titleVisibility: .visible) {
                                Button("Delete", role: .destructive, action: model.delete)
                            }
                    }
                }
            }
            .navigationTitle(model.isNew ? "New note" : "Edit note")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") {
                        if model.hasChanges { isConfirmingDiscard = true } else { dismiss() }
                    }
                    .confirmationDialog("Discard your changes?", isPresented: $isConfirmingDiscard, titleVisibility: .visible) {
                        Button("Discard", role: .destructive) { dismiss() }
                    }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Save", action: model.save).disabled(!model.canSave)
                }
            }
        }
        // Swiping the sheet away must not lose changes without asking.
        .interactiveDismissDisabled(model.hasChanges)
        .onChange(of: model.isDone) { dismiss() }
    }
}

private extension ErrorMessage {
    init(value: String, limit: Int) {
        self.init(message: "\(value.storedLength) of \(limit) characters")
    }
}

#if DEBUG
#Preview {
    EditorView(note: PreviewNotesRepository.sample[0], repository: PreviewNotesRepository())
}
#endif
