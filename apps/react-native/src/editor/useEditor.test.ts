import { act, renderHook } from '@testing-library/react-native';

import { MAX_TEXT_LENGTH, MAX_TITLE_LENGTH } from '@/data/NotesRepository';
import { FakeNotesRepository, note } from '@/test/fakes';

import { useEditor } from './useEditor';

async function setUp(noteId: string | null, repository = new FakeNotesRepository([note('1')])) {
  const { result } = await renderHook(() => useEditor(noteId, repository));
  return { repository, editor: result };
}

test('a new note needs a title or text', async () => {
  const { editor } = await setUp(null);
  expect(editor.current.canSave).toBe(false);
  await act(() => editor.current.setTitle('  '));
  expect(editor.current.canSave).toBe(false);
  await act(() => editor.current.setText('Text'));
  expect(editor.current.canSave).toBe(true);
});

test('fields over their limit cannot be saved', async () => {
  const { editor } = await setUp(null);
  await act(() => {
    editor.current.setTitle('a'.repeat(MAX_TITLE_LENGTH));
    editor.current.setText('a'.repeat(MAX_TEXT_LENGTH));
  });
  expect(editor.current.canSave).toBe(true);
  await act(() => editor.current.setTitle('a'.repeat(MAX_TITLE_LENGTH + 1)));
  expect(editor.current.canSave).toBe(false);
  await act(() => {
    editor.current.setTitle('');
    editor.current.setText('a'.repeat(MAX_TEXT_LENGTH + 1));
  });
  expect(editor.current.canSave).toBe(false);
});

test('a new note is created once', async () => {
  const { editor, repository } = await setUp(null);
  await act(() => editor.current.setTitle('New'));
  await act(() => {
    expect(editor.current.save()).toBe(true);
    expect(editor.current.save()).toBe(false);
  });
  expect(repository.notes.map((it) => it.title)).toEqual(['Title 1', 'New']);
  expect(editor.current.status).toBe('done');
});

test('an existing note is loaded and updated', async () => {
  const { editor, repository } = await setUp('1');
  expect(editor.current.title).toBe('Title 1');
  expect(editor.current.hasChanges).toBe(false);

  await act(() => editor.current.setText('Changed'));
  expect(editor.current.hasChanges).toBe(true);
  await act(() => editor.current.save());
  expect(repository.notes).toEqual([{ ...note('1'), text: 'Changed' }]);
  expect(editor.current.hasChanges).toBe(false);
});

test('an existing note is deleted', async () => {
  const { editor, repository } = await setUp('1');
  await act(() => expect(editor.current.remove()).toBe(true));
  expect(repository.notes).toEqual([]);
  expect(editor.current.status).toBe('done');
});

test('changes can be discarded', async () => {
  const { editor, repository } = await setUp('1');
  await act(() => editor.current.setText('Changed'));
  await act(() => expect(editor.current.discard()).toBe(true));
  expect(repository.notes).toEqual([note('1')]);
  expect(editor.current.hasChanges).toBe(false);
  expect(editor.current.status).toBe('done');
});

test('a missing or unreadable note shows an error', async () => {
  const missing = await setUp('missing');
  expect(missing.editor.current.status).toBe('error');

  jest.spyOn(console, 'warn').mockImplementation(() => {});
  const repository = new FakeNotesRepository([note('1')]);
  repository.readError = true;
  const unreadable = await setUp('1', repository);
  expect(unreadable.editor.current.status).toBe('error');
});
