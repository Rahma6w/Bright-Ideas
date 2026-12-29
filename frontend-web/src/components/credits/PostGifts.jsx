// Bright Ideas — Composant React (PostGifts) du domaine credits.
import { Flame } from 'lucide-react';
import { GIFT_LABELS, GIFT_ORDER, TRENDING_BOOST } from '../../config/gifts';
import { usePost } from '../../hooks/usePost';
import AnimatedCount from '../common/AnimatedCount';
import GiftIcon from './GiftIcon';
import { useTranslation } from 'react-i18next';

/** The gifts an idea received, like the Fire and Ice counters: one small chip per kind of gift. */
export default function PostGifts({ post }) {
  const { t } = useTranslation();
  const { gifts } = usePost(post);
  const kinds = GIFT_ORDER.filter((id) => gifts?.[id] > 0);
  if (kinds.length === 0) return null;

  return (
    <ul className="post-gifts" aria-label={t('Gifts this idea received')}>
      {kinds.map((id) => (
        <li key={id} className="post-gift" title={`${gifts[id]} × ${GIFT_LABELS[id]}`}>
          <GiftIcon id={id} size={18} />
          <span className="visually-hidden">{GIFT_LABELS[id]}</span>
          <AnimatedCount value={gifts[id]} />
        </li>
      ))}
    </ul>
  );
}

/** Shown in the idea's header once gifts have pushed it up. */
export function TrendingBadge({ post }) {
  const { boost } = usePost(post);
  if (!(boost >= TRENDING_BOOST)) return null;
  return (
    <span className="badge badge--trending">
      <Flame size={12} aria-hidden="true" />
      Trending
    </span>
  );
}
