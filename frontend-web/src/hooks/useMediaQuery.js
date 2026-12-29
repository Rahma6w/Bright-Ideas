// Bright Ideas — Hook React personnalisé (useMediaQuery) mutualisant la logique d'état ou d'appel API.
import { useCallback, useSyncExternalStore } from 'react';

// Fonction / Composant useMediaQuery.
export function useMediaQuery(query) {
  const subscribe = useCallback(
    (onChange) => {
      const list = window.matchMedia(query);
      list.addEventListener('change', onChange);
      return () => list.removeEventListener('change', onChange);
    },
    [query],
  );
  return useSyncExternalStore(subscribe, () => window.matchMedia(query).matches);
}
