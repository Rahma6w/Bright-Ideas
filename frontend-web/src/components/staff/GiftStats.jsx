// Bright Ideas — Composant React (GiftStats) du domaine staff.
import { categoryLabel } from '../../config/categories';
import { formatNumber } from '../../utils/format';
import CategoryBars from './CategoryBars';

/** Gifts sent on the platform: totals, how many of each tier, and which idea categories receive the most. */
export default function GiftStats({ gifts }) {
  if (!gifts || gifts.totalGifts === 0) return <p className="staff-empty">No gifts sent yet.</p>;
  const largest = Math.max(...gifts.byTier.map((tier) => tier.count), 1);

  return (
    <>
      <p className="staff-muted">
        {formatNumber(gifts.totalGifts)} gifts · {formatNumber(gifts.sparksSpent)} Sparks spent
      </p>
      <ul className="category-bars">
        {gifts.byTier.map((tier) => (
          <li key={tier.gift} className="category-bars__row">
            <div className="category-bars__head">
              <span className="category-bars__name">{tier.label}</span>
              <span className="category-bars__value">{formatNumber(tier.count)}</span>
            </div>
            <div className="category-bars__track" aria-hidden="true">
              <div className="category-bars__fill" style={{ width: `${(tier.count / largest) * 100}%` }} />
            </div>
          </li>
        ))}
      </ul>
      <h3 className="staff-card__subtitle">Gifts by idea category</h3>
      <CategoryBars categories={gifts.byCategory} />
    </>
  );
}
