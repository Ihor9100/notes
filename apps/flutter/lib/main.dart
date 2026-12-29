import 'package:cloud_firestore/cloud_firestore.dart';
import 'package:firebase_auth/firebase_auth.dart';
import 'package:firebase_core/firebase_core.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/widgets.dart';

import 'data/auth_repository.dart';
import 'data/notes_repository.dart';
import 'ui/app.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  await _startFirebase();
  final auth = FirebaseAuth.instance;
  runApp(
    NotesApp(
      auth: FirebaseAuthRepository(auth),
      notes: FirestoreNotesRepository(auth, FirebaseFirestore.instance),
    ),
  );
}

/// Debug builds use the local Firebase emulators, and other builds the app's own
/// Firebase config files.
Future<void> _startFirebase() async {
  if (!kDebugMode) {
    await Firebase.initializeApp();
    return;
  }
  final isAndroid = defaultTargetPlatform == TargetPlatform.android;
  // The emulators accept any values here, but iOS stops the app unless the key
  // has 39 characters and starts with an "A".
  await Firebase.initializeApp(
    options: FirebaseOptions(
      apiKey: 'A-demo-key-for-local-emulators-00000000',
      appId: '1:000000000000:${isAndroid ? 'android' : 'ios'}:0000000000000000',
      messagingSenderId: '000000000000',
      projectId: 'demo-notes',
    ),
  );
  // The host computer, as seen from an Android emulator or an iOS simulator.
  final host = isAndroid ? '10.0.2.2' : 'localhost';
  await FirebaseAuth.instance.useAuthEmulator(host, 9099);
  FirebaseFirestore.instance.useFirestoreEmulator(host, 8080);
}
