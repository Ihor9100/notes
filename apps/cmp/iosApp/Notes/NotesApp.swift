import Shared
import SwiftUI

@main
struct NotesApp: App {
    private let shared: SharedApp

    init() {
        #if DEBUG
        shared = SharedApp_iosKt.startSharedApp(useEmulators: true)
        #else
        shared = SharedApp_iosKt.startSharedApp(useEmulators: false)
        #endif
    }

    var body: some Scene {
        WindowGroup {
            // Compose handles the safe areas and the keyboard by itself.
            ComposeView(shared: shared).ignoresSafeArea()
        }
    }
}

/// Shows the shared Compose screens in SwiftUI.
private struct ComposeView: UIViewControllerRepresentable {
    let shared: SharedApp

    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.mainViewController(shared: shared)
    }

    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}
