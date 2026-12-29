// Bright Ideas — Hook React personnalisé (useDebouncedValue) mutualisant la logique d'état ou d'appel API.
import { useEffect, useState } from 'react';

// Fonction / Composant useDebouncedValue.
export function useDebouncedValue(value, delay = 250) {
  const [debounced, setDebounced] = useState(value);

  useEffect(() => {
    const timer = setTimeout(() => setDebounced(value), delay);
    return () => clearTimeout(timer);
  }, [value, delay]);

  return debounced;
}
