import 'dart:async';

import 'package:flutter_test/flutter_test.dart';
import 'package:notes/data/auth_repository.dart';
import 'package:notes/ui/auth/auth_view_model.dart';

import 'fakes.dart';

void main() {
  late FakeAuthRepository auth;
  late AuthViewModel viewModel;

  setUp(() {
    auth = FakeAuthRepository();
    viewModel = AuthViewModel(auth);
  });

  void fillIn() {
    viewModel.setEmail(' a@b.c ');
    viewModel.setPassword('secret');
  }

  test('cannot submit until both fields are filled in', () {
    expect(viewModel.canSubmit, isFalse);
    viewModel.setEmail('a@b.c');
    expect(viewModel.canSubmit, isFalse);
    viewModel.setPassword('secret');
    expect(viewModel.canSubmit, isTrue);
  });

  test('a running request blocks a second one', () async {
    fillIn();
    final request = viewModel.submit();
    await viewModel.submit();
    expect(viewModel.canSubmit, isFalse);
    expect(auth.calls, ['signIn a@b.c']);

    auth.result.complete();
    await request;
    expect(auth.currentUserId, 'user');
  });

  test('sign-up mode creates an account', () {
    fillIn();
    viewModel.toggleMode();
    unawaited(viewModel.submit());
    expect(auth.calls, ['signUp a@b.c']);
  });

  test('an error is shown until the user edits', () async {
    fillIn();
    final request = viewModel.submit();
    auth.result.completeError(const AuthException(AuthError.wrongCredentials));
    await request;
    expect(viewModel.error, AuthError.wrongCredentials);
    expect(viewModel.canSubmit, isTrue);

    viewModel.setPassword('secret2');
    expect(viewModel.error, isNull);
  });
}
