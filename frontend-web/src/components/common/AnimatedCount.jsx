// Bright Ideas — Composant React (AnimatedCount) du domaine common.
import { formatNumber } from '../../utils/format';

/** The changing key restarts the CSS animation whenever the number changes. */
export default function AnimatedCount({ value }) {
  return (
    <span key={value} className="animated-count">
      {formatNumber(value)}
    </span>
  );
}
