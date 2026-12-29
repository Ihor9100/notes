import 'dart:async';

import 'package:cloud_firestore/cloud_firestore.dart';
import 'package:firebase_auth/firebase_auth.dart';
import 'package:flutter/foundation.dart';

class Note {
  const Note({
    required this.id,
    required this.title,
    required this.text,
    required this.updatedAt,
  });

  static const maxTitleLength = 200;
  static const maxTextLength = 20000;

  final String id;
  final String title;
  final String text;
  final DateTime updatedAt;
}

/// The signed-in user's notes.
///
/// Writes return at once and sync in the background, so they also work offline.
/// If the server later rejects one, [writeErrors] emits.
abstract interface class NotesRepository {
  Stream<void> get writeErrors;

  /// All notes, most recently updated first.
  Stream<List<Note>> notes();

  /// One note, or null if it does not exist.
  Stream<Note?> note(String id);

  void create(String title, String text);
  void update(String id, String title, String text);
  void delete(String id);
}

class FirestoreNotesRepository implements NotesRepository {
  FirestoreNotesRepository(this._auth, this._firestore);

  final FirebaseAuth _auth;
  final FirebaseFirestore _firestore;
  final _writeErrors = StreamController<void>.broadcast();

  /// When each note was last saved on this phone. The server's time is unknown
  /// until a write syncs, and FlutterFire has no estimate for live queries.
  final _savedAt = <String, DateTime>{};

  CollectionReference<Map<String, dynamic>> get _collection => _firestore
      .collection('users')
      .doc(_auth.currentUser!.uid)
      .collection('notes');

  @override
  Stream<void> get writeErrors => _writeErrors.stream;

  @override
  Stream<List<Note>> notes() => _collection
      .orderBy('updatedAt', descending: true)
      .snapshots()
      .map((snapshot) => snapshot.docs.map(_toNote).toList());

  @override
  Stream<Note?> note(String id) => _collection
      .doc(id)
      .snapshots()
      .map((snapshot) => snapshot.exists ? _toNote(snapshot) : null);

  @override
  void create(String title, String text) {
    final document = _collection.doc();
    _savedAt[document.id] = DateTime.now();
    _watch(
      document.set({
        'title': title,
        'text': text,
        'createdAt': FieldValue.serverTimestamp(),
        'updatedAt': FieldValue.serverTimestamp(),
      }),
    );
  }

  @override
  void update(String id, String title, String text) {
    _savedAt[id] = DateTime.now();
    _watch(
      _collection.doc(id).update({
        'title': title,
        'text': text,
        'updatedAt': FieldValue.serverTimestamp(),
      }),
    );
  }

  @override
  void delete(String id) => _watch(_collection.doc(id).delete());

  /// [write] finishes only when the server answers, which offline is after the
  /// connection returns. So nothing waits for it.
  void _watch(Future<void> write) {
    unawaited(
      write.onError<FirebaseException>((error, _) {
        debugPrint('The server rejected a change: $error');
        _writeErrors.add(null);
      }),
    );
  }

  Note _toNote(DocumentSnapshot<Map<String, dynamic>> snapshot) {
    final data = snapshot.data()!;
    return Note(
      id: snapshot.id,
      title: data['title'] as String? ?? '',
      text: data['text'] as String? ?? '',
      updatedAt:
          (data['updatedAt'] as Timestamp?)?.toDate() ??
          _savedAt[snapshot.id] ??
          DateTime.now(),
    );
  }
}
