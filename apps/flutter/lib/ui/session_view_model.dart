import 'dart:async';

import 'package:flutter/foundation.dart';

import '../data/auth_repository.dart';

/// Holds the signed-in user's ID, or null when signed out.
class SessionViewModel extends ValueNotifier<String?> {
  SessionViewModel(AuthRepository auth) : super(auth.currentUserId) {
    _subscription = auth.userId.listen((id) => value = id);
  }

  late final StreamSubscription<String?> _subscription;

  @override
  void dispose() {
    _subscription.cancel();
    super.dispose();
  }
}
