/** Talks to the Firebase emulators directly, with administrator rights. */

const auth = 'http://localhost:9099/identitytoolkit.googleapis.com/v1';
const firestore = 'http://localhost:8080/v1';

export type Account = { email: string; password: string; userId: string };

export async function createAccount(): Promise<Account> {
  const email = `rn-${crypto.randomUUID()}@example.com`;
  const password = 'test-password';
  const { localId } = await request<{ localId: string }>(`${auth}/accounts:signUp?key=demo`, 'POST', {
    email,
    password,
  });
  return { email, password, userId: localId };
}

/** Deletes one account and its notes. */
export async function deleteAccount({ userId }: Account) {
  for (const { name } of await noteDocuments(userId)) await request(`${firestore}/${name}`, 'DELETE');
  await request(`${auth}/projects/demo-notes/accounts:delete`, 'POST', { localId: userId });
}

/** The titles of the notes that have reached the server. */
export async function noteTitles({ userId }: Account) {
  return (await noteDocuments(userId)).map((note) => note.fields.title.stringValue);
}

type NoteDocument = { name: string; fields: { title: { stringValue: string } } };

async function noteDocuments(userId: string) {
  const path = `projects/demo-notes/databases/(default)/documents/users/${userId}/notes`;
  const { documents = [] } = await request<{ documents?: NoteDocument[] }>(`${firestore}/${path}`, 'GET');
  return documents;
}

async function request<T>(url: string, method: string, body?: unknown): Promise<T> {
  const response = await fetch(url, {
    method,
    headers: { Authorization: 'Bearer owner', 'Content-Type': 'application/json' },
    body: body ? JSON.stringify(body) : undefined,
  });
  if (!response.ok) throw new Error(`${method} ${url}: ${response.status} ${await response.text()}`);
  return (await response.json()) as T;
}
