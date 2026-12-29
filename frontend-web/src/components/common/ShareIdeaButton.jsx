// Bright Ideas — Composant React (ShareIdeaButton) du domaine common.
import { Plus } from 'lucide-react';
import { useApp } from '../../context/AppContext';
import { SHARE_ROUTE } from '../../config/navigation';
import { useTranslation } from 'react-i18next';

// Fonction / Composant ShareIdeaButton.
export default function ShareIdeaButton({ className = '' }) {
  const { t } = useTranslation();
  const { navigate, requireSignIn } = useApp();

  return (
    <button
      type="button"
      className={`button button--primary ${className}`}
      onClick={() => requireSignIn('share an idea') && navigate(SHARE_ROUTE)}
      aria-label={t('Share an idea')}
    >
      <Plus size={14} strokeWidth={3} aria-hidden="true" />
      <span className="button__label">{t('Share an idea')}</span>
    </button>
  );
}
