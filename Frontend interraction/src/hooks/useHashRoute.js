import { useCallback, useEffect, useState } from 'react';

const readRoute = (fallback) => window.location.hash.replace(/^#\/?/, '') || fallback;

/**
 * Minimal hash-based navigation (supports Back/Forward without a router
 * dependency). Swap for the platform's router when this module is integrated.
 */
export function useHashRoute(fallback) {
  const [route, setRoute] = useState(() => readRoute(fallback));

  useEffect(() => {
    const onChange = () => {
      setRoute(readRoute(fallback));
      window.scrollTo(0, 0);
    };
    window.addEventListener('hashchange', onChange);
    return () => window.removeEventListener('hashchange', onChange);
  }, [fallback]);

  const navigate = useCallback((next) => {
    window.location.hash = `/${next}`;
  }, []);

  return { route, navigate };
}
