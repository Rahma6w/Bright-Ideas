import { Flame } from 'lucide-react';
import { useReactions } from '../../hooks/usePost';
import AnimatedCount from '../common/AnimatedCount';
import { useTranslation } from 'react-i18next';

// Icons follow the design reference. Change them here only.
const REACTIONS = [
  { id: 'FIRE', style: 'fire', label: 'Fire', icon: <Flame size={14} strokeWidth={2.4} /> },
  { id: 'ICE', style: 'ice', label: 'Ice', icon: '🧊' },
];

export default function ReactionButtons({ post }) {
  const { t } = useTranslation();
  const { activeReaction, counts, isDisabled, toggleReaction } = useReactions(post);

  return (
    <div className="reactions" role="group" aria-label={t('Reactions')}>
      {REACTIONS.map(({ id, style, label, icon }) => (
        <button
          key={id}
          type="button"
          className={`reaction reaction--${style} ${activeReaction === id ? 'is-active' : ''}`}
          aria-pressed={activeReaction === id}
          onClick={() => toggleReaction(id)}
          disabled={isDisabled}
          title={isDisabled ? t('Reactions are turned off for this idea') : undefined}
        >
          <span className="reaction__icon" aria-hidden="true">
            {icon}
          </span>
          {t(label)}
          <AnimatedCount value={counts[style]} />
        </button>
      ))}
    </div>
  );
}
