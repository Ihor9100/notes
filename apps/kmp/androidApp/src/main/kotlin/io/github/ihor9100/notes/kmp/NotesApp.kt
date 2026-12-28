package io.github.ihor9100.notes.kmp

import android.app.Application
import io.github.ihor9100.notes.shared.SharedApp
import io.github.ihor9100.notes.shared.startSharedApp

class NotesApp : Application() {

    lateinit var shared: SharedApp
        private set

    override fun onCreate() {
        super.onCreate()
        shared = startSharedApp(this, useEmulators = BuildConfig.DEBUG)
    }
}
