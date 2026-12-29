import { act, renderHook } from '@testing-library/react-native';

import { FakeAuthRepository } from '@/test/fakes';

import { useUserId } from './useUserId';

test('follows signing in and out', async () => {
  const repository = new FakeAuthRepository();
  const { result } = await renderHook(() => useUserId(repository));
  expect(result.current).toBeNull();
  await act(() => repository.signIn('a@b.c'));
  expect(result.current).toBe('user');
  await act(() => repository.signOut());
  expect(result.current).toBeNull();
});
