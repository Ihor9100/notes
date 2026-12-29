import { act, renderHook } from '@testing-library/react-native';

import { FakeNotesRepository, note } from '@/test/fakes';

import { useNotes } from './useNotes';

test('starts loading', async () => {
  const repository = new FakeNotesRepository();
  repository.onNotesChange = () => () => {};
  const { result } = await renderHook(() => useNotes(repository));
  expect(result.current.state).toEqual({ status: 'loading' });
});

test('follows the repository', async () => {
  const repository = new FakeNotesRepository([note('1')]);
  const { result } = await renderHook(() => useNotes(repository));
  expect(result.current.state).toEqual({ status: 'loaded', notes: [note('1')] });

  await act(() => repository.setNotes([]));
  expect(result.current.state).toEqual({ status: 'loaded', notes: [] });
});

test('a failed load can be retried', async () => {
  const repository = new FakeNotesRepository([note('1')]);
  repository.readError = true;
  const { result } = await renderHook(() => useNotes(repository));
  expect(result.current.state).toEqual({ status: 'error' });

  repository.readError = false;
  await act(() => result.current.retry());
  expect(result.current.state).toEqual({ status: 'loaded', notes: [note('1')] });
});
