package io.github.ihor9100.notes.shared.ui

import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.stateDescription

// Compose 1.13 gives VoiceOver the real password. A state description replaces it.
internal actual fun SemanticsPropertyReceiver.hidePassword(length: Int) {
    stateDescription = "•".repeat(length)
}
