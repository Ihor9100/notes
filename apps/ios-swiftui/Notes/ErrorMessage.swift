import SwiftUI

/// An error shown under a form field. VoiceOver reads it aloud when it appears.
struct ErrorMessage: View {
    let message: LocalizedStringResource

    var body: some View {
        Label {
            Text(message).foregroundStyle(Color.primary)
        } icon: {
            Image(systemName: "exclamationmark.circle.fill").foregroundStyle(.red)
        }
        .onAppear {
            AccessibilityNotification.Announcement(String(localized: message)).post()
        }
    }
}
