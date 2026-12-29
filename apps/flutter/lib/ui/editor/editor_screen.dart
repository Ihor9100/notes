import 'dart:math';

import 'package:flutter/foundation.dart';
import 'package:material_ui/material_ui.dart';

import '../../data/notes_repository.dart';
import 'editor_view_model.dart';

/// Edits the note with [noteId], or a new note when it is null.
class EditorScreen extends StatefulWidget {
  const EditorScreen({super.key, required this.notes, this.noteId});

  final NotesRepository notes;
  final String? noteId;

  @override
  State<EditorScreen> createState() => _EditorScreenState();
}

class _EditorScreenState extends State<EditorScreen> {
  late final _viewModel = EditorViewModel(widget.notes, noteId: widget.noteId);

  @override
  void initState() {
    super.initState();
    _viewModel.addListener(_closeWhenDone);
  }

  @override
  void dispose() {
    _viewModel.dispose();
    super.dispose();
  }

  void _closeWhenDone() {
    if (_viewModel.status == EditorStatus.done) Navigator.pop(context);
  }

  Future<void> _delete() async {
    if (await _confirm('Delete this note?', 'Delete')) _viewModel.delete();
  }

  Future<void> _askToDiscard() async {
    final discard = await _confirm('Discard your changes?', 'Discard');
    if (discard && mounted) Navigator.pop(context);
  }

  Future<bool> _confirm(String question, String action) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        content: Text(question),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('Cancel'),
          ),
          TextButton(
            onPressed: () => Navigator.pop(context, true),
            child: Text(action),
          ),
        ],
      ),
    );
    return confirmed ?? false;
  }

  @override
  Widget build(BuildContext context) => ListenableBuilder(
    listenable: _viewModel,
    builder: (context, _) => PopScope(
      canPop: !_viewModel.hasChanges,
      onPopInvokedWithResult: (didPop, _) {
        if (!didPop) _askToDiscard();
      },
      child: Scaffold(
        appBar: AppBar(
          title: Text(_viewModel.isNew ? 'New note' : 'Edit note'),
          actions: [
            if (!_viewModel.isNew)
              IconButton(
                onPressed: _viewModel.isEditing ? _delete : null,
                tooltip: 'Delete',
                icon: const Icon(Icons.delete_outline),
              ),
            TextButton(
              onPressed: _viewModel.canSave ? _viewModel.save : null,
              child: const Text('Save'),
            ),
          ],
        ),
        body: Stack(
          children: [
            SafeArea(
              child: switch (_viewModel.status) {
                EditorStatus.loading => const Center(
                  child: CircularProgressIndicator(),
                ),
                EditorStatus.error => const Center(
                  child: Text('Could not open this note.'),
                ),
                EditorStatus.editing ||
                EditorStatus.done => _Fields(_viewModel),
              },
            ),
            if (_viewModel.hasChanges &&
                defaultTargetPlatform == TargetPlatform.iOS)
              _BackSwipeArea(onSwipe: _askToDiscard),
          ],
        ),
      ),
    ),
  );
}

/// The fields own their text while the user types, so fast typing loses nothing.
class _Fields extends StatelessWidget {
  const _Fields(this.viewModel);

  final EditorViewModel viewModel;

  @override
  Widget build(BuildContext context) => LayoutBuilder(
    builder: (context, constraints) {
      // Fills the screen, but scrolls when the keyboard leaves too little room.
      final minHeight = MediaQuery.textScalerOf(context).scale(240);
      return SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: SizedBox(
          height: max(constraints.maxHeight - 32, minHeight),
          child: _column(),
        ),
      );
    },
  );

  Widget _column() => Column(
    spacing: 12,
    children: [
      TextFormField(
        initialValue: viewModel.title,
        onChanged: viewModel.setTitle,
        decoration: InputDecoration(
          labelText: 'Title',
          errorText: viewModel.isTitleTooLong
              ? _lengthMessage(viewModel.title, Note.maxTitleLength)
              : null,
        ),
        textCapitalization: TextCapitalization.sentences,
        textInputAction: TextInputAction.next,
      ),
      Expanded(
        child: TextFormField(
          initialValue: viewModel.text,
          onChanged: viewModel.setText,
          decoration: InputDecoration(
            labelText: 'Text',
            alignLabelWithHint: true,
            errorText: viewModel.isTextTooLong
                ? _lengthMessage(viewModel.text, Note.maxTextLength)
                : null,
          ),
          textCapitalization: TextCapitalization.sentences,
          textAlignVertical: TextAlignVertical.top,
          expands: true,
          maxLines: null,
        ),
      ),
    ],
  );

  String _lengthMessage(String value, int limit) =>
      '${value.length} of $limit characters';
}

/// Flutter turns the iPhone's back swipe off while a screen has unsaved changes,
/// so without this the swipe would do nothing instead of asking.
class _BackSwipeArea extends StatelessWidget {
  const _BackSwipeArea({required this.onSwipe});

  final VoidCallback onSwipe;

  @override
  Widget build(BuildContext context) => PositionedDirectional(
    start: 0,
    top: 0,
    bottom: 0,
    width: 20,
    child: GestureDetector(
      excludeFromSemantics: true,
      behavior: HitTestBehavior.translucent,
      onHorizontalDragEnd: (details) {
        final isLeftToRight = Directionality.of(context) == TextDirection.ltr;
        final speed = details.primaryVelocity ?? 0;
        if (isLeftToRight ? speed > 0 : speed < 0) onSwipe();
      },
    ),
  );
}
