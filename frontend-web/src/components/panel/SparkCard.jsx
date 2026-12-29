// Bright Ideas — Composant React (SparkCard) du domaine panel.
import { useTranslation } from 'react-i18next';

// Fonction / Composant SparkCard.
export default function SparkCard() {
  const { t } = useTranslation();
  return (
    <section className="panel-card panel-card--warm">
      <h2 className="panel-card__headline">
        {t('A little spark,')}
        <br />{t('a lot of possibility.')}
      </h2>
      <p className="panel-card__text">
        {t('Fire is momentum. Ice is an invitation to rethink. Both make ideas better.')}
      </p>
    </section>
  );
}
