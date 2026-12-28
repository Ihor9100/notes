import FirebaseAuth
import os

final class FirebaseAuthRepository: AuthRepository {
    private let auth: Auth
    private let logger = Logger(subsystem: "Notes", category: "Auth")

    init(auth: Auth) {
        self.auth = auth
    }

    var currentUserID: String? { auth.currentUser?.uid }

    func userIDs() -> any AsyncSequence<String?, Never> {
        auth.authStateChanges.map { $0?.uid }
    }

    func signIn(email: String, password: String) async throws(AuthError) {
        do {
            _ = try await auth.signIn(withEmail: email, password: password)
        } catch {
            throw authError(from: error)
        }
    }

    func signUp(email: String, password: String) async throws(AuthError) {
        do {
            _ = try await auth.createUser(withEmail: email, password: password)
        } catch {
            throw authError(from: error)
        }
    }

    func signOut() {
        do {
            try auth.signOut()
        } catch {
            logger.error("Sign-out failed: \(error)")
        }
    }

    private func authError(from error: Error) -> AuthError {
        switch AuthErrorCode(rawValue: (error as NSError).code) {
        case .invalidEmail: return .invalidEmail
        case .wrongPassword, .userNotFound, .invalidCredential: return .wrongCredentials
        case .emailAlreadyInUse: return .emailInUse
        case .weakPassword: return .weakPassword
        case .networkError: return .noConnection
        default:
            logger.error("Unexpected sign-in error: \(error)")
            return .unknown
        }
    }
}
