import SwiftUI

struct AuthView: View {
    @State private var model: AuthModel
    @FocusState private var focus: Field?

    private enum Field { case email, password }

    init(repository: AuthRepository) {
        _model = State(initialValue: AuthModel(repository: repository))
    }

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    TextField("Email", text: $model.email)
                        .accessibilityLabel("Email")
                        .textContentType(.username)
                        .keyboardType(.emailAddress)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                        .focused($focus, equals: .email)
                        .submitLabel(.next)
                        .onSubmit { focus = .password }
                    SecureField("Password", text: $model.password)
                        .accessibilityLabel("Password")
                        .textContentType(model.isSignUp ? .newPassword : .password)
                        .focused($focus, equals: .password)
                        .submitLabel(.go)
                        .onSubmit(submit)
                } footer: {
                    if let error = model.error {
                        ErrorMessage(message: error.message)
                    }
                }
                Section {
                    Button(action: submit) {
                        HStack {
                            Text(model.isSignUp ? "Create account" : "Sign in")
                            if model.isLoading {
                                Spacer()
                                ProgressView()
                            }
                        }
                    }
                    .disabled(!model.canSubmit)
                    Button(
                        model.isSignUp ? "Have an account? Sign in" : "New here? Create an account",
                        action: model.toggleMode
                    )
                    .disabled(model.isLoading)
                }
            }
            .navigationTitle("Notes")
        }
    }

    private func submit() {
        Task { await model.submit() }
    }
}

private extension AuthError {
    var message: LocalizedStringResource {
        switch self {
        case .invalidEmail: "That email address is not valid."
        case .wrongCredentials: "Wrong email or password."
        case .emailInUse: "An account with this email already exists."
        case .weakPassword: "Use a password with at least 6 characters."
        case .noConnection: "No connection. Check your internet and try again."
        case .unknown: "Something went wrong. Please try again."
        }
    }
}

#if DEBUG
#Preview {
    AuthView(repository: PreviewAuthRepository())
}
#endif
