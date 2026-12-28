# Comparison

Fill in one column when each app meets the [spec](SPEC.md).

## Measurements

| | android-views | android-compose | ios-swiftui | kmp | cmp | flutter | react-native |
|---|---|---|---|---|---|---|---|
| Lines of code, without tests | | 1,091 | 585 | 1,452 (two apps) | 1,232 (two apps) | | |
| Direct dependencies | | 10 | 2 | 12 | 13 | | |
| Android release size | | 3.0 MB | n/a | 3.0 MB | 3.0 MB | | |
| iOS release size | n/a | n/a | 5.5 MB | 6.5 MB | 15.1 MB | | |
| Android cold start | | Not yet | n/a | Not yet | Not yet | | |
| iOS cold start | n/a | n/a | Not yet | Not yet | Not yet | | |
| Clean build time | | 3 s | 24 s | 5 s Android, 30 s iOS | 4 s Android, 26 s iOS | | |

How to measure:
- **Lines of code:** hand-written source only, no blank lines, comments or generated files. Use `npx cloc@2` for every app.
- **Cold start:** release build, same device, median of 10 launches.
- **Clean build:** same computer, dependencies already downloaded, median of 3 builds.
- **Dependencies:** libraries that ship in the app, without tests, build tools or version lists (BOMs).
- Record the device, OS and tool versions next to the results.

Notes on the results:
- **android-compose** (28 December 2026): Mac with M4 Pro and 24 GB, macOS 27.3.1, Gradle 9.9.4, Android Gradle plugin 9.5.3, Kotlin 2.4.21. The size is an unsigned, minified universal APK. The code is 958 lines of Kotlin and 133 of XML. The build is a debug build with Gradle already running and its build cache off. Cold start needs a release build connected to a real Firebase project.
- **ios-swiftui** (28 December 2026): same Mac, Xcode 27.3, Swift 6.4.4, Firebase 13.3.0. The size is an unsigned arm64 app without debugging symbols, zipped; it is 13.8 MB unzipped. The build is a debug simulator build and compiles Firebase from source, while Android downloads Firebase already compiled, so the two times are not directly comparable. Cold start needs a release build connected to a real Firebase project.
- **kmp** (28 December 2026): same Mac and tools, with Kotlin 2.5.0, SKIE 0.10.17, GitLive Firebase 3.0.0 and Firebase for iOS 13.3.0. The code is 400 lines shared, 727 for Android (594 Kotlin, 133 XML) and 325 Swift. The two separate native apps have 1,676 lines in total. The dependencies are 4 shared, 7 only for Android, and the small runtime that SKIE adds. The sizes and builds are measured as for the two apps above; the iOS app is 17 MB unzipped. The iOS time includes compiling the shared Kotlin code.
- **cmp** (28 December 2026): same Mac and tools as kmp, without SKIE, and with Compose Multiplatform 1.13.0. The code is 1,119 lines shared (1,044 Kotlin, 75 XML), 88 for Android and 25 Swift. Sizes and builds are measured as above; the iOS app is 41 MB unzipped, mostly because it brings Compose's own drawing engine. Android already has one.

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

### kmp
- **State management:** shared view models expose one `StateFlow` per screen. Compose and SwiftUI each keep a copy. Text fields need care on both: a state that arrives late can overwrite what the user has just typed.
- **Navigation:** native on each platform, and the same as in the two native apps.
- **Firebase setup:** there is no official Kotlin Multiplatform SDK, so this uses GitLive's community library. It turns encryption off for the emulator by itself, which the iOS SDK does not.
- **Error handling:** written once. The library gives iOS errors the same types as on Android.
- **Testing:** the view model tests are written once and run as both Android and iOS code. The full-flow tests are still written twice.
- **Native feel:** the same as the native apps, because the screens are native.
- **Tooling and debugging:** the hard part is connecting Kotlin to Xcode. Kotlin's new Swift export cannot build Firebase yet ([KT-91226](https://youtrack.jetbrains.com/issue/KT-91226)), so SKIE, a third-party plugin, provides the Swift API. New Kotlin versions have to wait for SKIE and GitLive.
- **Liked:**
- **Annoying:**
- **Would I choose it again, and for what?**

### cmp
- **State management:** the same view models as kmp. Compose reads them directly on both platforms, so there is no Swift copy of the state to keep in step.
- **Navigation:** written once. The iPhone's back swipe works, and asks about unsaved changes.
- **Firebase setup:** the same as kmp, with GitLive's community library.
- **Error handling:** written once, including the messages.
- **Testing:** the same shared view model tests as kmp. Apple's UI tests and accessibility audit work on Compose screens, but text fields need other lookups.
- **Native feel:** full on Android. On iOS it looks like an Android app: Material buttons, dialogs and text fields. Text is typed with the normal iOS keyboard, but after "Next" the first letter can still land in the old field if typed at machine speed.
- **Tooling and debugging:** simpler than kmp, because Swift only starts the app and needs no SKIE. Accessibility on iOS needs checking by hand: Compose 1.13 gave VoiceOver the real password, so the app hides it itself.
- **Liked:**
- **Annoying:**
- **Would I choose it again, and for what?**

## Conclusions
