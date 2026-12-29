# Notes, compared

The same small notes app, built once per mobile technology, with Firebase as the backend. The goal is to compare the code, tooling and developer experience.

| App | Stack | Status |
|---|---|---|
| [`apps/android-views`](apps/android-views) | Kotlin, XML layouts, Fragments, Dagger, Room | Original 2022 app, kept as it was, without Firebase |
| [`apps/android-compose`](apps/android-compose) | Kotlin, Jetpack Compose | Meets the spec, against the local Firebase emulators |
| [`apps/ios-swiftui`](apps/ios-swiftui) | Swift, SwiftUI | Meets the spec, against the local Firebase emulators |
| [`apps/kmp`](apps/kmp) | Shared Kotlin logic, Compose on Android, SwiftUI on iOS | Meets the spec, against the local Firebase emulators |
| [`apps/cmp`](apps/cmp) | Shared Kotlin logic and shared Compose UI | Meets the spec, against the local Firebase emulators |
| [`apps/flutter`](apps/flutter) | Dart, Flutter | Meets the spec, against the local Firebase emulators |
| [`apps/react-native`](apps/react-native) | TypeScript, React Native, Expo | Meets the spec, against the local Firebase emulators |

## Rules

- Each folder in `apps/` is an independent project. Open that folder, not the repository root, in your IDE.
- Apps share the [spec](SPEC.md) and the [Firebase backend](firebase), never code.
- Every app uses its platform's normal style within the same simple architecture.
- When an app is finished, fill in [COMPARISON.md](COMPARISON.md) before starting the next.

The original Android app, before any changes, is at the Git tag `views-original-2022`.

## Building `apps/android-views`

Needs Java 17 or newer (tested with 26) and Android SDK 36.

```bash
cd apps/android-views
./gradlew assembleDebug testDebugUnitTest lintDebug
```
