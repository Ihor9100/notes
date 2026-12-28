# Comparison

Fill in one column when each app meets the [spec](SPEC.md).

## Measurements

| | android-views | android-compose | ios-swiftui | kmp | cmp | flutter | react-native |
|---|---|---|---|---|---|---|---|
| Lines of code, without tests | | 1,091 | | | | | |
| Direct dependencies | | 10 | | | | | |
| Android release size | | 3.0 MB | n/a | | | | |
| iOS release size | n/a | n/a | | | | | |
| Android cold start | | Not yet | n/a | | | | |
| iOS cold start | n/a | n/a | | | | | |
| Clean build time | | 3 s | | | | | |

How to measure:
- **Lines of code:** hand-written source only, no blank lines, comments or generated files. Use `npx cloc@2` for every app.
- **Cold start:** release build, same device, median of 10 launches.
- **Clean build:** same computer, dependencies already downloaded, median of 3 builds.
- **Dependencies:** libraries that ship in the app, without tests, build tools or version lists (BOMs).
- Record the device, OS and tool versions next to the results.

Notes on the results:
- **android-compose** (28 December 2026): Mac with M4 Pro and 24 GB, macOS 27.3.1, Gradle 9.9.4, Android Gradle plugin 9.5.3, Kotlin 2.4.21. The size is an unsigned, minified universal APK. The code is 958 lines of Kotlin and 133 of XML. The build is a debug build with Gradle already running and its build cache off. Cold start needs a release build connected to a real Firebase project.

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

## Conclusions
