import { act, renderHook } from '@testing-library/react-native';

import { AuthError } from '@/data/AuthRepository';
import { FakeAuthRepository } from '@/test/fakes';

import { useAuthForm } from './useAuthForm';

async function setUp() {
  const repository = new FakeAuthRepository();
  const { result } = await renderHook(() => useAuthForm(repository));
  return { repository, form: result };
}

async function fillIn(form: Awaited<ReturnType<typeof setUp>>['form']) {
  await act(() => {
    form.current.changeEmail(' a@b.c ');
    form.current.changePassword('secret');
  });
}

test('cannot submit until both fields are filled in', async () => {
  const { form } = await setUp();
  expect(form.current.canSubmit).toBe(false);
  await act(() => form.current.changeEmail('a@b.c'));
  expect(form.current.canSubmit).toBe(false);
  await act(() => form.current.changePassword('secret'));
  expect(form.current.canSubmit).toBe(true);
});

test('a running request blocks a second one, and success clears the password', async () => {
  const { form, repository } = await setUp();
  const { promise, resolve } = Promise.withResolvers<void>();
  repository.result = promise;
  await fillIn(form);
  await act(() => {
    void form.current.submit();
    void form.current.submit();
  });
  expect(form.current.canSubmit).toBe(false);
  expect(repository.calls).toEqual(['signIn a@b.c']);

  await act(() => resolve());
  expect(form.current.password).toBe('');
  expect(form.current.isLoading).toBe(false);
});

test('sign-up mode creates an account', async () => {
  const { form, repository } = await setUp();
  await fillIn(form);
  await act(() => form.current.toggleMode());
  await act(() => form.current.submit());
  expect(repository.calls).toEqual(['signUp a@b.c']);
});

test('an error is shown until the user edits', async () => {
  const { form, repository } = await setUp();
  repository.result = Promise.reject(new AuthError('wrongCredentials'));
  await fillIn(form);
  await act(() => form.current.submit());
  expect(form.current.error).toBe('wrongCredentials');
  expect(form.current.canSubmit).toBe(true);

  await act(() => form.current.changePassword('secret2'));
  expect(form.current.error).toBeNull();
});
