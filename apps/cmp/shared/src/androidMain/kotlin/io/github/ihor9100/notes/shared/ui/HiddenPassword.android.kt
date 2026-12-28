package io.github.ihor9100.notes.shared.ui

import androidx.compose.ui.semantics.SemanticsPropertyReceiver

// Compose already does this on Android.
internal actual fun SemanticsPropertyReceiver.hidePassword(length: Int) = Unit
