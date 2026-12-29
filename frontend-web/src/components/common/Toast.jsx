// Bright Ideas — Composant React (Toast) du domaine common.
import { CircleCheck } from 'lucide-react';
import { useEffect } from 'react';
import { useApp } from '../../context/AppContext';

const DURATION_MS = 3000;

// Fonction / Composant Toast.
function Toast({ toast, onDismiss }) {
  useEffect(() => {
    const timer = setTimeout(() => onDismiss(toast.id), DURATION_MS);
    return () => clearTimeout(timer);
  }, [toast.id, onDismiss]);

  return (
    <div className="toast">
      <CircleCheck size={16} aria-hidden="true" />
      {toast.message}
    </div>
  );
}

// Fonction / Composant ToastRegion.
export default function ToastRegion() {
  const { toasts, dismissToast } = useApp();

  return (
    <div className="toast-region" role="status" aria-live="polite">
      {toasts.map((toast) => (
        <Toast key={toast.id} toast={toast} onDismiss={dismissToast} />
      ))}
    </div>
  );
}
