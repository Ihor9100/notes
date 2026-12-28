package io.github.ihor9100.notes.shared

import android.content.Context

fun startSharedApp(context: Context, useEmulators: Boolean): SharedApp =
    // The host computer, as seen from an Android emulator.
    startSharedApp(context, platform = "android", emulatorHost = "10.0.2.2".takeIf { useEmulators })
