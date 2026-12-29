import type { AuthErrorReason } from '@/data/AuthRepository';

export const strings = {
  signIn: 'Sign in',
  signUp: 'Create account',
  switchToSignUp: 'New here? Create an account',
  switchToSignIn: 'Have an account? Sign in',
  email: 'Email',
  password: 'Password',

  notes: 'Notes',
  noNotes: 'No notes yet',
  notesError: 'Could not load your notes.',
  writeError: 'A change could not be saved.',
  retry: 'Try again',
  addNote: 'Add note',
  signOut: 'Sign out',
  untitled: 'Untitled',

  newNote: 'New note',
  editNote: 'Edit note',
  title: 'Title',
  text: 'Text',
  save: 'Save',
  back: 'Back',
  delete: 'Delete',
  cancel: 'Cancel',
  discard: 'Discard',
  deleteQuestion: 'Delete this note?',
  discardQuestion: 'Discard your changes?',
  noteError: 'Could not open this note.',
  lengthLimit: (length: number, limit: number) => `${length} of ${limit} characters`,
  loading: 'Loading',
};

export const authErrors: Record<AuthErrorReason, string> = {
  invalidEmail: 'That email address is not valid.',
  wrongCredentials: 'Wrong email or password.',
  emailInUse: 'An account with this email already exists.',
  weakPassword: 'Use a password with at least 6 characters.',
  noConnection: 'No connection. Check your internet and try again.',
  unknown: 'Something went wrong. Please try again.',
};
