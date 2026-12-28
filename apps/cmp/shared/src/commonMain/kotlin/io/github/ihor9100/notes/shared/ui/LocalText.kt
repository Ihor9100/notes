package io.github.ihor9100.notes.shared.ui

import kotlin.time.Instant

/** The date and time, written the way the user's phone is set up. */
internal expect fun Instant.toLocalText(): String
