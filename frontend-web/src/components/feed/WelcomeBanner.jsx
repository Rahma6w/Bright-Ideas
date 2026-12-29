// Bright Ideas — Composant React (WelcomeBanner) du domaine feed.
import MuralArt from '../common/MuralArt';
import ShareIdeaButton from '../common/ShareIdeaButton';
import { useTranslation } from 'react-i18next';

// Fonction / Composant WelcomeBanner.
export default function WelcomeBanner() {
  const { t } = useTranslation();
  return (
    <section className="welcome" aria-labelledby="welcome-title">
      <MuralArt />
      <p className="welcome__kicker">{t('The future is a group project')}</p>
      <h1 className="welcome__title" id="welcome-title">
        {t('What should exist next?')}
      </h1>
      <p className="welcome__text">{t('Big possibilities start with small conversations.')}</p>
      <ShareIdeaButton className="welcome__button" />
    </section>
  );
}
