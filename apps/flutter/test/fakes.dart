import 'dart:async';

import 'package:notes/data/auth_repository.dart';
import 'package:notes/data/notes_repository.dart';

class FakeAuthRepository implements AuthRepository {
  final _userId = StreamController<String?>.broadcast(sync: true);
  final calls = <String>[];

  /// Complete it, normally or with an error, to finish the request.
  Completer<void> result = Completer();

  @override
  String? currentUserId;

  @override
  Stream<String?> get userId => _userId.stream;

  @override
  Future<void> signIn(String email, String password) =>
      _request('signIn $email');

  @override
  Future<void> signUp(String email, String password) =>
      _request('signUp $email');

  @override
  Future<void> signOut() async => setUser(null);

  void setUser(String? id) => _userId.add(currentUserId = id);

  Future<void> _request(String call) async {
    calls.add(call);
    await result.future;
    setUser('user');
  }
}

class FakeNotesRepository implements NotesRepository {
  FakeNotesRepository([this._stored = const []]);

  final _changes = StreamController<void>.broadcast();
  final writeErrorEvents = StreamController<void>.broadcast();
  List<Note> _stored;
  Exception? readError;

  List<Note> get stored => _stored;
  set stored(List<Note> notes) {
    _stored = notes;
    _changes.add(null);
  }

  @override
  Stream<void> get writeErrors => writeErrorEvents.stream;

  @override
  Stream<List<Note>> notes() async* {
    if (readError case final error?) throw error;
    yield _stored;
    yield* _changes.stream.map((_) => _stored);
  }

  @override
  Stream<Note?> note(String id) =>
      notes().map((notes) => notes.where((note) => note.id == id).firstOrNull);

  @override
  void create(String title, String text) =>
      stored = [..._stored, testNote('new', title: title, text: text)];

  @override
  void update(String id, String title, String text) => stored = [
    for (final note in _stored)
      note.id == id ? testNote(id, title: title, text: text) : note,
  ];

  @override
  void delete(String id) => stored = [
    for (final note in _stored)
      if (note.id != id) note,
  ];
}

Note testNote(String id, {String? title, String? text}) => Note(
  id: id,
  title: title ?? 'Title $id',
  text: text ?? 'Text $id',
  updatedAt: DateTime(2026),
);
