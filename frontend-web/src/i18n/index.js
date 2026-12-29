// Bright Ideas — Internationalisation (index) pour la traduction FR/EN de l'interface Web.
import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import fr from './fr';

const STORAGE_KEY = 'bright-ideas-language';

// Fonction / Composant savedLanguage.
function savedLanguage() {
  try {
    return localStorage.getItem(STORAGE_KEY) === 'fr' ? 'fr' : 'en';
  } catch {
    return 'en';
  }
}

/**
 * The English text is the key, so a screen still reads correctly when a French line is missing.
 * Only the French lines live in ./fr.js.
 */
i18n.use(initReactI18next).init({
  resources: { fr: { translation: fr } },
  lng: savedLanguage(),
  fallbackLng: 'en',
  keySeparator: false,
  nsSeparator: false,
  interpolation: { escapeValue: false },
  returnEmptyString: false,
});

document.documentElement.lang = i18n.language;

// Fonction / Composant changeLanguage.
export function changeLanguage(language) {
  i18n.changeLanguage(language);
  document.documentElement.lang = language;
  try {
    localStorage.setItem(STORAGE_KEY, language);
  } catch {
    // The choice just won't be remembered.
  }
}

export default i18n;
