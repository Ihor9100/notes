import { useEffect, useState } from 'react';

import type { Note, NotesRepository } from '@/data/NotesRepository';

type NotesState = { status: 'loading' } | { status: 'error' } | { status: 'loaded'; notes: Note[] };

/** The live notes list. */
export function useNotes(repository: NotesRepository) {
  const [state, setState] = useState<NotesState>({ status: 'loading' });
  const [attempt, setAttempt] = useState(0);

  useEffect(
    () =>
      repository.onNotesChange(
        (notes) => setState({ status: 'loaded', notes }),
        () => setState({ status: 'error' }),
      ),
    [repository, attempt],
  );

  function retry() {
    setState({ status: 'loading' });
    setAttempt((value) => value + 1);
  }

  return { state, retry };
}
