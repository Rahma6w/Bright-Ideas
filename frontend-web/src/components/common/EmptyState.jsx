// Bright Ideas — Composant React (EmptyState) du domaine common.
import { useTranslation } from 'react-i18next';
// Fonction / Composant EmptyState.
export default function EmptyState({ title, message, actionLabel, onAction }) {
  const { t } = useTranslation();
  return (
    <div className="empty-state">
      <h2 className="empty-state__title">{t(title)}</h2>
      <p className="empty-state__message">{t(message)}</p>
      {actionLabel && (
        <button type="button" className="button button--primary" onClick={onAction}>
          {t(actionLabel)}
        </button>
      )}
    </div>
  );
}
