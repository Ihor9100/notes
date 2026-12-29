import { createContext, use } from 'react';

import type { AuthRepository } from './AuthRepository';
import type { NotesRepository } from './NotesRepository';

export type Repositories = { auth: AuthRepository; notes: NotesRepository };

/** Gives the screens their repositories. Tests provide fake ones. */
export const RepositoriesContext = createContext<Repositories | null>(null);

export function useRepositories(): Repositories {
  const repositories = use(RepositoriesContext);
  if (!repositories) throw new Error('RepositoriesContext is missing');
  return repositories;
}
