// Bright Ideas — Composant React (ReactionButtons) du domaine post.
import { Flame } from 'lucide-react';
import { useState } from 'react';
import { useReactions } from '../../hooks/usePost';
import EngagementModal from '../credits/EngagementModal';
import AnimatedCount from '../common/AnimatedCount';
import { useTranslation } from 'react-i18next';
import { playReactionSound } from '../../utils/sound';

// Icons follow the design reference. Change them here only.
const REACTIONS = [
  { id: 'FIRE', style: 'fire', label: 'Fire', icon: <Flame size={14} strokeWidth={2.4} /> },
  { id: 'ICE', style: 'ice', label: 'Ice', icon: '🧊' },
];

// Fonction / Composant ReactionButtons.
export default function ReactionButtons({ post }) {
  const { t } = useTranslation();
  const { activeReaction, counts, isDisabled, toggleReaction } = useReactions(post);
  const [isListOpen, setIsListOpen] = useState(false);

  return (
    <div className="reactions" role="group" aria-label={t('Reactions')}>
      {REACTIONS.map(({ id, style, label, icon }) => (
        <button
          key={id}
          type="button"
          className={`reaction reaction--${style} ${activeReaction === id ? 'is-active' : ''}`}
          aria-pressed={activeReaction === id}
          onClick={() => {
            playReactionSound(id, activeReaction !== id);
            toggleReaction(id);
          }}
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
      <button type="button" className="link-button engagement-link" onClick={() => setIsListOpen(true)}>{t('Who reacted')}</button>
      {isListOpen && <EngagementModal postId={post.postId} onClose={() => setIsListOpen(false)} />}
    </div>
  );
}
