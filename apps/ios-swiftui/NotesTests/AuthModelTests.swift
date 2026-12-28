import Testing
@testable import Notes

struct AuthModelTests {
    private let repository = FakeAuthRepository()
    private let model: AuthModel

    init() {
        model = AuthModel(repository: repository)
    }

    private func fillIn() {
        model.email = " a@b.c "
        model.password = "secret"
    }

    @Test func cannotSubmitUntilBothFieldsAreFilledIn() {
        #expect(!model.canSubmit)
        model.email = "a@b.c"
        #expect(!model.canSubmit)
        model.password = "secret"
        #expect(model.canSubmit)
    }

    @Test func aRunningRequestBlocksASecondOne() async {
        fillIn()
        repository.duringRequest = { [model] in
            #expect(!model.canSubmit)
            await model.submit()
        }
        await model.submit()
        #expect(repository.calls == ["signIn a@b.c"])
        #expect(model.password.isEmpty)
        #expect(!model.isLoading)
    }

    @Test func signUpModeCreatesAnAccount() async {
        fillIn()
        model.toggleMode()
        await model.submit()
        #expect(repository.calls == ["signUp a@b.c"])
    }

    @Test func anErrorIsShownUntilTheUserEdits() async {
        repository.error = .wrongCredentials
        fillIn()
        await model.submit()
        #expect(model.error == .wrongCredentials)
        #expect(model.canSubmit)
        model.password = "secret2"
        #expect(model.error == nil)
    }
}
