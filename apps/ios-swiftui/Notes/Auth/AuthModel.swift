import Foundation
import Observation

@Observable
final class AuthModel {
    var email = "" { didSet { error = nil } }
    var password = "" { didSet { error = nil } }
    private(set) var isSignUp = false
    private(set) var isLoading = false
    private(set) var error: AuthError?

    private let repository: AuthRepository

    init(repository: AuthRepository) {
        self.repository = repository
    }

    var canSubmit: Bool { !trimmedEmail.isEmpty && !password.isEmpty && !isLoading }

    private var trimmedEmail: String { email.trimmingCharacters(in: .whitespacesAndNewlines) }

    func toggleMode() {
        isSignUp.toggle()
        error = nil
    }

    func submit() async {
        guard canSubmit else { return }
        isLoading = true
        error = nil
        defer { isLoading = false }
        do throws(AuthError) {
            if isSignUp {
                try await repository.signUp(email: trimmedEmail, password: password)
            } else {
                try await repository.signIn(email: trimmedEmail, password: password)
            }
            password = ""
        } catch {
            self.error = error
        }
    }
}
