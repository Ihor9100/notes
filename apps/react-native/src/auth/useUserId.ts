import { useEffect, useState } from 'react';

import type { AuthRepository } from '@/data/AuthRepository';

/** The signed-in user's ID, null when signed out, or undefined while that is not known yet. */
export function useUserId(repository: AuthRepository) {
  const [userId, setUserId] = useState<string | null>();
  useEffect(() => repository.onUserIdChange(setUserId), [repository]);
  return userId;
}
