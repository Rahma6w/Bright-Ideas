// Bright Ideas — Hook React personnalisé (useHashRoute) mutualisant la logique d'état ou d'appel API.
import { useCallback, useEffect, useMemo, useState } from 'react';

const readHash = () => window.location.hash.replace(/^#\/?/, '');

/**
 * Minimal hash-based navigation (supports Back/Forward without a router
 * dependency). "#/profile/123?x=1" gives route "profile", param "123", query x=1.
 */
export function useHashRoute(fallback) {
  const [hash, setHash] = useState(readHash);

  useEffect(() => {
    // Gestionnaire onChange.
    const onChange = () => {
      setHash(readHash());
      window.scrollTo(0, 0);
    };
    window.addEventListener('hashchange', onChange);
    return () => window.removeEventListener('hashchange', onChange);
  }, []);

  const navigate = useCallback((next) => {
    window.location.hash = `/${next}`;
  }, []);

  const parts = useMemo(() => {
    const [path, search = ''] = hash.split('?');
    const [route, param] = path.split('/');
    return { route: route || fallback, param: param || null, query: new URLSearchParams(search) };
  }, [hash, fallback]);

  return { ...parts, navigate };
}
