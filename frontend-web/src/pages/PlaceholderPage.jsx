// Bright Ideas — Page React (PlaceholderPage) représentant un écran principal de l'interface Web.
import EmptyState from '../components/common/EmptyState';
import { HOME_ROUTE } from '../config/navigation';
import { useApp } from '../context/AppContext';
import { useTranslation } from 'react-i18next';

// Fonction / Composant PlaceholderPage.
export default function PlaceholderPage({ title }) {
  const { t } = useTranslation();
  const { navigate } = useApp();

  return (
    <div className="page">
      <header className="page__header">
        <h1 className="page__title">{title}</h1>
      </header>
      <EmptyState
        title={t('This space is still being built')}
        message={t('No one in the team has built this page yet.')}
        actionLabel={t('Back to home feed')}
        onAction={() => navigate(HOME_ROUTE)}
      />
    </div>
  );
}
