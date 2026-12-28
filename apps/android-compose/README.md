# Notes: Android, Jetpack Compose

Meets the [spec](../../SPEC.md). Needs Java 17 or newer and Android SDK 37.1.

## Run it

Debug builds use the local Firebase emulators, so no Firebase project is needed. Start them first:

```bash
cd firebase && npm install && npm run emulators
```

Then open this folder in Android Studio and run the app on an Android emulator. Debug builds reach the host computer at `10.0.2.2`, which physical phones cannot.

## Test it

```bash
./gradlew testDebugUnitTest          # view models, with fake repositories
./gradlew connectedDebugAndroidTest  # full flow; needs both emulators running
```

## Structure

- `data/`: repository interfaces and their Firebase versions. Nothing else uses Firebase, apart from setup.
- `ui/`: one folder per screen, each with a view model and a screen.
- `NotesApp`: creates the repositories. The app is too small to need a dependency injection library.

## Release builds

They compile but stop at launch until a real Firebase project is connected: register the ID `io.github.ihor9100.notes.compose` in the Firebase console, add its `google-services.json` to `app/`, and apply the `com.google.gms.google-services` Gradle plugin.
