import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:notes/ui/app.dart';

import 'fakes.dart';

/// The screens with fake repositories. These run on the computer, without a phone.
void main() {
  late FakeAuthRepository auth;
  late FakeNotesRepository notes;

  setUp(() {
    auth = FakeAuthRepository()..currentUserId = 'user';
    notes = FakeNotesRepository([testNote('1')]);
  });

  Future<void> start(WidgetTester tester) async {
    await tester.pumpWidget(NotesApp(auth: auth, notes: notes));
    await tester.pumpAndSettle();
  }

  Future<void> editNote(WidgetTester tester) async {
    await start(tester);
    await tester.tap(find.text('Title 1'));
    await tester.pumpAndSettle();
    await tester.enterText(find.byType(TextField).last, 'Changed');
    await tester.pumpAndSettle();
  }

  testWidgets('leaving with changes asks first', (tester) async {
    await editNote(tester);
    await tester.tap(find.byTooltip('Back'));
    await tester.pumpAndSettle();
    expect(find.text('Discard your changes?'), findsOneWidget);

    await tester.tap(find.text('Cancel'));
    await tester.pumpAndSettle();
    expect(find.text('Changed'), findsOneWidget);

    await tester.tap(find.byTooltip('Back'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Discard'));
    await tester.pumpAndSettle();
    expect(find.text('Text 1'), findsOneWidget);
    expect(find.byTooltip('Add note'), findsOneWidget);
  });

  testWidgets('the iPhone back swipe asks too', (tester) async {
    await editNote(tester);
    await tester.flingFrom(const Offset(5, 300), const Offset(300, 0), 1000);
    await tester.pumpAndSettle();
    expect(find.text('Discard your changes?'), findsOneWidget);
  }, variant: TargetPlatformVariant.only(TargetPlatform.iOS));

  testWidgets('deleting asks first', (tester) async {
    await start(tester);
    await tester.tap(find.text('Title 1'));
    await tester.pumpAndSettle();
    await tester.tap(find.byTooltip('Delete'));
    await tester.pumpAndSettle();
    expect(find.text('Delete this note?'), findsOneWidget);
    expect(notes.stored, isNotEmpty);

    await tester.tap(find.text('Delete'));
    await tester.pumpAndSettle();
    expect(find.text('No notes yet'), findsOneWidget);
  });

  testWidgets('a rejected change shows a message', (tester) async {
    await start(tester);
    notes.writeErrorEvents.add(null);
    await tester.pumpAndSettle();
    expect(find.text('A change could not be saved.'), findsOneWidget);
  });

  testWidgets('signing out closes the open screens', (tester) async {
    await editNote(tester);
    auth.setUser(null);
    await tester.pumpAndSettle();
    expect(find.text('Sign in'), findsOneWidget);
  });

  testWidgets(
    'nothing is cut off in landscape with large text and a keyboard',
    (tester) async {
      tester.view
        ..devicePixelRatio = 1
        ..physicalSize = const Size(700, 360)
        ..viewInsets = const FakeViewPadding(bottom: 200);
      tester.platformDispatcher.textScaleFactorTestValue = 2;
      addTearDown(tester.view.reset);
      addTearDown(tester.platformDispatcher.clearTextScaleFactorTestValue);

      // A layout that does not fit fails the test by itself.
      await editNote(tester);
      auth.setUser(null);
      await tester.pumpAndSettle();
    },
  );

  testWidgets('every screen is accessible in light and dark mode', (
    tester,
  ) async {
    final semantics = tester.ensureSemantics();
    addTearDown(tester.platformDispatcher.clearPlatformBrightnessTestValue);

    Future<void> check() async {
      for (final brightness in Brightness.values) {
        tester.platformDispatcher.platformBrightnessTestValue = brightness;
        await tester.pumpAndSettle();
        await expectLater(tester, meetsGuideline(androidTapTargetGuideline));
        await expectLater(tester, meetsGuideline(labeledTapTargetGuideline));
        await expectLater(tester, meetsGuideline(textContrastGuideline));
      }
    }

    await start(tester);
    await check();
    await tester.tap(find.text('Title 1'));
    await tester.pumpAndSettle();
    await check();
    auth.setUser(null);
    await tester.pumpAndSettle();
    await tester.enterText(find.byType(TextField).last, 'secret');
    await check();
    // Screen readers must not get to know a password.
    expect(find.semantics.byValue('secret'), findsNothing);
    expect(find.semantics.byValue('•' * 6), findsOne);
    semantics.dispose();
  });
}
