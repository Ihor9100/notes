import 'package:flutter_test/flutter_test.dart';
import 'package:notes/data/notes_repository.dart';
import 'package:notes/ui/editor/editor_view_model.dart';

import 'fakes.dart';

void main() {
  late FakeNotesRepository notes;

  setUp(() => notes = FakeNotesRepository([testNote('1')]));

  Future<EditorViewModel> open([String? noteId]) async {
    final viewModel = EditorViewModel(notes, noteId: noteId);
    addTearDown(viewModel.dispose);
    await pumpEventQueue();
    return viewModel;
  }

  test('a new note needs a title or text', () async {
    final viewModel = await open();
    expect(viewModel.canSave, isFalse);
    viewModel.setTitle('  ');
    expect(viewModel.canSave, isFalse);
    viewModel.setText('Text');
    expect(viewModel.canSave, isTrue);
  });

  test('fields over their limit cannot be saved', () async {
    final viewModel = await open();
    viewModel.setTitle('a' * Note.maxTitleLength);
    viewModel.setText('a' * Note.maxTextLength);
    expect(viewModel.canSave, isTrue);
    viewModel.setTitle('a' * (Note.maxTitleLength + 1));
    expect(viewModel.canSave, isFalse);
    viewModel.setTitle('');
    viewModel.setText('a' * (Note.maxTextLength + 1));
    expect(viewModel.canSave, isFalse);
  });

  test('saving a new note twice creates it once', () async {
    final viewModel = await open();
    viewModel.setTitle('New');
    viewModel.save();
    viewModel.save();
    expect(notes.stored.map((note) => note.title), ['Title 1', 'New']);
    expect(viewModel.status, EditorStatus.done);
  });

  test('an existing note is loaded and updated', () async {
    final viewModel = await open('1');
    expect(viewModel.title, 'Title 1');
    expect(viewModel.hasChanges, isFalse);

    viewModel.setText('Changed');
    expect(viewModel.hasChanges, isTrue);
    viewModel.save();
    expect(notes.stored.single.title, 'Title 1');
    expect(notes.stored.single.text, 'Changed');
    expect(viewModel.hasChanges, isFalse);
  });

  test('a change from another phone does not replace what is typed', () async {
    final viewModel = await open('1');
    viewModel.setText('Typed here');
    notes.update('1', 'Title 1', 'From another phone');
    await pumpEventQueue();
    expect(viewModel.text, 'Typed here');
  });

  test('an existing note is deleted', () async {
    final viewModel = await open('1');
    viewModel.delete();
    expect(notes.stored, isEmpty);
    expect(viewModel.status, EditorStatus.done);
  });

  test('a missing or unreadable note shows an error', () async {
    expect((await open('missing')).status, EditorStatus.error);
    notes.readError = Exception('Offline');
    expect((await open('1')).status, EditorStatus.error);
  });
}
