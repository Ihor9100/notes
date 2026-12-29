# Notes: React Native, Expo

Meets the [spec](../../SPEC.md) with one TypeScript app for Android and iOS. Needs Node 24.15 or newer, Java 17 or newer, the Android SDK and, for iOS, a Mac with Xcode 27 and CocoaPods.

## Run it

Debug builds use the local Firebase emulators, so no Firebase project is needed. Start them first:

```bash
cd firebase && npm install && npm run emulators
```

Then, in this folder:

```bash
npm install
npm run android   # on an Android emulator
npm run ios       # on an iPhone simulator
```

Both commands create the native project, build it and start Metro, the server that sends the TypeScript code to the app. The first build takes several minutes. After that, `npm start` is enough until a native library or `app.json` changes.

- On Android 17, a debug build asks to connect to nearby devices. Allow it: the app loads its code from this computer.
- The first Android build downloads the NDK version that React Native asks for, about 2.5 GB. To use one you already have, set `ORG_GRADLE_PROJECT_ndkVersion`, for example to `27.0.12077973`.
- Expo Go cannot run this app, because it does not contain Firebase's native code. Physical phones cannot reach the emulators.

## Test it

```bash
npm run check          # types and code style
npm test               # hooks, with fake repositories
npm run test:android   # Android full flow
npm run test:ios       # iOS full flow
```

The full-flow tests are one test for both platforms, run by Appium, which `npm install` brings. They need the Firebase emulators, Metro and the installed debug app. If several emulators or simulators are running, choose one with `DEVICE=<its ID>`.

## Structure

- `src/app/`: one small file per screen address, as Expo Router wants. `_layout.tsx` connects Firebase and shows either the sign-in screen or the notes.
- `src/auth/`, `src/notes/`, `src/editor/`: one screen each, with a hook that holds its state.
- `src/data/`: repository interfaces and their Firebase versions. Nothing else uses Firebase.
- `src/ui/`: colours, texts and small shared components.
- `e2e/`: the full-flow test.

**Firebase library:** Firebase's own JavaScript SDK cannot keep notes on the phone in React Native, because its offline cache needs a browser database. This app uses React Native Firebase, which wraps the native Android and iOS SDKs.

**No `android/` and `ios/` folders in Git:** Expo generates them from `app.json` and `package.json`, and recommends not committing them. Change `app.json` instead of editing them, then run `npx expo prebuild --clean`.

**`react-native.config.js`:** leaves out the native code of three gesture and animation libraries that Expo Router installs but this app does not use.

## Release builds

They compile but stop at launch until a real Firebase project is connected:

1. Register the ID `io.github.ihor9100.notes.reactnative` for both platforms in the Firebase console.
2. Put `google-services.json` and `GoogleService-Info.plist` in this folder.
3. In `app.json`, set `android.googleServicesFile` and `ios.googleServicesFile` to those files, and add `@react-native-firebase/app` to `plugins`.
4. Run `npx expo prebuild --clean`.

Expo signs Android release builds with a debug key, so set up your own key before publishing.
