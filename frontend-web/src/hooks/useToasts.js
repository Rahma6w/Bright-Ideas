import { useCallback, useRef, useState } from 'react';

const MAX_VISIBLE = 3;

export function useToasts() {
  const [toasts, setToasts] = useState([]);
  const nextId = useRef(0);

  const showToast = useCallback((message) => {
    nextId.current += 1;
    const toast = { id: nextId.current, message };
    setToasts((current) => [...current, toast].slice(-MAX_VISIBLE));
  }, []);

  const dismissToast = useCallback((id) => {
    setToasts((current) => current.filter((toast) => toast.id !== id));
  }, []);

  return { toasts, showToast, dismissToast };
}
