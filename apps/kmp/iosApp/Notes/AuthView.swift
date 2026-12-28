import Shared
import SwiftUI

struct AuthView: View {
    @State private var viewModel: AuthViewModel
    @State private var state: AuthState
    @FocusState private var focus: Field?

    private enum Field { case email, password }

    init(viewModel: AuthViewModel) {
        _viewModel = State(initialValue: viewModel)
        _state = State(initialValue: viewModel.state.value)
    }

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    TextField("Email", text: email)
                        .accessibilityLabel("Email")
                        .textContentType(.username)
                        .keyboardType(.emailAddress)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                        .focused($focus, equals: .email)
                        .submitLabel(.next)
                        .onSubmit { focus = .password }
                    SecureField("Password", text: password)
                        .accessibilityLabel("Password")
                        .textContentType(state.isSignUp ? .newPassword : .password)
                        .focused($focus, equals: .password)
                        .submitLabel(.go)
                        .onSubmit(viewModel.onSubmit)
                } footer: {
                    if let error = state.error {
                        ErrorMessage(message: error.message)
                    }
                }
                Section {
                    Button(action: viewModel.onSubmit) {
                        HStack {
                            Text(state.isSignUp ? "Create account" : "Sign in")
                            if state.isLoading {
                                Spacer()
                                ProgressView()
                            }
                        }
                    }
                    .disabled(!state.canSubmit)
                    Button(
                        state.isSignUp ? "Have an account? Sign in" : "New here? Create an account",
                        action: viewModel.onToggleMode
                    )
                    .disabled(state.isLoading)
                }
            }
            .navigationTitle("Notes")
        }
        .follow(viewModel.state, into: $state)
    }

    // Reading the state back at once keeps the text field and the view model in step.
    private var email: Binding<String> {
        Binding { state.email } set: {
            viewModel.onEmailChange(email: $0)
            state = viewModel.state.value
        }
    }

    private var password: Binding<String> {
        Binding { state.password } set: {
            viewModel.onPasswordChange(password: $0)
            state = viewModel.state.value
        }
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
