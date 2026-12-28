protocol AuthRepository {
    var currentUserID: String? { get }

    /// The signed-in user's ID, or nil when signed out, followed by every change.
    func userIDs() -> any AsyncSequence<String?, Never>

    func signIn(email: String, password: String) async throws(AuthError)
    func signUp(email: String, password: String) async throws(AuthError)
    func signOut()
}

enum AuthError: Error {
    case invalidEmail, wrongCredentials, emailInUse, weakPassword, noConnection, unknown
}
