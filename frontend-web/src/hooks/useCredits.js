// Bright Ideas — Hook React personnalisé (useCredits) mutualisant la logique d'état ou d'appel API.
import { useCallback, useEffect, useState } from 'react';
import { api } from '../api';
import { useApp } from '../context/AppContext';

let catalogPromise = null;

/** The packs and gifts never change while the app is open, so they are loaded once. */
export function useCatalog() {
  const [catalog, setCatalog] = useState(null);
  useEffect(() => {
    catalogPromise ??= api.getCreditsCatalog().catch((error) => {
      catalogPromise = null;
      throw error;
    });
    let cancelled = false;
    catalogPromise.then((data) => !cancelled && setCatalog(data), () => {});
    return () => {
      cancelled = true;
    };
  }, []);
  return catalog;
}

/**
 * Sends a gift and keeps the balance in the header and sidebar up to date.
 * If the member cannot afford it (HTTP 402), the app opens the Credits page.
 */
export function useSendGift() {
  const { currentUser, setCurrentUser, showToast, navigate } = useApp();
  const [isSending, setIsSending] = useState(false);

  const sendGift = useCallback(async (request, onDone) => {
    if (isSending) return;
    setIsSending(true);
    try {
      const result = await api.sendGift(request);
      setCurrentUser((user) => (user ? { ...user, credits: result.balance } : user));
      showToast(result.transaction.description);
      onDone?.(result);
    } catch (error) {
      if (error.status === 402) {
        showToast('You need more Sparks for this gift.');
        navigate('credits');
      } else {
        showToast(error.message);
      }
    } finally {
      setIsSending(false);
    }
  }, [isSending, setCurrentUser, showToast, navigate]);

  return { sendGift, isSending, userId: currentUser?.userId };
}
