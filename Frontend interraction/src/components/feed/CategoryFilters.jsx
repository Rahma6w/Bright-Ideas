import { CATEGORIES } from '../../config/categories';

export default function CategoryFilters({ selected, onSelect }) {
  return (
    <div className="category-filters" role="group" aria-label="Filter by category">
      {CATEGORIES.map((category) => (
        <button
          key={category}
          type="button"
          className={`pill ${selected === category ? 'is-active' : ''}`}
          aria-pressed={selected === category}
          onClick={() => onSelect(category)}
        >
          {category}
        </button>
      ))}
    </div>
  );
}
