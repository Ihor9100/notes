import 'package:firebase_auth/firebase_auth.dart';
import 'package:flutter/foundation.dart';

abstract interface class AuthRepository {
  String? get currentUserId;

  /// The signed-in user's ID, or null when signed out.
  Stream<String?> get userId;

  /// Throws an [AuthException] on failure.
  Future<void> signIn(String email, String password);

  /// Throws an [AuthException] on failure.
  Future<void> signUp(String email, String password);

  Future<void> signOut();
}

enum AuthError {
  invalidEmail,
  wrongCredentials,
  emailInUse,
  weakPassword,
  noConnection,
  unknown,
}

class AuthException implements Exception {
  const AuthException(this.error);

  final AuthError error;
}

class FirebaseAuthRepository implements AuthRepository {
  FirebaseAuthRepository(this._auth);

  final FirebaseAuth _auth;

  @override
  String? get currentUserId => _auth.currentUser?.uid;

  @override
  Stream<String?> get userId =>
      _auth.authStateChanges().map((user) => user?.uid).distinct();

  @override
  Future<void> signIn(String email, String password) => _mapErrors(
    () => _auth.signInWithEmailAndPassword(email: email, password: password),
  );

  @override
  Future<void> signUp(String email, String password) => _mapErrors(
    () =>
        _auth.createUserWithEmailAndPassword(email: email, password: password),
  );

  @override
  Future<void> signOut() => _auth.signOut();

  Future<void> _mapErrors(Future<void> Function() request) async {
    try {
      await request();
    } on FirebaseException catch (e) {
      final error = _toAuthError(e);
      if (error == AuthError.unknown) {
        debugPrint('Unexpected sign-in error: $e');
      }
      throw AuthException(error);
    }
  }

  AuthError _toAuthError(FirebaseException e) => switch (e.code) {
    'invalid-email' => AuthError.invalidEmail,
    'invalid-credential' ||
    'user-not-found' ||
    'wrong-password' ||
    'user-disabled' => AuthError.wrongCredentials,
    'email-already-in-use' => AuthError.emailInUse,
    'weak-password' => AuthError.weakPassword,
    'network-request-failed' => AuthError.noConnection,
    _ => _isConnectionFailure(e) ? AuthError.noConnection : AuthError.unknown,
  };

  /// Android reports some connection failures as an "internal error", told
  /// apart only by the message.
  bool _isConnectionFailure(FirebaseException e) {
    final message = e.message ?? '';
    return message.contains('Failed to connect') ||
        message.contains('Unable to resolve host');
  }
}
