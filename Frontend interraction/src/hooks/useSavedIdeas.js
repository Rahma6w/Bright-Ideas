import { useCallback } from 'react';
import { useApp } from '../context/AppContext';
import { getIdeasByIds } from '../services/ideaService';
import { useAsync } from './useAsync';

export function useSavedIdeas() {
  const { savedIds } = useApp();
  // Load once with the ids present on arrival...
  const load = useCallback(() => getIdeasByIds(savedIds), []);
  const { data, error, isLoading } = useAsync(load);
  // ...then hide cards as soon as they are unsaved, without reloading.
  const ideas = (data ?? []).filter((idea) => savedIds.includes(idea.id));
  return { ideas, error, isLoading };
}
