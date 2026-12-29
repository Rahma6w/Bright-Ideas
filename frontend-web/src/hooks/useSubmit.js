// Bright Ideas — Hook React personnalisé (useSubmit) mutualisant la logique d'état ou d'appel API.
import { useState } from 'react';

/**
 * Shared form behaviour: client checks first, then the request, then the
 * server's field errors (or one general message).
 */
export function useSubmit() {
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [isSending, setIsSending] = useState(false);

  const submit = (checks, send) => async (event) => {
    event?.preventDefault();
    if (isSending) return;
    const found = Object.fromEntries(Object.entries(checks).filter(([, message]) => message));
    setErrors(found);
    setServerError('');
    if (Object.keys(found).length > 0) return;

    setIsSending(true);
    try {
      await send();
    } catch (error) {
      const fields = error.errors ?? {};
      setErrors(fields);
      // Show the general message when no visible field explains the problem.
      if (!Object.keys(fields).some((field) => field in checks)) setServerError(error.message);
    } finally {
      setIsSending(false);
    }
  };

  return { errors, serverError, isSending, submit };
}
