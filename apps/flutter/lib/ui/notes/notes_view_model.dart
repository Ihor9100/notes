import 'dart:async';

import 'package:flutter/foundation.dart';

import '../../data/auth_repository.dart';
import '../../data/notes_repository.dart';

sealed class NotesState {}

class NotesLoading extends NotesState {}

class NotesError extends NotesState {}

class NotesContent extends NotesState {
  NotesContent(this.notes);

  final List<Note> notes;
}

class NotesViewModel extends ChangeNotifier {
  NotesViewModel(this._auth, this._notes) {
    _load();
  }

  final AuthRepository _auth;
  final NotesRepository _notes;
  late StreamSubscription<List<Note>> _subscription;
  NotesState _state = NotesLoading();

  NotesState get state => _state;

  Stream<void> get writeErrors => _notes.writeErrors;

  void retry() {
    _subscription.cancel();
    _setState(NotesLoading());
    _load();
  }

  Future<void> signOut() {
    // Otherwise the live list ends with an error once the user is gone.
    _subscription.cancel();
    return _auth.signOut();
  }

  @override
  void dispose() {
    _subscription.cancel();
    super.dispose();
  }

  void _load() {
    _subscription = _notes.notes().listen(
      (notes) => _setState(NotesContent(notes)),
      onError: (Object error) {
        debugPrint('Could not load the notes: $error');
        _setState(NotesError());
      },
    );
  }

  void _setState(NotesState state) {
    _state = state;
    notifyListeners();
  }
}
