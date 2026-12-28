# Firebase

The backend shared by every app: Email/Password Auth and Cloud Firestore.

Needs Node 22+ and Java 21+.

```bash
npm install
npm test            # check the security rules
npm run emulators   # run Auth and Firestore locally, UI at http://localhost:4000
```

`demo-notes` is a local-only project ID: Firebase treats the `demo-` prefix as having no real project, so nothing here can touch live data.

From an Android emulator the host computer is `10.0.2.2`; from the iOS Simulator it is `localhost`.

## Using a real project later

1. Create a project in the Firebase console, enable Email/Password sign-in, and create a Firestore database.
2. Register each app with its own Android application ID or iOS bundle ID.
3. Deploy the rules: `npx firebase deploy --only firestore --project <your-project-id>`

App config files (`google-services.json`, `GoogleService-Info.plist`) identify the project and are not secrets; the rules protect the data. Service account keys are secrets and must never be committed.
