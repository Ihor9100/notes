import 'dart:async';

import 'package:flutter/foundation.dart';

import '../../data/notes_repository.dart';

enum EditorStatus { loading, editing, error, done }

/// Edits the note with [noteId], or a new note when it is null.
class EditorViewModel extends ChangeNotifier {
  EditorViewModel(this._notes, {this.noteId}) {
    if (noteId case final id?) _load(id);
  }

  final NotesRepository _notes;
  final String? noteId;
  StreamSubscription<Note?>? _subscription;
  late EditorStatus _status = isNew
      ? EditorStatus.editing
      : EditorStatus.loading;
  String _title = '';
  String _text = '';
  String _savedTitle = '';
  String _savedText = '';

  EditorStatus get status => _status;
  String get title => _title;
  String get text => _text;
  bool get isNew => noteId == null;
  bool get isEditing => _status == EditorStatus.editing;
  bool get isTitleTooLong => _title.length > Note.maxTitleLength;
  bool get isTextTooLong => _text.length > Note.maxTextLength;
  bool get hasChanges =>
      isEditing && (_title != _savedTitle || _text != _savedText);
  bool get canSave =>
      isEditing &&
      (_title.trim().isNotEmpty || _text.trim().isNotEmpty) &&
      !isTitleTooLong &&
      !isTextTooLong;

  void setTitle(String title) {
    _title = title;
    notifyListeners();
  }

  void setText(String text) {
    _text = text;
    notifyListeners();
  }

  void save() {
    if (!canSave) return;
    if (noteId case final id?) {
      _notes.update(id, _title, _text);
    } else {
      _notes.create(_title, _text);
    }
    _setStatus(EditorStatus.done);
  }

  void delete() {
    final id = noteId;
    if (id == null || !isEditing) return;
    _notes.delete(id);
    _setStatus(EditorStatus.done);
  }

  @override
  void dispose() {
    _subscription?.cancel();
    super.dispose();
  }

  /// Takes only the first value: later changes must not replace what the user
  /// is typing.
  void _load(String id) {
    _subscription = _notes
        .note(id)
        .take(1)
        .listen(
          (note) {
            if (note == null) return _setStatus(EditorStatus.error);
            _title = _savedTitle = note.title;
            _text = _savedText = note.text;
            _setStatus(EditorStatus.editing);
          },
          onError: (Object error) {
            debugPrint('Could not open the note: $error');
            _setStatus(EditorStatus.error);
          },
        );
  }

  void _setStatus(EditorStatus status) {
    _status = status;
    notifyListeners();
  }
}
