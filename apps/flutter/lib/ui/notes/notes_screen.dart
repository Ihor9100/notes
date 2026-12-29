import 'dart:async';

import 'package:material_ui/material_ui.dart';

import '../../data/auth_repository.dart';
import '../../data/notes_repository.dart';
import '../editor/editor_screen.dart';
import 'notes_view_model.dart';

class NotesScreen extends StatefulWidget {
  const NotesScreen({super.key, required this.auth, required this.notes});

  final AuthRepository auth;
  final NotesRepository notes;

  @override
  State<NotesScreen> createState() => _NotesScreenState();
}

class _NotesScreenState extends State<NotesScreen> {
  late final _viewModel = NotesViewModel(widget.auth, widget.notes);
  late final StreamSubscription<void> _writeErrors;

  @override
  void initState() {
    super.initState();
    _writeErrors = _viewModel.writeErrors.listen((_) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('A change could not be saved.')),
      );
    });
  }

  @override
  void dispose() {
    _writeErrors.cancel();
    _viewModel.dispose();
    super.dispose();
  }

  void _openEditor([String? noteId]) {
    Navigator.push(
      context,
      MaterialPageRoute<void>(
        builder: (_) => EditorScreen(notes: widget.notes, noteId: noteId),
      ),
    );
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(
      title: const Text('Notes'),
      actions: [
        IconButton(
          onPressed: _viewModel.signOut,
          tooltip: 'Sign out',
          icon: const Icon(Icons.logout),
        ),
      ],
    ),
    floatingActionButton: FloatingActionButton(
      onPressed: _openEditor,
      tooltip: 'Add note',
      child: const Icon(Icons.add),
    ),
    body: ListenableBuilder(
      listenable: _viewModel,
      builder: (context, _) => switch (_viewModel.state) {
        NotesLoading() => const Center(child: CircularProgressIndicator()),
        NotesError() => Center(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              const Text('Could not load your notes.'),
              TextButton(
                onPressed: _viewModel.retry,
                child: const Text('Try again'),
              ),
            ],
          ),
        ),
        NotesContent(notes: []) => const Center(child: Text('No notes yet')),
        NotesContent(:final notes) => ListView.separated(
          // Leaves room to scroll the last note above the add button.
          padding: EdgeInsets.only(
            bottom: MediaQuery.paddingOf(context).bottom + 88,
          ),
          itemCount: notes.length,
          separatorBuilder: (_, _) => const Divider(height: 1),
          itemBuilder: (_, index) =>
              _NoteRow(notes[index], onTap: () => _openEditor(notes[index].id)),
        ),
      },
    ),
  );
}

class _NoteRow extends StatelessWidget {
  const _NoteRow(this.note, {required this.onTap});

  final Note note;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final title = note.title.trim();
    final text = note.text.trim();
    return ListTile(
      onTap: onTap,
      title: Text(
        title.isEmpty ? 'Untitled' : title,
        maxLines: 1,
        overflow: TextOverflow.ellipsis,
      ),
      subtitle: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          if (text.isNotEmpty)
            Text(text, maxLines: 2, overflow: TextOverflow.ellipsis),
          Text(_date(context, note.updatedAt)),
        ],
      ),
    );
  }

  /// Follows the phone's 12 or 24 hour setting.
  String _date(BuildContext context, DateTime date) {
    final time = TimeOfDay.fromDateTime(date).format(context);
    return '${MaterialLocalizations.of(context).formatShortDate(date)}, $time';
  }
}
