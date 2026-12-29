import 'dart:convert';
import 'dart:io';
import 'dart:math';

import 'package:flutter_test/flutter_test.dart';
import 'package:integration_test/integration_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:notes/main.dart' as app;

/// Needs the Firebase emulators to be running on the host computer.
final _host = Platform.isAndroid ? '10.0.2.2' : 'localhost';
final _authUrl = 'http://$_host:9099/identitytoolkit.googleapis.com/v1';
final _firestoreUrl = 'http://$_host:8080/v1';

void main() {
  IntegrationTestWidgetsFlutterBinding.ensureInitialized();

  final email = 'flutter-${Random().nextInt(1 << 32)}@example.com';
  const password = 'test-password';
  late String userId;

  setUp(() async {
    final account = await _send(
      'POST',
      '$_authUrl/accounts:signUp?key=demo-key',
      {'email': email, 'password': password},
    );
    userId = account['localId'] as String;
  });

  tearDown(() async {
    for (final note in await _serverNotes(userId)) {
      await _send('DELETE', '$_firestoreUrl/${note['name']}');
    }
    await _send('POST', '$_authUrl/projects/demo-notes/accounts:delete', {
      'localId': userId,
    });
  });

  testWidgets('sign in, create a note and see it in the list', (tester) async {
    await app.main();
    await _signOutIfNeeded(tester);
    await _type(tester, 'Email', email);
    await _type(tester, 'Password', password);
    await _tap(tester, find.widgetWithText(FilledButton, 'Sign in'));

    await _tap(tester, find.byTooltip('Add note'));
    await _type(tester, 'Title', 'Shopping');
    await _type(tester, 'Text', 'Milk and bread');
    await _tap(tester, find.text('Save'));

    await _waitFor(tester, find.widgetWithText(ListTile, 'Shopping'));
    expect(find.widgetWithText(ListTile, 'Milk and bread'), findsOneWidget);

    // The list also shows notes that are only saved on the phone, so ask the
    // server too.
    var notes = <Map<String, dynamic>>[];
    for (var i = 0; i < 20 && notes.isEmpty; i++) {
      await tester.pump(const Duration(milliseconds: 500));
      notes = await _serverNotes(userId);
    }
    final fields = notes.single['fields'] as Map<String, dynamic>;
    expect(fields['title'], {'stringValue': 'Shopping'});
    expect(fields['text'], {'stringValue': 'Milk and bread'});

    await _tap(tester, find.byTooltip('Sign out'));
    await _waitFor(tester, find.text('Password'));
  });
}

/// An earlier run can leave a user signed in.
Future<void> _signOutIfNeeded(WidgetTester tester) async {
  final signOut = find.byTooltip('Sign out');
  await _waitFor(
    tester,
    find.byWidgetPredicate(
      (w) => w is FilledButton || w is FloatingActionButton,
    ),
  );
  if (signOut.evaluate().isNotEmpty) await _tap(tester, signOut);
}

Future<void> _type(WidgetTester tester, String label, String value) async {
  final field = find.widgetWithText(TextField, label);
  await _waitFor(tester, field);
  await tester.enterText(field, value);
  await tester.pump();
}

Future<void> _tap(WidgetTester tester, Finder finder) async {
  await _waitFor(tester, finder);
  // Lets screen changes finish. Loading spinners never settle, so not longer.
  await tester.pump(const Duration(seconds: 1));
  await tester.tap(finder);
  await tester.pump();
}

Future<void> _waitFor(WidgetTester tester, Finder finder) async {
  for (var i = 0; i < 100 && finder.evaluate().isEmpty; i++) {
    await tester.pump(const Duration(milliseconds: 100));
  }
  expect(finder, findsOneWidget);
}

Future<List<Map<String, dynamic>>> _serverNotes(String userId) async {
  const path = 'projects/demo-notes/databases/(default)/documents';
  final reply = await _send('GET', '$_firestoreUrl/$path/users/$userId/notes');
  return (reply['documents'] as List? ?? []).cast<Map<String, dynamic>>();
}

/// Calls an emulator as its administrator.
Future<Map<String, dynamic>> _send(
  String method,
  String url, [
  Map<String, Object>? body,
]) async {
  final client = HttpClient();
  try {
    final request = await client.openUrl(method, Uri.parse(url));
    request.headers.set('Authorization', 'Bearer owner');
    request.headers.contentType = ContentType.json;
    if (body != null) request.write(jsonEncode(body));
    final response = await request.close();
    final reply = await utf8.decodeStream(response);
    expect(response.statusCode, 200, reason: reply);
    return jsonDecode(reply) as Map<String, dynamic>;
  } finally {
    client.close();
  }
}
