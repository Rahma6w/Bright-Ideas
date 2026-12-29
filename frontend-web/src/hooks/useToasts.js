// Bright Ideas — Hook React personnalisé (useToasts) mutualisant la logique d'état ou d'appel API.
import { useCallback, useRef, useState } from 'react';
import i18n from '../i18n';

const MAX_VISIBLE = 3;

// Fonction / Composant useToasts.
export function useToasts() {
  const [toasts, setToasts] = useState([]);
  const nextId = useRef(0);

  const showToast = useCallback((message) => {
    nextId.current += 1;
    const toast = { id: nextId.current, message: i18n.t(message) };
    setToasts((current) => [...current, toast].slice(-MAX_VISIBLE));
  }, []);

  const dismissToast = useCallback((id) => {
    setToasts((current) => current.filter((toast) => toast.id !== id));
  }, []);

  return { toasts, showToast, dismissToast };
}
