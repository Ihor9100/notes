package io.github.ihor9100.notes.shared.ui

import androidx.compose.ui.semantics.SemanticsPropertyReceiver

/** Keeps screen readers from reading out a password of [length] characters. */
internal expect fun SemanticsPropertyReceiver.hidePassword(length: Int)
