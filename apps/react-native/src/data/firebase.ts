import { getApps, initializeApp } from '@react-native-firebase/app';
import { connectAuthEmulator, getAuth } from '@react-native-firebase/auth';
import { connectFirestoreEmulator, getFirestore } from '@react-native-firebase/firestore';

import { FirebaseAuthRepository } from './FirebaseAuthRepository';
import { FirestoreNotesRepository } from './FirestoreNotesRepository';

/**
 * Debug builds use the local emulators. Release builds need the config files of a real
 * Firebase project (see the README) and stop here without them.
 */
export async function connectFirebase() {
  if (__DEV__) {
    // Reloading the JavaScript code keeps the native app, so it can already exist.
    if (getApps().length === 0) await initializeApp(emulatorOptions);
    // On Android, the library changes "localhost" to 10.0.2.2, the emulator's name for this computer.
    connectAuthEmulator(getAuth(), 'http://localhost:9099', { disableWarnings: true });
    connectFirestoreEmulator(getFirestore(), 'localhost', 8080);
  }
  return {
    auth: new FirebaseAuthRepository(getAuth()),
    notes: new FirestoreNotesRepository(getAuth(), getFirestore()),
  };
}

/** Made-up values. iOS stops the app unless the key has 39 characters and starts with an "A". */
const emulatorOptions = {
  projectId: 'demo-notes',
  appId: '1:1234567890:ios:0123456789abcdef',
  apiKey: 'A-demo-key-for-local-emulators-00000000',
  messagingSenderId: '1234567890',
  databaseURL: '',
  storageBucket: '',
};
