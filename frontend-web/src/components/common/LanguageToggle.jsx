// Bright Ideas — Composant React (LanguageToggle) du domaine common.
import { useTranslation } from 'react-i18next';
import { changeLanguage } from '../../i18n';

/** Switches the whole app between English and French. The choice is remembered. */
export default function LanguageToggle() {
  const { i18n, t } = useTranslation();
  const isFrench = i18n.language === 'fr';

  return (
    <button
      type="button"
      className="language-toggle"
      onClick={() => changeLanguage(isFrench ? 'en' : 'fr')}
      aria-label={isFrench ? t('Switch to English') : t('Switch to French')}
    >
      {isFrench ? 'EN' : 'FR'}
    </button>
  );
}
