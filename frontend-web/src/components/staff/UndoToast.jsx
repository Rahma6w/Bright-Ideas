// Bright Ideas — Composant React (UndoToast) du domaine staff.
import { useEffect } from 'react';

/** Small confirmation with an Undo button; closes itself after a few seconds. */
export default function UndoToast({ toast, onUndo, onClose }) {
  useEffect(() => {
    if (!toast) return undefined;
    const timer = setTimeout(onClose, 5500);
    return () => clearTimeout(timer);
  }, [toast, onClose]);

  if (!toast) return null;
  return (
    <div className="undo-toast" role="status">
      <span>{toast.message}</span>
      <button type="button" className="undo-toast__action" onClick={() => onUndo(toast)}>Undo</button>
    </div>
  );
}
