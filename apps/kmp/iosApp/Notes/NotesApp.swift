import Shared
import SwiftUI

@main
struct NotesApp: App {
    private let shared: SharedApp

    init() {
        #if DEBUG
        shared = startSharedApp(useEmulators: true)
        #else
        shared = startSharedApp(useEmulators: false)
        #endif
    }

    var body: some Scene {
        WindowGroup {
            RootView(shared: shared)
        }
    }
}
