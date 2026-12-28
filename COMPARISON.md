# Comparison

Fill in one column when each app meets the [spec](SPEC.md).

## Measurements

| | android-views | android-compose | ios-swiftui | kmp | cmp | flutter | react-native |
|---|---|---|---|---|---|---|---|
| Lines of code, without tests | | 1,091 | 585 | | | | |
| Direct dependencies | | 10 | 2 | | | | |
| Android release size | | 3.0 MB | n/a | | | | |
| iOS release size | n/a | n/a | 5.5 MB | | | | |
| Android cold start | | Not yet | n/a | | | | |
| iOS cold start | n/a | n/a | Not yet | | | | |
| Clean build time | | 3 s | 24 s | | | | |

How to measure:
- **Lines of code:** hand-written source only, no blank lines, comments or generated files. Use `npx cloc@2` for every app.
- **Cold start:** release build, same device, median of 10 launches.
- **Clean build:** same computer, dependencies already downloaded, median of 3 builds.
- **Dependencies:** libraries that ship in the app, without tests, build tools or version lists (BOMs).
- Record the device, OS and tool versions next to the results.

Notes on the results:
- **android-compose** (28 December 2026): Mac with M4 Pro and 24 GB, macOS 27.3.1, Gradle 9.9.4, Android Gradle plugin 9.5.3, Kotlin 2.4.21. The size is an unsigned, minified universal APK. The code is 958 lines of Kotlin and 133 of XML. The build is a debug build with Gradle already running and its build cache off. Cold start needs a release build connected to a real Firebase project.
- **ios-swiftui** (28 December 2026): same Mac, Xcode 27.3, Swift 6.4.4, Firebase 13.3.0. The size is an unsigned arm64 app without debugging symbols, zipped; it is 13.8 MB unzipped. The build is a debug simulator build and compiles Firebase from source, while Android downloads Firebase already compiled, so the two times are not directly comparable. Cold start needs a release build connected to a real Firebase project.

## Impressions

Copy this block for each app.

### app-name
- **State management:**
- **Navigation:**
- **Firebase setup:**
- **Error handling:**
- **Testing:**
- **Native feel:**
- **Tooling and debugging:**
- **Liked:**
- **Annoying:**
- **Would I choose it again, and for what?**

### android-compose
- **State management:** view models with one immutable state object per screen. Text input uses Compose state, and the live list uses `StateFlow`.
- **Navigation:** Navigation Compose with typed routes. Signing in or out swaps the whole screen tree instead of navigating.
- **Firebase setup:** official SDKs. Works with the local emulators without a config file, but needs a rule allowing plain HTTP in debug builds.
- **Error handling:** Firebase exceptions map to a small enum. The Auth SDK reports a refused connection as a general "internal error", recognisable only by its message.
- **Testing:** view models test quickly without a device. The full-flow test needs both the Android and Firebase emulators.
- **Native feel:** native Material 3, with dark mode and edge-to-edge.
- **Tooling and debugging:** the current Compose version needs Android SDK 37.1, and some Material components used in many examples are already deprecated.
- **Liked:**
- **Annoying:**
- **Would I choose it again, and for what?**

### ios-swiftui
- **State management:** one `@Observable` model per screen, held in `@State`. The live list is an async stream that SwiftUI starts and stops with the screen.
- **Navigation:** the editor is a sheet over the list. Signing in or out swaps the root view.
- **Firebase setup:** official SDK through Swift Package Manager, compiled from source. Firestore's `useEmulator` leaves encryption on, so it must be turned off by hand. Without that, notes look saved but never leave the phone.
- **Error handling:** Firebase errors map to a small enum, and Swift's typed `throws` makes the compiler check it. A refused connection has its own error code, unlike on Android.
- **Testing:** model tests run in under a second. The UI tests have to work around iOS's own password prompts. Xcode can check accessibility automatically in a UI test.
- **Native feel:** standard controls bring the system look, dark mode, landscape, and password suggestions and saving.
- **Tooling and debugging:** Swift 6 checks thread safety at compile time. Firebase's own async sequences pass those checks, while wrapping its callbacks by hand needed exceptions.
- **Liked:**
- **Annoying:**
- **Would I choose it again, and for what?**

## Conclusions
