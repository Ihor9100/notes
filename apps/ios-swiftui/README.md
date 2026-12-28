# Notes: iOS, SwiftUI

Meets the [spec](../../SPEC.md). Needs Xcode 27; runs on iOS 18 or newer.

## Run it

Debug builds use the local Firebase emulators, so no Firebase project is needed. Start them first:

```bash
cd firebase && npm install && npm run emulators
```

Then open `Notes.xcodeproj` in Xcode and run the app on an iPhone simulator. Debug builds reach the Mac at `localhost`, which physical phones cannot. The first build downloads and compiles Firebase, so it takes longer.

## Test it

Press ⌘U in Xcode. The unit tests use fake repositories. The UI tests need the emulators running: one covers the full flow, and two run Apple's accessibility audit on every screen, at the normal and the largest text size.

## Structure

- `Data/`: repository protocols and their Firebase versions. Nothing else uses Firebase, apart from setup.
- `Auth/`, `NotesList/`, `Editor/`: one folder per screen, each with a model and a view.
- `NotesApp`: connects Firebase and creates the repositories.

## Translations

All texts are in `Notes/Localizable.xcstrings`, in English only for now. Open it in Xcode to add a language. Xcode adds new texts from the code when it builds.

## Release builds

They compile but stop at launch until a real Firebase project is connected: register the ID `io.github.ihor9100.notes.swiftui` in the Firebase console and add its `GoogleService-Info.plist` to `Notes/`.
