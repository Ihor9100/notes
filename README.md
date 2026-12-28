# Notes, compared

The same small notes app, built once per mobile technology, with Firebase as the backend. The goal is to compare the code, tooling and developer experience.

| App | Stack | Status |
|---|---|---|
| [`apps/android-views`](apps/android-views) | Kotlin, XML layouts, Fragments, Dagger, Room | Original 2022 app; not yet on the spec |
| `apps/android-compose` | Kotlin, Jetpack Compose | Planned |
| `apps/ios-swiftui` | Swift, SwiftUI | Planned |
| `apps/kmp` | Shared Kotlin logic, Compose on Android, SwiftUI on iOS | Planned |
| `apps/cmp` | Shared Kotlin logic and shared Compose UI | Planned |
| `apps/flutter` | Dart, Flutter | Planned |
| `apps/react-native` | TypeScript, React Native, Expo | Planned |

## Rules

- Each folder in `apps/` is an independent project. Open that folder, not the repository root, in your IDE.
- Apps share the [spec](SPEC.md) and the [Firebase backend](firebase), never code.
- Every app uses its platform's normal style within the same simple architecture.
- When an app is finished, fill in [COMPARISON.md](COMPARISON.md) before starting the next.

The original Android app, before any changes, is at the Git tag `views-original-2022`.

`apps/android-views` still uses its 2022 build setup (Gradle 7.2, Android SDK 31), which does not run on current Java versions. Updating it is part of moving the app to the spec.
