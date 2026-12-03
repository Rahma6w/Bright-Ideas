import { ChevronDown } from 'lucide-react';
import { SORT_OPTIONS, TIME_RANGES } from '../../config/feed';

export default function FeedFilters({ sort, timeRange, onChange }) {
  return (
    <div className="feed-filters">
      <div className="feed-filters__sort" role="group" aria-label="Sort ideas">
        {SORT_OPTIONS.map(({ id, label }) => (
          <button
            key={id}
            type="button"
            className={`pill pill--sort ${sort === id ? 'is-active' : ''}`}
            aria-pressed={sort === id}
            onClick={() => onChange({ sort: id })}
          >
            {label}
          </button>
        ))}
      </div>

      <label className="time-select">
        <span className="visually-hidden">Time range</span>
        <select value={timeRange} onChange={(event) => onChange({ timeRange: event.target.value })}>
          {TIME_RANGES.map(({ id, label }) => (
            <option key={id} value={id}>
              {label}
            </option>
          ))}
        </select>
        <ChevronDown size={12} aria-hidden="true" />
      </label>
    </div>
  );
}
