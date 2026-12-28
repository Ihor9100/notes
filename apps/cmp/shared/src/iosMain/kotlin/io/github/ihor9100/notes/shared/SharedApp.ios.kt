package io.github.ihor9100.notes.shared

fun startSharedApp(useEmulators: Boolean): SharedApp =
    startSharedApp(context = null, platform = "ios", emulatorHost = "localhost".takeIf { useEmulators })
