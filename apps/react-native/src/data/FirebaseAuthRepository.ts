import {
  type Auth,
  createUserWithEmailAndPassword,
  onAuthStateChanged,
  signInWithEmailAndPassword,
  signOut,
} from '@react-native-firebase/auth';

import { AuthError, type AuthErrorReason, type AuthRepository } from './AuthRepository';

export class FirebaseAuthRepository implements AuthRepository {
  constructor(private readonly auth: Auth) {}

  onUserIdChange(listener: (userId: string | null) => void) {
    return onAuthStateChanged(this.auth, (user) => listener(user?.uid ?? null));
  }

  async signIn(email: string, password: string) {
    await signInWithEmailAndPassword(this.auth, email, password).catch(throwAuthError);
  }

  async signUp(email: string, password: string) {
    await createUserWithEmailAndPassword(this.auth, email, password).catch(throwAuthError);
  }

  signOut() {
    signOut(this.auth).catch((error: unknown) => console.warn('Sign-out failed', error));
  }
}

const reasons: Record<string, AuthErrorReason | undefined> = {
  'auth/invalid-email': 'invalidEmail',
  'auth/invalid-credential': 'wrongCredentials',
  'auth/user-disabled': 'wrongCredentials',
  'auth/user-not-found': 'wrongCredentials',
  'auth/wrong-password': 'wrongCredentials',
  'auth/email-already-in-use': 'emailInUse',
  'auth/weak-password': 'weakPassword',
  'auth/network-request-failed': 'noConnection',
};

function throwAuthError(error: unknown): never {
  const { code = '', message = '' } = error as { code?: string; message?: string };
  let reason = reasons[code] ?? 'unknown';
  // Android reports some connection failures as an "internal error", told apart only by the message.
  if (reason === 'unknown' && /Failed to connect|Unable to resolve host/.test(message)) {
    reason = 'noConnection';
  }
  if (reason === 'unknown') console.warn('Unexpected sign-in error', code, message);
  throw new AuthError(reason, error);
}
