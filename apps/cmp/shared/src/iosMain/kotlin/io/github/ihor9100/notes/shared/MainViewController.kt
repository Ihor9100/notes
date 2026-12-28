package io.github.ihor9100.notes.shared

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/** Shows [App] in an iOS app. */
fun mainViewController(shared: SharedApp): UIViewController = ComposeUIViewController { App(shared) }
