import { ArrowUpRight } from 'lucide-react';
import { useReactions } from '../../hooks/useReactions';
import AnimatedCount from '../common/AnimatedCount';

// Icons follow the design reference. Change them here only.
const REACTIONS = [
  { id: 'fire', label: 'Fire', icon: <ArrowUpRight size={13} strokeWidth={2.5} /> },
  { id: 'ice', label: 'Ice', icon: '🧊' },
];

export default function ReactionButtons({ idea }) {
  const { activeReaction, counts, toggleReaction } = useReactions(idea);

  return (
    <div className="reactions" role="group" aria-label="Reactions">
      {REACTIONS.map(({ id, label, icon }) => (
        <button
          key={id}
          type="button"
          className={`reaction reaction--${id} ${activeReaction === id ? 'is-active' : ''}`}
          aria-pressed={activeReaction === id}
          onClick={() => toggleReaction(id)}
        >
          <span className="reaction__icon" aria-hidden="true">
            {icon}
          </span>
          {label}
          <AnimatedCount value={counts[id]} />
        </button>
      ))}
    </div>
  );
}
