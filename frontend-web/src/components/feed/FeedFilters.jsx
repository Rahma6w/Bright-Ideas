// Bright Ideas — Composant React (FeedFilters) du domaine feed.
import { ChevronDown } from 'lucide-react';
import { SORT_OPTIONS, TIME_RANGES } from '../../config/feed';
import { useTranslation } from 'react-i18next';

// Fonction / Composant FeedFilters.
export default function FeedFilters({ sort, timeRange, onChange }) {
  const { t } = useTranslation();
  return (
    <div className="feed-filters">
      <div className="feed-filters__sort" role="group" aria-label={t('Sort ideas')}>
        {SORT_OPTIONS.map(({ id, label }) => (
          <button
            key={id}
            type="button"
            className={`pill pill--sort ${sort === id ? 'is-active' : ''}`}
            aria-pressed={sort === id}
            onClick={() => onChange({ sort: id })}
          >
            {t(label)}
          </button>
        ))}
      </div>

      <label className="time-select">
        <span className="visually-hidden">{t('Time range')}</span>
        <select value={timeRange} onChange={(event) => onChange({ timeRange: event.target.value })}>
          {TIME_RANGES.map(({ id, label }) => (
            <option key={id} value={id}>
              {t(label)}
            </option>
          ))}
        </select>
        <ChevronDown size={12} aria-hidden="true" />
      </label>
    </div>
  );
}
