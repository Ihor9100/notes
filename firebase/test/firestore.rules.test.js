import { readFileSync } from 'node:fs';
import { after, before, beforeEach, test } from 'node:test';
import {
  assertFails,
  assertSucceeds,
  initializeTestEnvironment,
} from '@firebase/rules-unit-testing';
import {
  collection, deleteDoc, doc, getDoc, getDocs, orderBy, query,
  serverTimestamp, setDoc, Timestamp, updateDoc,
} from 'firebase/firestore';

let env;
let alice;
let bob;
let guest;

const PATH = 'users/alice/notes/n1';
const note = (changes = {}) => ({
  title: 'Title',
  text: 'Text',
  createdAt: serverTimestamp(),
  updatedAt: serverTimestamp(),
  ...changes,
});
const create = (db, changes) => setDoc(doc(db, PATH), note(changes));

before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-notes',
    firestore: { rules: readFileSync(new URL('../firestore.rules', import.meta.url), 'utf8') },
  });
  alice = env.authenticatedContext('alice').firestore();
  bob = env.authenticatedContext('bob').firestore();
  guest = env.unauthenticatedContext().firestore();
});
beforeEach(() => env.clearFirestore());
after(() => env?.cleanup());

test('owner can create, read, list, update and delete', async () => {
  const ref = doc(alice, PATH);
  await assertSucceeds(create(alice));
  await assertSucceeds(getDoc(ref));
  await assertSucceeds(getDocs(query(collection(alice, 'users/alice/notes'), orderBy('updatedAt', 'desc'))));
  await assertSucceeds(updateDoc(ref, { title: 'New', updatedAt: serverTimestamp() }));
  await assertSucceeds(deleteDoc(ref));
});

for (const [name, db] of [['another user', () => bob], ['a signed-out user', () => guest]]) {
  test(`${name} has no access`, async () => {
    await assertFails(create(db()));
    await create(alice);
    const ref = doc(db(), PATH);
    await assertFails(getDoc(ref));
    await assertFails(getDocs(collection(db(), 'users/alice/notes')));
    await assertFails(updateDoc(ref, { title: 'Hacked', updatedAt: serverTimestamp() }));
    await assertFails(deleteDoc(ref));
  });
}

test('field limits are enforced', async () => {
  await assertSucceeds(create(alice, { title: 'a'.repeat(200), text: 'a'.repeat(20000) }));
  await assertFails(create(alice, { title: 'a'.repeat(201) }));
  await assertFails(create(alice, { text: 'a'.repeat(20001) }));
});

test('wrong, missing and extra fields are rejected', async () => {
  await assertFails(create(alice, { title: 1 }));
  await assertFails(create(alice, { extra: true }));
  const { text, ...withoutText } = note();
  await assertFails(setDoc(doc(alice, PATH), withoutText));
});

test('timestamps must come from the server', async () => {
  const past = Timestamp.fromMillis(0);
  await assertFails(create(alice, { createdAt: past }));
  await assertFails(create(alice, { updatedAt: past }));
  await create(alice);
  const ref = doc(alice, PATH);
  await assertFails(updateDoc(ref, { title: 'No new updatedAt' }));
  await assertFails(updateDoc(ref, { createdAt: serverTimestamp(), updatedAt: serverTimestamp() }));
});

test('paths outside notes are denied', async () => {
  await assertFails(setDoc(doc(alice, 'users/alice'), { a: 1 }));
  await assertFails(setDoc(doc(alice, 'other/x'), { a: 1 }));
});
