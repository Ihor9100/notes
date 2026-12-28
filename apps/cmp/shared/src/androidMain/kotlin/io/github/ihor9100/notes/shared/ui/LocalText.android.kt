package io.github.ihor9100.notes.shared.ui

import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.time.Instant
import kotlin.time.toJavaInstant

private val format = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)

internal actual fun Instant.toLocalText(): String =
    format.format(toJavaInstant().atZone(ZoneId.systemDefault()))
