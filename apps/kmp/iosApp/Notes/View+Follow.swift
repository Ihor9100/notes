import Shared
import SwiftUI

extension View {
    /// Keeps `binding` equal to a Kotlin state for as long as the view is shown.
    ///
    /// Values are delivered with a small delay, so a delivered value can be older than what the user
    /// has typed since. This reads the current value instead, so that no typed letters are lost.
    func follow<Value>(_ flow: SkieSwiftStateFlow<Value>, into binding: Binding<Value>) -> some View {
        collect(flow: flow) { _ in binding.wrappedValue = flow.value }
    }
}
