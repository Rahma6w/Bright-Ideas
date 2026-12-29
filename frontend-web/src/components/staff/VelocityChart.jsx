// Bright Ideas — Composant React (VelocityChart) du domaine staff.
import { useLayoutEffect, useRef, useState } from 'react';

const HEIGHT = 250;
const PAD = { top: 16, right: 16, bottom: 28, left: 38 };

const SERIES = [
  { key: 'submitted', label: 'Submitted', className: 'velocity__line--submitted' },
  { key: 'published', label: 'Published', className: 'velocity__line--published' },
];

/** A y-axis ceiling that splits into four round steps, e.g. 70 -> 80 (ticks 0, 20, 40, 60, 80). */
function niceMax(value) {
  const raw = Math.max(value, 4) / 4;
  const magnitude = 10 ** Math.floor(Math.log10(raw));
  const step = [1, 2, 5, 10].map((factor) => factor * magnitude).find((candidate) => candidate >= raw);
  return step * 4;
}

/** Smooth line through the points (cubic curves with horizontal handles). */
function smoothPath(points) {
  return points.reduce((path, [x, y], index) => {
    if (index === 0) return `M${x},${y}`;
    const [previousX, previousY] = points[index - 1];
    const middle = (previousX + x) / 2;
    return `${path} C${middle},${previousY} ${middle},${y} ${x},${y}`;
  }, '');
}

// Fonction / Composant VelocityChart.
export default function VelocityChart({ velocity }) {
  const [active, setActive] = useState(null);
  const { labels } = velocity;
  // Draw at the real width of the card, so a wide chart does not get taller or bigger text.
  const plot = useRef(null);
  const [WIDTH, setWidth] = useState(640);
  useLayoutEffect(() => {
    const measure = () => setWidth(plot.current.clientWidth || 640);
    measure();
    const observer = new ResizeObserver(measure);
    observer.observe(plot.current);
    return () => observer.disconnect();
  }, []);
  const max = niceMax(Math.max(0, ...velocity.submitted, ...velocity.published));
  const innerWidth = WIDTH - PAD.left - PAD.right;
  const innerHeight = HEIGHT - PAD.top - PAD.bottom;
  const x = (index) => PAD.left + (labels.length === 1 ? innerWidth / 2 : (index / (labels.length - 1)) * innerWidth);
  const y = (value) => PAD.top + innerHeight - (value / max) * innerHeight;
  const gridValues = [0, 1, 2, 3, 4].map((step) => (max / 4) * step);
  const pointsOf = (key) => velocity[key].map((value, index) => [x(index), y(value)]);

  return (
    <div className="velocity">
      <ul className="velocity__legend">
        {SERIES.map((series) => (
          <li key={series.key} className="velocity__legend-item">
            <span className={`velocity__swatch velocity__swatch--${series.key}`} aria-hidden="true" />
            {series.label}
          </li>
        ))}
      </ul>

      <div className="velocity__plot" ref={plot}>
        <svg viewBox={`0 0 ${WIDTH} ${HEIGHT}`} role="img" aria-label="Ideas submitted and published over the selected period; the table below has the same numbers">
          {gridValues.map((value) => (
            <g key={value}>
              <line className="velocity__grid" x1={PAD.left} x2={WIDTH - PAD.right} y1={y(value)} y2={y(value)} />
              <text className="velocity__tick" x={PAD.left - 8} y={y(value) + 4} textAnchor="end">{Math.round(value)}</text>
            </g>
          ))}
          {labels.map((label, index) => (
            <text key={label} className="velocity__tick" x={x(index)} y={HEIGHT - 8} textAnchor="middle">{label}</text>
          ))}
          {SERIES.map((series) => (
            <path key={series.key} className={`velocity__line ${series.className}`} d={smoothPath(pointsOf(series.key))} />
          ))}
          {active !== null && (
            <g>
              <line className="velocity__cursor" x1={x(active)} x2={x(active)} y1={PAD.top} y2={PAD.top + innerHeight} />
              {SERIES.map((series) => (
                <circle key={series.key} className={`velocity__dot velocity__dot--${series.key}`} cx={x(active)} cy={y(velocity[series.key][active])} r="4.5" />
              ))}
            </g>
          )}
          {labels.map((label, index) => (
            <rect
              key={label}
              className="velocity__hit"
              x={x(index) - innerWidth / labels.length / 2}
              y={PAD.top}
              width={innerWidth / labels.length}
              height={innerHeight}
              onMouseEnter={() => setActive(index)}
              onMouseLeave={() => setActive(null)}
            />
          ))}
        </svg>
        {active !== null && (
          <div
            className="velocity__tooltip"
            style={{ left: `${(x(active) / WIDTH) * 100}%` }}
            role="status"
          >
            <strong>{labels[active]}</strong>
            <span>Submitted: {velocity.submitted[active]}</span>
            <span>Published: {velocity.published[active]}</span>
          </div>
        )}
      </div>

      <table className="visually-hidden">
        <caption>Ideas submitted and published</caption>
        <thead><tr><th>Period</th><th>Submitted</th><th>Published</th></tr></thead>
        <tbody>
          {labels.map((label, index) => (
            <tr key={label}><td>{label}</td><td>{velocity.submitted[index]}</td><td>{velocity.published[index]}</td></tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
