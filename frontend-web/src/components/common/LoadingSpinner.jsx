// Bright Ideas — Composant React (LoadingSpinner) du domaine common.
import { LoaderCircle } from 'lucide-react';
import { useTranslation } from 'react-i18next';

// Fonction / Composant LoadingSpinner.
export default function LoadingSpinner({ label = 'Loading…' }) {
  const { t } = useTranslation();
  return (
    <div className="spinner" role="status">
      <LoaderCircle className="spinner__icon" size={22} aria-hidden="true" />
      <span>{t(label)}</span>
    </div>
  );
}
