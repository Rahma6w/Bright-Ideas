import { TrendingDown, TrendingUp } from 'lucide-react';
import { formatNumber } from '../../utils/format';

/** One headline number. `growth` is a percentage or null when there is nothing to compare with. */
export default function KpiCard({ label, value, growth, note, tone = 'default' }) {
  const hasGrowth = typeof growth === 'number';
  const Trend = growth < 0 ? TrendingDown : TrendingUp;

  return (
    <article className={`kpi-card kpi-card--${tone}`}>
      <h2 className="kpi-card__label">{label}</h2>
      <p className="kpi-card__value">{formatNumber(value)}</p>
      {hasGrowth && (
        <p className={`kpi-card__note kpi-card__trend${growth < 0 ? ' kpi-card__trend--down' : ''}`}>
          <Trend size={14} aria-hidden="true" />
          <span>
            {growth > 0 ? '+' : ''}{growth}% <span className="kpi-card__muted">vs previous 30 days</span>
          </span>
        </p>
      )}
      {note && <p className="kpi-card__note">{note}</p>}
    </article>
  );
}
