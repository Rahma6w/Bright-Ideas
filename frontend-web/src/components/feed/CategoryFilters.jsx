// Bright Ideas — Composant React (CategoryFilters) du domaine feed.
import { CATEGORY_FILTERS } from '../../config/categories';
import { useTranslation } from 'react-i18next';

// Fonction / Composant CategoryFilters.
export default function CategoryFilters({ selected, onSelect }) {
  const { t } = useTranslation();
  return (
    <div className="category-filters" role="group" aria-label={t('Filter by category')}>
      {CATEGORY_FILTERS.map(({ id, label }) => (
        <button
          key={id}
          type="button"
          className={`pill ${selected === id ? 'is-active' : ''}`}
          aria-pressed={selected === id}
          onClick={() => onSelect(id)}
        >
          {t(label)}
        </button>
      ))}
    </div>
  );
}
