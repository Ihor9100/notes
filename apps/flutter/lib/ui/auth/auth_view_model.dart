import 'package:flutter/foundation.dart';

import '../../data/auth_repository.dart';

class AuthViewModel extends ChangeNotifier {
  AuthViewModel(this._auth);

  final AuthRepository _auth;
  String _email = '';
  String _password = '';
  bool _isSignUp = false;
  bool _isLoading = false;
  AuthError? _error;

  bool get isSignUp => _isSignUp;
  bool get isLoading => _isLoading;
  AuthError? get error => _error;
  bool get canSubmit =>
      _email.trim().isNotEmpty && _password.isNotEmpty && !_isLoading;

  void setEmail(String email) {
    _email = email;
    _error = null;
    notifyListeners();
  }

  void setPassword(String password) {
    _password = password;
    _error = null;
    notifyListeners();
  }

  void toggleMode() {
    _isSignUp = !_isSignUp;
    _error = null;
    notifyListeners();
  }

  Future<void> submit() async {
    if (!canSubmit) return;
    _isLoading = true;
    _error = null;
    notifyListeners();
    try {
      final request = _isSignUp ? _auth.signUp : _auth.signIn;
      await request(_email.trim(), _password);
      // Nothing to update: the app now replaces this screen with the notes.
    } on AuthException catch (e) {
      _isLoading = false;
      _error = e.error;
      notifyListeners();
    }
  }
}
