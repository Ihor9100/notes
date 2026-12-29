import 'package:material_ui/material_ui.dart';

import '../../data/auth_repository.dart';
import 'auth_view_model.dart';

class AuthScreen extends StatefulWidget {
  const AuthScreen({super.key, required this.auth});

  final AuthRepository auth;

  @override
  State<AuthScreen> createState() => _AuthScreenState();
}

class _AuthScreenState extends State<AuthScreen> {
  late final _viewModel = AuthViewModel(widget.auth);

  @override
  void dispose() {
    _viewModel.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    body: SafeArea(
      child: Center(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(24),
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 480),
            child: ListenableBuilder(
              listenable: _viewModel,
              builder: (context, _) => _form(context),
            ),
          ),
        ),
      ),
    ),
  );

  Widget _form(BuildContext context) {
    final theme = Theme.of(context);
    final isSignUp = _viewModel.isSignUp;
    final error = _viewModel.error;
    return AutofillGroup(
      child: Column(
        spacing: 16,
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Text(
            'Notes',
            style: theme.textTheme.headlineLarge,
            textAlign: TextAlign.center,
          ),
          TextField(
            onChanged: _viewModel.setEmail,
            decoration: const InputDecoration(labelText: 'Email'),
            keyboardType: TextInputType.emailAddress,
            textInputAction: TextInputAction.next,
            autocorrect: false,
            autofillHints: const [AutofillHints.email],
          ),
          TextField(
            onChanged: _viewModel.setPassword,
            onSubmitted: (_) => _viewModel.submit(),
            decoration: const InputDecoration(labelText: 'Password'),
            obscureText: true,
            autofillHints: [
              isSignUp ? AutofillHints.newPassword : AutofillHints.password,
            ],
          ),
          if (error != null)
            Semantics(
              liveRegion: true,
              child: Text(
                _message(error),
                style: TextStyle(color: theme.colorScheme.error),
                textAlign: TextAlign.center,
              ),
            ),
          FilledButton(
            onPressed: _viewModel.canSubmit ? _viewModel.submit : null,
            child: Text(isSignUp ? 'Create account' : 'Sign in'),
          ),
          TextButton(
            onPressed: _viewModel.isLoading ? null : _viewModel.toggleMode,
            child: Text(
              isSignUp
                  ? 'Have an account? Sign in'
                  : 'New here? Create an account',
            ),
          ),
        ],
      ),
    );
  }
}

String _message(AuthError error) => switch (error) {
  AuthError.invalidEmail => 'That email address is not valid.',
  AuthError.wrongCredentials => 'Wrong email or password.',
  AuthError.emailInUse => 'An account with this email already exists.',
  AuthError.weakPassword => 'Use a password with at least 6 characters.',
  AuthError.noConnection => 'No connection. Check your internet and try again.',
  AuthError.unknown => 'Something went wrong. Please try again.',
};
