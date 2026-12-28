import XCTest

/// Needs the Firebase emulators to be running on this computer.
@MainActor
final class NotesFlowTests: XCTestCase {
    private let app = XCUIApplication()
    private let email = "\(UUID().uuidString.lowercased())@example.com"
    private let password = "test-password"
    private var userID = ""

    override func setUp() async throws {
        continueAfterFailure = false
        userID = try await createAccount()
    }

    func testSignInCreateNoteAndSeeItInTheList() async throws {
        app.launch()
        // The keychain can keep a user signed in from an earlier run.
        if app.buttons["Sign out"].waitForExistence(timeout: 2) { app.buttons["Sign out"].tap() }

        type(email, into: app.textFields["Email"])
        type(password, into: app.secureTextFields["Password"])
        tap("Sign in")
        tap("Add note", untilVisible: app.textFields["Title"])
        type("Shopping", into: app.textFields["Title"])
        type("Milk and bread", into: app.descendants(matching: .any)["Text"].firstMatch)
        tap("Save")

        let row = app.buttons.containing(NSPredicate(format: "label CONTAINS 'Shopping'")).firstMatch
        XCTAssertTrue(row.waitForExistence(timeout: 10))
        XCTAssertTrue(row.label.contains("Milk and bread"))
        // The list also shows notes that are only saved on the phone, so ask the server too.
        try await assertServerHasNote(titled: "Shopping")
    }

    /// Uses the emulator directly, because iOS covers the sign-up form with its own password suggestion.
    private func createAccount() async throws -> String {
        let url = "http://localhost:9099/identitytoolkit.googleapis.com/v1/accounts:signUp?key=demo-key"
        var request = URLRequest(url: try XCTUnwrap(URL(string: url)))
        request.httpMethod = "POST"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        request.httpBody = try JSONEncoder().encode(["email": email, "password": password])
        let (data, _) = try await URLSession.shared.data(for: request)
        return try JSONDecoder().decode(Account.self, from: data).localId
    }

    private struct Account: Decodable {
        let localId: String
    }

    private func assertServerHasNote(titled title: String) async throws {
        let url = "http://localhost:8080/v1/projects/demo-notes/databases/(default)/documents/users/\(userID)/notes"
        var request = URLRequest(url: try XCTUnwrap(URL(string: url)))
        request.setValue("Bearer owner", forHTTPHeaderField: "Authorization")
        for _ in 1...20 {
            let (data, _) = try await URLSession.shared.data(for: request)
            if String(decoding: data, as: UTF8.self).contains(title) { return }
            try await Task.sleep(for: .milliseconds(500))
        }
        XCTFail("The note never reached the server")
    }

    private func type(_ text: String, into element: XCUIElement) {
        XCTAssertTrue(element.waitForExistence(timeout: 10))
        for _ in 1...4 {
            element.tap()
            let focused = XCTNSPredicateExpectation(predicate: NSPredicate(format: "hasKeyboardFocus == true"), object: element)
            if XCTWaiter().wait(for: [focused], timeout: 3) == .completed { break }
            dismissSavePasswordPrompt()
        }
        element.typeText(text)
    }

    private func tap(_ button: String, untilVisible element: XCUIElement) {
        for _ in 1...4 {
            tap(button)
            if element.waitForExistence(timeout: 3) { return }
            dismissSavePasswordPrompt()
        }
    }

    /// iOS offers to save the password at some point after signing in, which can swallow a tap.
    private func dismissSavePasswordPrompt() {
        let springboard = XCUIApplication(bundleIdentifier: "com.apple.springboard")
        for owner in [app, springboard] where owner.buttons["Not Now"].exists {
            owner.buttons["Not Now"].firstMatch.tap()
        }
    }

    private func tap(_ button: String) {
        let element = app.buttons[button].firstMatch
        XCTAssertTrue(element.waitForExistence(timeout: 10), "No button: \(button)")
        element.tap()
    }
}
