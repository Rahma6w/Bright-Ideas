// Bright Ideas — Composant React (SearchField) du domaine layout.
import { X } from 'lucide-react';
import { HOME_ROUTE } from '../../config/navigation';
import { useApp } from '../../context/AppContext';
import { useTranslation } from 'react-i18next';

// Fonction / Composant SearchField.
export default function SearchField() {
  const { t } = useTranslation();
  const { filters, updateFilters, route, navigate } = useApp();

  // Gestionnaire handleChange.
  const handleChange = (search) => {
    updateFilters({ search });
    if (route !== HOME_ROUTE) navigate(HOME_ROUTE);
  };

  return (
    <form className="search" role="search" onSubmit={(event) => event.preventDefault()}>
      <input
        type="search"
        className="search__input"
        placeholder={t('Search ideas, people, possibilities...')}
        aria-label={t('Search ideas by title, description, author or category')}
        value={filters.search}
        onChange={(event) => handleChange(event.target.value)}
      />
      {filters.search && (
        <button
          type="button"
          className="search__clear"
          onClick={() => handleChange('')}
          aria-label={t('Clear search')}
        >
          <X size={15} aria-hidden="true" />
        </button>
      )}
    </form>
  );
}
