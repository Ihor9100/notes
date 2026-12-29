import { useEffect, useRef, useState } from 'react';

import { MAX_TEXT_LENGTH, MAX_TITLE_LENGTH, type NotesRepository } from '@/data/NotesRepository';

/** `done` means that the note was saved, deleted or discarded, and the screen is closing. */
type Status = 'loading' | 'editing' | 'error' | 'done';

/** Edits the note with `noteId`, or a new note when it is null. */
export function useEditor(noteId: string | null, repository: NotesRepository) {
  const [status, setStatus] = useState<Status>(noteId === null ? 'editing' : 'loading');
  const [title, setTitle] = useState('');
  const [text, setText] = useState('');
  const [saved, setSaved] = useState({ title: '', text: '' });
  // Known at once, unlike state, so a quick second tap cannot save a new note twice.
  const isFinished = useRef(false);

  useEffect(() => {
    if (noteId === null) return;
    let isCurrent = true;
    repository
      .getNote(noteId)
      .catch((error: unknown) => {
        console.warn('Could not read a note', error);
        return null;
      })
      .then((note) => {
        if (!isCurrent) return;
        if (note) {
          setTitle(note.title);
          setText(note.text);
          setSaved(note);
        }
        setStatus(note ? 'editing' : 'error');
      });
    return () => {
      isCurrent = false;
    };
  }, [noteId, repository]);

  const isTitleTooLong = title.length > MAX_TITLE_LENGTH;
  const isTextTooLong = text.length > MAX_TEXT_LENGTH;
  const isBlank = title.trim() === '' && text.trim() === '';
  const canSave = status === 'editing' && !isBlank && !isTitleTooLong && !isTextTooLong;

  // These three return true when the screen should close.

  function save() {
    if (!canSave || isFinished.current) return false;
    if (noteId === null) {
      repository.create(title, text);
    } else {
      repository.update(noteId, title, text);
    }
    return finish();
  }

  function remove() {
    if (noteId === null || status !== 'editing' || isFinished.current) return false;
    repository.delete(noteId);
    return finish();
  }

  function discard() {
    return !isFinished.current && finish();
  }

  function finish() {
    isFinished.current = true;
    setStatus('done');
    return true;
  }

  return {
    status,
    title,
    text,
    isTitleTooLong,
    isTextTooLong,
    hasChanges: status === 'editing' && (title !== saved.title || text !== saved.text),
    canSave,
    setTitle,
    setText,
    save,
    remove,
    discard,
  };
}
