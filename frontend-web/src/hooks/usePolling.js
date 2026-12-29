// Bright Ideas — Hook React personnalisé (usePolling) mutualisant la logique d'état ou d'appel API.
import { useEffect, useRef } from 'react';

/** Calls `callback` every `delay` ms while the tab is visible. The newest callback is always used. */
export function usePolling(callback, delay, enabled = true) {
  const latest = useRef(callback);
  useEffect(() => {
    latest.current = callback;
  });

  useEffect(() => {
    if (!enabled) return undefined;
    const timer = setInterval(() => {
      if (!document.hidden) latest.current();
    }, delay);
    return () => clearInterval(timer);
  }, [delay, enabled]);
}
