// Bright Ideas — Hook React personnalisé (useAsync) mutualisant la logique d'état ou d'appel API.
import { useEffect, useState } from 'react';

/**
 * Runs an async service call and tracks its state.
 * `load` must be stable (a module function or wrapped in useCallback):
 * a new function identity triggers a new request.
 */
export function useAsync(load) {
  const [result, setResult] = useState({ load: null, data: null, error: null });

  useEffect(() => {
    let cancelled = false;
    load().then(
      (data) => !cancelled && setResult({ load, data, error: null }),
      (error) => !cancelled && setResult({ load, data: null, error }),
    );
    return () => {
      cancelled = true;
    };
  }, [load]);

  const isLoading = result.load !== load;
  return {
    data: isLoading ? null : result.data,
    error: isLoading ? null : result.error,
    isLoading,
  };
}
