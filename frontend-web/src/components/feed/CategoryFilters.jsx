import { CATEGORY_FILTERS } from '../../config/categories';

export default function CategoryFilters({ selected, onSelect }) {
  return (
    <div className="category-filters" role="group" aria-label="Filter by category">
      {CATEGORY_FILTERS.map(({ id, label }) => (
        <button
          key={id}
          type="button"
          className={`pill ${selected === id ? 'is-active' : ''}`}
          aria-pressed={selected === id}
          onClick={() => onSelect(id)}
        >
          {label}
        </button>
      ))}
    </div>
  );
}
