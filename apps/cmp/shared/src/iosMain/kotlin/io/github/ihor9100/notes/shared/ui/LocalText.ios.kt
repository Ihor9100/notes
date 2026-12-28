package io.github.ihor9100.notes.shared.ui

import kotlin.time.Instant
import platform.Foundation.NSDate
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterMediumStyle
import platform.Foundation.NSDateFormatterShortStyle

private val format = NSDateFormatter().apply {
    dateStyle = NSDateFormatterMediumStyle
    timeStyle = NSDateFormatterShortStyle
}

internal actual fun Instant.toLocalText(): String = format.stringFromDate(NSDate.dateWithTimeIntervalSince1970(toEpochMilliseconds() / 1000.0))
