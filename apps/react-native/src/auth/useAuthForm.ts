import { useRef, useState } from 'react';

import { AuthError, type AuthErrorReason, type AuthRepository } from '@/data/AuthRepository';

/** The state of the sign-in screen. */
export function useAuthForm(repository: AuthRepository) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [isSignUp, setIsSignUp] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<AuthErrorReason | null>(null);
  // Known at once, unlike state, so a quick second tap cannot start a second request.
  const isRunning = useRef(false);

  const canSubmit = email.trim() !== '' && password !== '' && !isLoading;

  async function submit() {
    if (!canSubmit || isRunning.current) return;
    isRunning.current = true;
    setIsLoading(true);
    setError(null);
    try {
      if (isSignUp) {
        await repository.signUp(email.trim(), password);
      } else {
        await repository.signIn(email.trim(), password);
      }
      setPassword('');
    } catch (e) {
      setError(e instanceof AuthError ? e.reason : 'unknown');
    } finally {
      isRunning.current = false;
      setIsLoading(false);
    }
  }

  return {
    email,
    password,
    isSignUp,
    isLoading,
    error,
    canSubmit,
    changeEmail(value: string) {
      setEmail(value);
      setError(null);
    },
    changePassword(value: string) {
      setPassword(value);
      setError(null);
    },
    toggleMode() {
      setIsSignUp((value) => !value);
      setError(null);
    },
    submit,
  };
}
