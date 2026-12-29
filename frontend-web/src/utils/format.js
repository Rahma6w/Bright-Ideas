// Bright Ideas — Utilitaire front-end (format) (formatage, validation, helpers).
import i18n from '../i18n';
const numberFormatter = new Intl.NumberFormat('en-US');

export const formatNumber = (value) => numberFormatter.format(value);

export const pluralise = (count, singular, plural = `${singular}s`) =>
  `${formatNumber(count)} ${i18n.t(count === 1 ? singular : plural)}`;

/** "just now", "5m ago", "2h ago", "3d ago", "2w ago", "4mo ago", "1y ago" */
export function formatRelativeTime(isoDate, now = Date.now()) {
  const minutes = Math.floor((now - new Date(isoDate).getTime()) / 60000);
  if (minutes < 1) return i18n.t('just now');
  if (minutes < 60) return i18n.t('{{n}}m ago', { n: minutes });

  const hours = Math.floor(minutes / 60);
  if (hours < 24) return i18n.t('{{n}}h ago', { n: hours });

  const days = Math.floor(hours / 24);
  if (days < 7) return i18n.t('{{n}}d ago', { n: days });
  if (days < 30) return i18n.t('{{n}}w ago', { n: Math.floor(days / 7) });
  if (days < 365) return i18n.t('{{n}}mo ago', { n: Math.floor(days / 30) });
  return i18n.t('{{n}}y ago', { n: Math.floor(days / 365) });
}
