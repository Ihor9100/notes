import 'package:material_ui/material_ui.dart';

import '../data/auth_repository.dart';
import '../data/notes_repository.dart';
import 'auth/auth_screen.dart';
import 'notes/notes_screen.dart';
import 'session_view_model.dart';

/// The whole app: the sign-in screen or, for a signed-in user, the notes.
class NotesApp extends StatefulWidget {
  const NotesApp({super.key, required this.auth, required this.notes});

  final AuthRepository auth;
  final NotesRepository notes;

  @override
  State<NotesApp> createState() => _NotesAppState();
}

class _NotesAppState extends State<NotesApp> {
  late final _session = SessionViewModel(widget.auth);

  @override
  void dispose() {
    _session.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => ValueListenableBuilder(
    valueListenable: _session,
    builder: (context, userId, _) => MaterialApp(
      // Another user must not inherit this user's open screens.
      key: ValueKey(userId),
      title: 'Notes Flutter',
      // The banner would cover the sign-out button.
      debugShowCheckedModeBanner: false,
      theme: _theme(Brightness.light),
      darkTheme: _theme(Brightness.dark),
      home: userId == null
          ? AuthScreen(auth: widget.auth)
          : NotesScreen(auth: widget.auth, notes: widget.notes),
    ),
  );
}

ThemeData _theme(Brightness brightness) => ThemeData(
  colorScheme: ColorScheme.fromSeed(
    seedColor: const Color(0xFF2F6B4F),
    brightness: brightness,
  ),
  inputDecorationTheme: const InputDecorationTheme(
    border: OutlineInputBorder(),
  ),
);
