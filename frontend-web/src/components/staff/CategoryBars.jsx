// Bright Ideas — Composant React (CategoryBars) du domaine staff.
import { categoryLabel } from '../../config/categories';
import { formatNumber } from '../../utils/format';

// Fonction / Composant CategoryBars.
export default function CategoryBars({ categories }) {
  if (categories.length === 0) return <p className="staff-empty">No published ideas yet.</p>;
  const largest = Math.max(...categories.map((item) => item.count));

  return (
    <ul className="category-bars">
      {categories.map((item) => (
        <li key={item.category} className="category-bars__row">
          <div className="category-bars__head">
            <span className="category-bars__name">{categoryLabel(item.category)}</span>
            <span className="category-bars__value">
              {formatNumber(item.count)} <span className="kpi-card__muted">· {item.sharePercent}%</span>
            </span>
          </div>
          <div className="category-bars__track" aria-hidden="true">
            <div className="category-bars__fill" style={{ width: `${(item.count / largest) * 100}%` }} />
          </div>
        </li>
      ))}
    </ul>
  );
}
