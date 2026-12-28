# App spec (v1)

Every app in `apps/` must do exactly this, and no more.

## Screens

### 1. Sign in / sign up
- Email and password fields, and a way to switch between signing in and signing up.
- The submit button is disabled while a request is running.
- Errors are shown in plain words: invalid email, wrong credentials, email already in use, weak password, no connection.
- A signed-in user skips this screen when the app restarts.

### 2. Notes list
- The user's notes, most recently updated first, updating live.
- Each row shows the title, the start of the text, and the updated date.
- Has loading, empty and error states.
- Actions: add a note, open a note, sign out.

### 3. Note editor
- Title and text fields, used for both new and existing notes.
- An explicit Save button. It is disabled when both fields are blank, or when a field is over its limit.
- Existing notes can be deleted, after a confirmation.
- Leaving with unsaved changes asks for confirmation.

## Data

Firestore path: `users/{uid}/notes/{noteId}`, with an auto-generated `noteId`.

| Field | Type | Rule |
|---|---|---|
| `title` | string | Required, may be empty, at most 200 characters |
| `text` | string | Required, may be empty, at most 20,000 characters |
| `createdAt` | timestamp | Server timestamp, set once on create |
| `updatedAt` | timestamp | Server timestamp, set on every save |

No other fields are allowed. The limits and timestamps are enforced by [`firestore.rules`](firebase/firestore.rules).

## Offline

- Use Firestore's own cache. Do not add a second local database.
- Notes that were already loaded can be read, edited and deleted offline, and sync later.
- Do not block the UI waiting for a write to finish: offline, it completes only after the connection returns.
- A server timestamp can be null locally until the write syncs. Use the SDK's estimated value, or handle null.
- If the same note is edited on two devices, the last write wins.

## Architecture

`UI -> state holder -> repository -> Firebase`

- **UI** shows state and sends user actions. It never calls Firebase.
- **State holder** is whatever is normal on the platform, such as a ViewModel, an observable class or a hook.
- **Repositories:** `AuthRepository` and `NotesRepository`. They are the only code that knows about Firebase.

## Required tests

- State holder tests with fake repositories, for the notes list and the editor.
- One UI test: sign in, create a note, and see it in the list, using the Firebase emulator.

## Not in v1

Folders, colours, search, images, sharing, reordering, multi-select, Google or Apple sign-in, password reset, email verification.

## Done when

- [ ] All three screens behave as described
- [ ] Works against the Firebase emulator
- [ ] A note made in one app appears live in another
- [ ] Offline behaviour checked by hand
- [ ] Required tests pass
- [ ] COMPARISON.md is filled in
