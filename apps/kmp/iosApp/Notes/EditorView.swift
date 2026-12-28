import Shared
import SwiftUI

struct EditorView: View {
    @State private var viewModel: EditorViewModel
    @State private var state: EditorState
    @State private var isConfirmingDelete = false
    @State private var isConfirmingDiscard = false
    @Environment(\.dismiss) private var dismiss

    init(viewModel: EditorViewModel) {
        _viewModel = State(initialValue: viewModel)
        _state = State(initialValue: viewModel.state.value)
    }

    var body: some View {
        NavigationStack {
            content
                .navigationTitle(state.isNew ? "New note" : "Edit note")
                .navigationBarTitleDisplayMode(.inline)
                .toolbar {
                    ToolbarItem(placement: .cancellationAction) {
                        Button("Cancel") {
                            if state.hasChanges { isConfirmingDiscard = true } else { dismiss() }
                        }
                        .confirmationDialog("Discard your changes?", isPresented: $isConfirmingDiscard, titleVisibility: .visible) {
                            Button("Discard", role: .destructive) { dismiss() }
                        }
                    }
                    ToolbarItem(placement: .confirmationAction) {
                        Button("Save", action: viewModel.onSave).disabled(!state.canSave)
                    }
                }
        }
        // Swiping the sheet away must not lose changes without asking.
        .interactiveDismissDisabled(state.hasChanges)
        .follow(viewModel.state, into: $state)
        .onChange(of: state.status) {
            if state.status == .done { dismiss() }
        }
    }

    @ViewBuilder
    private var content: some View {
        switch state.status {
        case .loading:
            ProgressView()
        case .error:
            ContentUnavailableView("Could not open this note.", systemImage: "exclamationmark.triangle")
        case .editing, .done:
            fields
        }
    }

    private var fields: some View {
        Form {
            Section {
                TextField("Title", text: title)
                    .accessibilityLabel("Title")
            } footer: {
                if state.isTitleTooLong {
                    ErrorMessage(value: state.title, limit: Note.companion.MAX_TITLE_LENGTH)
                }
            }
            Section {
                TextField("Text", text: text, axis: .vertical)
                    .accessibilityLabel("Text")
                    .lineLimit(8...)
            } footer: {
                if state.isTextTooLong {
                    ErrorMessage(value: state.text, limit: Note.companion.MAX_TEXT_LENGTH)
                }
            }
            if !state.isNew {
                Section {
                    Button("Delete note", role: .destructive) { isConfirmingDelete = true }
                        .confirmationDialog("Delete this note?", isPresented: $isConfirmingDelete, titleVisibility: .visible) {
                            Button("Delete", role: .destructive, action: viewModel.onDelete)
                        }
                }
            }
        }
    }

    // Reading the state back at once keeps the text field and the view model in step.
    private var title: Binding<String> {
        Binding { state.title } set: {
            viewModel.onTitleChange(title: $0)
            state = viewModel.state.value
        }
    }

    private var text: Binding<String> {
        Binding { state.text } set: {
            viewModel.onTextChange(text: $0)
            state = viewModel.state.value
        }
    }
}

private extension ErrorMessage {
    /// Kotlin counts UTF-16 units, so an emoji can count as several characters.
    init(value: String, limit: Int32) {
        self.init(message: "\(value.utf16.count) of \(Int(limit)) characters")
    }
}
