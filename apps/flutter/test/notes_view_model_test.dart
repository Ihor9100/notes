import 'package:flutter_test/flutter_test.dart';
import 'package:notes/data/notes_repository.dart';
import 'package:notes/ui/notes/notes_view_model.dart';

import 'fakes.dart';

void main() {
  late FakeAuthRepository auth;
  late FakeNotesRepository notes;

  setUp(() {
    auth = FakeAuthRepository()..currentUserId = 'user';
    notes = FakeNotesRepository([testNote('1')]);
  });

  NotesViewModel create() {
    final viewModel = NotesViewModel(auth, notes);
    addTearDown(viewModel.dispose);
    return viewModel;
  }

  Matcher showsNotes(List<Note> expected) =>
      isA<NotesContent>().having((state) => state.notes, 'notes', expected);

  test('starts loading, then follows the repository', () async {
    final viewModel = create();
    expect(viewModel.state, isA<NotesLoading>());
    await pumpEventQueue();
    expect(viewModel.state, showsNotes(notes.stored));

    notes.stored = [];
    await pumpEventQueue();
    expect(viewModel.state, showsNotes([]));
  });

  test('a failed load can be retried', () async {
    notes.readError = Exception('Offline');
    final viewModel = create();
    await pumpEventQueue();
    expect(viewModel.state, isA<NotesError>());

    notes.readError = null;
    viewModel.retry();
    expect(viewModel.state, isA<NotesLoading>());
    await pumpEventQueue();
    expect(viewModel.state, showsNotes(notes.stored));
  });

  test('signs out', () async {
    await create().signOut();
    expect(auth.currentUserId, isNull);
  });
}
