// Bright Ideas — Composant React (ThemeToggle) du domaine common.
import { useTranslation } from 'react-i18next';
import { useEffect, useState } from 'react';
import { Moon, Sun } from 'lucide-react';

const KEY = 'theme';

// Fonction / Composant initialTheme.
function initialTheme() {
  try {
    const saved = localStorage.getItem(KEY);
    if (saved) return saved;
  } catch { /* storage unavailable */ }
  return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
}

// Fonction / Composant ThemeToggle.
export default function ThemeToggle() {
  const { t } = useTranslation();
  const [theme, setTheme] = useState(initialTheme);
  const dark = theme === 'dark';

  useEffect(() => {
    document.documentElement.dataset.theme = theme;
    try { localStorage.setItem(KEY, theme); } catch { /* ignore */ }
  }, [theme]);

  return (
    <button type="button" className="theme-toggle" onClick={() => setTheme(dark ? 'light' : 'dark')}
      aria-label={dark ? t('Switch to light mode') : t('Switch to dark mode')}>
      {dark ? <Sun size={18} /> : <Moon size={18} />}
    </button>
  );
}
