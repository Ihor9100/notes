export type AuthErrorReason =
  | 'invalidEmail'
  | 'wrongCredentials'
  | 'emailInUse'
  | 'weakPassword'
  | 'noConnection'
  | 'unknown';

/** The only error that signing in and signing up can fail with. */
export class AuthError extends Error {
  constructor(
    readonly reason: AuthErrorReason,
    cause?: unknown,
  ) {
    super(reason, { cause });
  }
}

export type Unsubscribe = () => void;

export interface AuthRepository {
  /** Calls back with the signed-in user's ID, or null, now and on every change. */
  onUserIdChange(listener: (userId: string | null) => void): Unsubscribe;
  signIn(email: string, password: string): Promise<void>;
  signUp(email: string, password: string): Promise<void>;
  signOut(): void;
}
