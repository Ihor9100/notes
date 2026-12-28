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
                } footer: {
                    if model.isTitleTooLong {
                        LengthMessage(value: model.title, limit: Note.maxTitleLength)
                    }
                }
                Section {
                    TextField("Text", text: $model.text, axis: .vertical)
                        .lineLimit(8...)
                } footer: {
                    if model.isTextTooLong {
                        LengthMessage(value: model.text, limit: Note.maxTextLength)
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

private struct LengthMessage: View {
    let value: String
    let limit: Int

    var body: some View {
        Text("\(value.storedLength) of \(limit) characters").foregroundStyle(.red)
    }
}

#if DEBUG
#Preview {
    EditorView(note: PreviewNotesRepository.sample[0], repository: PreviewNotesRepository())
}
#endif
