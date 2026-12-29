import type { Unsubscribe } from './AuthRepository';

export const MAX_TITLE_LENGTH = 200;
export const MAX_TEXT_LENGTH = 20_000;

export type Note = {
  id: string;
  title: string;
  text: string;
  updatedAt: Date;
};

/**
 * The signed-in user's notes.
 *
 * Writes return at once and sync in the background, so they also work offline.
 * If the server later rejects one, the `onWriteError` listeners are called.
 */
export interface NotesRepository {
  /** All notes, most recently updated first, now and on every change. */
  onNotesChange(listener: (notes: Note[]) => void, onError: () => void): Unsubscribe;
  onWriteError(listener: () => void): Unsubscribe;

  /** One note, or null if it does not exist. */
  getNote(id: string): Promise<Note | null>;

  create(title: string, text: string): void;
  update(id: string, title: string, text: string): void;
  delete(id: string): void;
}
