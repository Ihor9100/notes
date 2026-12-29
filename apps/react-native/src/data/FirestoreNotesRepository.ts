import type { Auth } from '@react-native-firebase/auth';
import {
  addDoc,
  collection,
  deleteDoc,
  doc,
  type DocumentSnapshot,
  type Firestore,
  getDoc,
  getDocFromCache,
  onSnapshot,
  orderBy,
  query,
  serverTimestamp,
  type Timestamp,
  updateDoc,
} from '@react-native-firebase/firestore';

import type { Note, NotesRepository } from './NotesRepository';

export class FirestoreNotesRepository implements NotesRepository {
  private readonly writeErrorListeners = new Set<() => void>();

  constructor(
    private readonly auth: Auth,
    private readonly firestore: Firestore,
  ) {}

  onNotesChange(listener: (notes: Note[]) => void, onError: () => void) {
    return onSnapshot(
      query(this.collection, orderBy('updatedAt', 'desc')),
      (snapshot) => listener(snapshot.docs.map(toNote)),
      (error) => {
        console.warn('Could not read the notes', error);
        onError();
      },
    );
  }

  onWriteError(listener: () => void) {
    this.writeErrorListeners.add(listener);
    return () => {
      this.writeErrorListeners.delete(listener);
    };
  }

  async getNote(id: string) {
    const ref = doc(this.collection, id);
    // The list keeps the cache up to date, and offline the server would only cost time.
    const snapshot = await getDocFromCache(ref).catch(() => getDoc(ref));
    return snapshot.exists() ? toNote(snapshot) : null;
  }

  create(title: string, text: string) {
    this.write(
      addDoc(this.collection, {
        title,
        text,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      }),
    );
  }

  update(id: string, title: string, text: string) {
    this.write(updateDoc(doc(this.collection, id), { title, text, updatedAt: serverTimestamp() }));
  }

  delete(id: string) {
    this.write(deleteDoc(doc(this.collection, id)));
  }

  /** Nobody waits for `result`: it settles when the server answers, so offline only much later. */
  private write(result: Promise<unknown>) {
    result.catch((error: unknown) => {
      console.warn('The server rejected a change', error);
      this.writeErrorListeners.forEach((listener) => listener());
    });
  }

  private get collection() {
    const user = this.auth.currentUser;
    if (!user) throw new Error('Not signed in');
    return collection(this.firestore, 'users', user.uid, 'notes');
  }
}

function toNote(snapshot: DocumentSnapshot): Note {
  // The server's time is unknown until a write syncs, so use the local estimate.
  const data = snapshot.data({ serverTimestamps: 'estimate' });
  return {
    id: snapshot.id,
    title: (data?.title as string | undefined) ?? '',
    text: (data?.text as string | undefined) ?? '',
    updatedAt: (data?.updatedAt as Timestamp | null | undefined)?.toDate() ?? new Date(0),
  };
}
