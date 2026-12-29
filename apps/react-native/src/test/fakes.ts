import type { AuthRepository } from '@/data/AuthRepository';
import type { Note, NotesRepository } from '@/data/NotesRepository';

export class FakeAuthRepository implements AuthRepository {
  readonly calls: string[] = [];

  /** Replace it to make a request wait or fail. */
  result: Promise<void> = Promise.resolve();

  private userId: string | null = null;
  private readonly listeners = new Set<(userId: string | null) => void>();

  onUserIdChange(listener: (userId: string | null) => void) {
    this.listeners.add(listener);
    listener(this.userId);
    return () => {
      this.listeners.delete(listener);
    };
  }

  signIn(email: string) {
    return this.request(`signIn ${email}`);
  }

  signUp(email: string) {
    return this.request(`signUp ${email}`);
  }

  signOut() {
    this.setUserId(null);
  }

  private async request(call: string) {
    this.calls.push(call);
    await this.result;
    this.setUserId('user');
  }

  private setUserId(userId: string | null) {
    this.userId = userId;
    this.listeners.forEach((listener) => listener(userId));
  }
}

export class FakeNotesRepository implements NotesRepository {
  readError = false;
  private readonly listeners = new Set<() => void>();

  constructor(public notes: Note[] = []) {}

  onNotesChange(listener: (notes: Note[]) => void, onError: () => void) {
    const notify = () => (this.readError ? onError() : listener(this.notes));
    this.listeners.add(notify);
    notify();
    return () => {
      this.listeners.delete(notify);
    };
  }

  onWriteError() {
    return () => {};
  }

  async getNote(id: string) {
    if (this.readError) throw new Error('Offline');
    return this.notes.find((note) => note.id === id) ?? null;
  }

  create(title: string, text: string) {
    this.setNotes([...this.notes, { ...note(`new${this.notes.length}`), title, text }]);
  }

  update(id: string, title: string, text: string) {
    this.setNotes(this.notes.map((note) => (note.id === id ? { ...note, title, text } : note)));
  }

  delete(id: string) {
    this.setNotes(this.notes.filter((note) => note.id !== id));
  }

  setNotes(notes: Note[]) {
    this.notes = notes;
    this.listeners.forEach((notify) => notify());
  }
}

export function note(id: string): Note {
  return { id, title: `Title ${id}`, text: `Text ${id}`, updatedAt: new Date(0) };
}
