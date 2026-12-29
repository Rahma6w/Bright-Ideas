// Bright Ideas — Composant React (CreditsCard) du domaine layout.
import { useApp } from '../../context/AppContext';
import { formatNumber } from '../../utils/format';
import { useTranslation } from 'react-i18next';

// Fonction / Composant CreditsCard.
export default function CreditsCard() {
  const { t } = useTranslation();
  const { currentUser } = useApp();

  return (
    <section className="credits-card" aria-label={t('Available Sparks')}>
      <h2 className="credits-card__title">{t('A little support goes far.')}</h2>
      <p className="credits-card__amount">
        {currentUser ? formatNumber(currentUser.credits) : '—'} Sparks
      </p>
      <p className="credits-card__note">{t('Give a spark. Keep ideas moving.')}</p>
    </section>
  );
}
